package com.gitjot.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit
) {
    val steps = rememberOnboardingSteps()
    var currentStepIndex by rememberSaveable { mutableStateOf(0) }
    val currentStep = steps[currentStepIndex]

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Get Started") },
                actions = {
                    TextButton(onClick = onFinished) {
                        Text("Skip")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LinearProgressIndicator(
                    progress = { (currentStepIndex + 1).toFloat() / steps.size.toFloat() },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Step ${currentStepIndex + 1} of ${steps.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = currentStep.icon,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = currentStep.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentStep.description,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        if (currentStepIndex == steps.lastIndex) {
                            onFinished()
                        } else {
                            currentStepIndex += 1
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (currentStepIndex == steps.lastIndex) "Start Using GitJot"
                        else "Next"
                    )
                }

                if (currentStepIndex > 0) {
                    OutlinedButton(
                        onClick = { currentStepIndex -= 1 },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Back")
                    }
                } else {
                    Spacer(modifier = Modifier.height(1.dp))
                }
            }
        }
    }
}

@Composable
private fun rememberOnboardingSteps(): List<OnboardingStep> {
    return listOf(
        OnboardingStep(
            title = "Connect GitHub",
            description = "Sign in to GitHub so GitJot can read your repositories and sync TODO.md updates.",
            icon = Icons.Default.Key
        ),
        OnboardingStep(
            title = "Select a Repository",
            description = "Choose the repo where your TODO.md should live. Favorite important repos for faster access.",
            icon = Icons.Default.FolderOpen
        ),
        OnboardingStep(
            title = "Create First Todo",
            description = "Add your first task with category and priority, then sync to GitHub when ready.",
            icon = Icons.Default.AddTask
        )
    )
}

private data class OnboardingStep(
    val title: String,
    val description: String,
    val icon: ImageVector
)
