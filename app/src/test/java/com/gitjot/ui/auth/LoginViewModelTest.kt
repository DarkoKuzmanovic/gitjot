package com.gitjot.ui.auth

import com.gitjot.data.local.dao.UserDao
import com.gitjot.data.remote.api.GitHubApi
import com.gitjot.data.remote.api.GitHubOAuthApi
import com.gitjot.testutil.MainDispatcherRule
import com.gitjot.util.TokenManager
import com.google.common.truth.Truth.assertThat
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun logout_clearsSessionAndUser() = runTest {
        val tokenManager = mockk<TokenManager>(relaxed = true)
        val gitHubApi = mockk<GitHubApi>(relaxed = true)
        val gitHubOAuthApi = mockk<GitHubOAuthApi>(relaxed = true)
        val userDao = mockk<UserDao>(relaxed = true)

        every { tokenManager.getTokenFlow() } returns MutableStateFlow("token")
        every { tokenManager.getOnboardingCompleteFlow() } returns MutableStateFlow(false)

        val viewModel = LoginViewModel(
            tokenManager = tokenManager,
            gitHubApi = gitHubApi,
            gitHubOAuthApi = gitHubOAuthApi,
            userDao = userDao
        )

        advanceUntilIdle()
        assertThat(viewModel.isLoggedIn.value).isTrue()

        viewModel.logout()
        advanceUntilIdle()

        coVerify(exactly = 1) { tokenManager.clearToken() }
        coVerify(exactly = 1) { userDao.deleteUser() }
        assertThat(viewModel.isLoggedIn.value).isFalse()
    }
}
