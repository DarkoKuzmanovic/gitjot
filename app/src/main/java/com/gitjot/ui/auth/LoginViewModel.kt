package com.gitjot.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gitjot.BuildConfig
import com.gitjot.data.local.dao.UserDao
import com.gitjot.data.local.entity.UserEntity
import com.gitjot.data.remote.api.GitHubApi
import com.gitjot.data.remote.api.GitHubOAuthApi
import com.gitjot.util.TokenManager
import com.google.gson.JsonParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import retrofit2.Response
import java.io.IOException
import java.net.UnknownHostException
import javax.inject.Inject
import kotlin.math.max

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val tokenManager: TokenManager,
    private val gitHubApi: GitHubApi,
    private val gitHubOAuthApi: GitHubOAuthApi,
    private val userDao: UserDao
) : ViewModel() {
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _isOnboardingComplete = MutableStateFlow(false)
    val isOnboardingComplete: StateFlow<Boolean> = _isOnboardingComplete.asStateFlow()

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    private var devicePollingJob: Job? = null

    companion object {
        const val GITHUB_SCOPES = "repo user:email"
        private const val DEVICE_FLOW_GRANT_TYPE = "urn:ietf:params:oauth:grant-type:device_code"
        private const val MIN_POLL_INTERVAL_SECONDS = 5L
    }

    init {
        checkLoginStatus()
        checkOnboardingStatus()
    }

    private fun checkLoginStatus() {
        viewModelScope.launch {
            tokenManager.getTokenFlow().collect { token ->
                _isLoggedIn.value = !token.isNullOrEmpty()
            }
        }
    }

    private fun checkOnboardingStatus() {
        viewModelScope.launch {
            tokenManager.getOnboardingCompleteFlow().collect { isComplete ->
                _isOnboardingComplete.value = isComplete
            }
        }
    }

    fun startGitHubLogin() {
        if (!BuildConfig.ENABLE_GITHUB_DEVICE_FLOW || BuildConfig.GITHUB_CLIENT_ID.isBlank()) {
            _loginState.value = LoginState.Error(
                "GitHub login is unavailable. Configure github.client.id in local.properties."
            )
            return
        }

        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            try {
                val response = gitHubOAuthApi.requestDeviceCode(
                    clientId = BuildConfig.GITHUB_CLIENT_ID,
                    scope = GITHUB_SCOPES
                )

                if (!response.isSuccessful || response.body() == null) {
                    _loginState.value = LoginState.Error(formatGitHubError(
                        response = response,
                        fallback = "Failed to start GitHub device flow"
                    ))
                    return@launch
                }

                val body = response.body()!!
                _loginState.value = LoginState.AwaitingDeviceAuthorization(
                    userCode = body.userCode,
                    verificationUri = body.verificationUri,
                    verificationUriComplete = body.verificationUriComplete
                )

                startPollingForAccessToken(
                    deviceCode = body.deviceCode,
                    intervalSeconds = body.interval.toLong(),
                    expiresInSeconds = body.expiresIn.toLong()
                )
            } catch (_: UnknownHostException) {
                _loginState.value = LoginState.Error(
                    "Can't reach GitHub. Check your internet connection and try again."
                )
            } catch (e: Exception) {
                _loginState.value = LoginState.Error(e.message ?: "Unknown error occurred")
            }
        }
    }

    private fun startPollingForAccessToken(
        deviceCode: String,
        intervalSeconds: Long,
        expiresInSeconds: Long
    ) {
        devicePollingJob?.cancel()
        devicePollingJob = viewModelScope.launch {
            var currentIntervalSeconds = max(intervalSeconds, MIN_POLL_INTERVAL_SECONDS)
            val expiresAtMillis = System.currentTimeMillis() + (expiresInSeconds * 1000)

            while (isActive) {
                if (System.currentTimeMillis() >= expiresAtMillis) {
                    _loginState.value = LoginState.Error("GitHub login code expired. Try again.")
                    return@launch
                }

                delay(currentIntervalSeconds * 1000)

                val response = try {
                    gitHubOAuthApi.pollDeviceToken(
                        clientId = BuildConfig.GITHUB_CLIENT_ID,
                        deviceCode = deviceCode,
                        grantType = DEVICE_FLOW_GRANT_TYPE
                    )
                } catch (_: IOException) {
                    // Transient connectivity issue (e.g., DNS). Keep polling until expiry.
                    continue
                } catch (e: Exception) {
                    _loginState.value = LoginState.Error(
                        e.message ?: "Failed while waiting for GitHub authorization"
                    )
                    return@launch
                }

                if (!response.isSuccessful || response.body() == null) {
                    _loginState.value = LoginState.Error(formatGitHubError(
                        response = response,
                        fallback = "Failed to poll GitHub authorization"
                    ))
                    return@launch
                }

                val tokenBody = response.body()!!
                val accessToken = tokenBody.accessToken

                if (!accessToken.isNullOrBlank()) {
                    completeLogin(accessToken)
                    return@launch
                }

                when (tokenBody.error) {
                    "authorization_pending" -> Unit
                    "slow_down" -> currentIntervalSeconds += MIN_POLL_INTERVAL_SECONDS
                    "expired_token" -> {
                        _loginState.value = LoginState.Error("GitHub login code expired. Try again.")
                        return@launch
                    }

                    "access_denied" -> {
                        _loginState.value = LoginState.Error("GitHub login was cancelled.")
                        return@launch
                    }

                    else -> {
                        val errorDetail = tokenBody.errorDescription
                            ?: tokenBody.error
                            ?: "Unknown GitHub authorization error"
                        _loginState.value = LoginState.Error(errorDetail)
                        return@launch
                    }
                }
            }
        }
    }

    private suspend fun completeLogin(accessToken: String) {
        try {
            tokenManager.saveToken(accessToken)
            val userResponse = gitHubApi.getCurrentUser()

            if (userResponse.isSuccessful && userResponse.body() != null) {
                val userDto = userResponse.body()!!
                val userEntity = UserEntity(
                    id = userDto.id,
                    login = userDto.login,
                    avatarUrl = userDto.avatarUrl,
                    name = userDto.name,
                    email = userDto.email
                )
                userDao.insertUser(userEntity)
                tokenManager.saveUserId(userDto.id.toString())
                _loginState.value = LoginState.Success
            } else {
                tokenManager.clearToken()
                _loginState.value = LoginState.Error(
                    "Failed to fetch user info: ${userResponse.message()}"
                )
            }
        } catch (e: Exception) {
            tokenManager.clearToken()
            _loginState.value = LoginState.Error(e.message ?: "Failed to finish login")
        }
    }

    fun cancelGitHubLogin() {
        devicePollingJob?.cancel()
        devicePollingJob = null
        _loginState.value = LoginState.Idle
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            tokenManager.setOnboardingComplete(true)
        }
    }

    fun mockLogin() {
        if (!BuildConfig.DEBUG && BuildConfig.MOCK_TOKEN == null) {
            _loginState.value = LoginState.Error("Mock login is not available in production")
            return
        }

        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            try {
                val mockToken = BuildConfig.MOCK_TOKEN ?: "ghp_mock_token_for_development"
                tokenManager.saveToken(mockToken)

                val mockUser = UserEntity(
                    id = 1,
                    login = "testuser",
                    avatarUrl = "https://avatars.githubusercontent.com/u/1?v=4",
                    name = "Test User",
                    email = "test@example.com"
                )
                userDao.insertUser(mockUser)
                tokenManager.saveUserId("1")
                _loginState.value = LoginState.Success
            } catch (e: Exception) {
                _loginState.value = LoginState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun logout() {
        devicePollingJob?.cancel()
        devicePollingJob = null
        viewModelScope.launch {
            tokenManager.clearToken()
            userDao.deleteUser()
            _isLoggedIn.value = false
        }
    }

    override fun onCleared() {
        devicePollingJob?.cancel()
        super.onCleared()
    }

    private fun formatGitHubError(
        response: Response<*>,
        fallback: String
    ): String {
        val code = response.code()
        val errorBody = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }

        if (errorBody.isNullOrBlank()) {
            return "$fallback: $code"
        }

        val parsed = try {
            JsonParser.parseString(errorBody).asJsonObject
        } catch (_: Exception) {
            null
        }

        val errorDescription = parsed
            ?.get("error_description")
            ?.takeIf { !it.isJsonNull }
            ?.asString
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        val errorCode = parsed
            ?.get("error")
            ?.takeIf { !it.isJsonNull }
            ?.asString
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        return when {
            errorDescription != null && errorCode != null ->
                "$fallback: $errorDescription ($errorCode)"

            errorDescription != null -> "$fallback: $errorDescription"
            errorCode != null -> "$fallback: $errorCode"
            else -> "$fallback: $code"
        }
    }
}

sealed class LoginState {
    data object Idle : LoginState()
    data object Loading : LoginState()
    data class AwaitingDeviceAuthorization(
        val userCode: String,
        val verificationUri: String,
        val verificationUriComplete: String?
    ) : LoginState()

    data object Success : LoginState()
    data class Error(val message: String) : LoginState()
}
