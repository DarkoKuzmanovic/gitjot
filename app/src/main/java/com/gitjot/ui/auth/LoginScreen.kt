package com.gitjot.ui.auth

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gitjot.BuildConfig

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    onLoginSuccess: () -> Unit
) {
    val loginState by viewModel.loginState.collectAsState()
    val context = LocalContext.current
    val awaitingAuthState = loginState as? LoginState.AwaitingDeviceAuthorization
    
    LaunchedEffect(loginState) {
        if (loginState is LoginState.Success) {
            onLoginSuccess()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "GitJot",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = "Capture todos, commit to GitHub",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            when (loginState) {
                is LoginState.Loading -> {
                    CircularProgressIndicator()
                }
                is LoginState.Error -> {
                    Text(
                        text = (loginState as LoginState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                else -> {}
            }

            awaitingAuthState?.let { deviceAuth ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Step 1: Open GitHub verification",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Step 2: Enter this code",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = deviceAuth.userCode,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "GitJot is waiting for authorization...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            
            Button(
                onClick = {
                    val authUri = awaitingAuthState?.verificationUriComplete
                        ?: awaitingAuthState?.verificationUri
                    if (authUri != null) {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(authUri)))
                    } else {
                        viewModel.startGitHubLogin()
                    }
                },
                enabled = loginState !is LoginState.Loading &&
                    BuildConfig.GITHUB_CLIENT_ID.isNotBlank() &&
                    BuildConfig.ENABLE_GITHUB_DEVICE_FLOW,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(if (awaitingAuthState != null) "Open GitHub Verification" else "Login with GitHub")
            }

            if (awaitingAuthState != null) {
                OutlinedButton(
                    onClick = { viewModel.cancelGitHubLogin() },
                    enabled = loginState !is LoginState.Loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Cancel GitHub Login")
                }
            }
            
            if (BuildConfig.DEBUG && BuildConfig.MOCK_TOKEN != null) {
                // Mock Login Button (for development)
                OutlinedButton(
                    onClick = { viewModel.mockLogin() },
                    enabled = loginState !is LoginState.Loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Mock Login (Development)")
                }
            }
            
            if (BuildConfig.GITHUB_CLIENT_ID.isBlank() || !BuildConfig.ENABLE_GITHUB_DEVICE_FLOW) {
                Text(
                    text = "GitHub login is unavailable. Configure github.client.id in local.properties.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
