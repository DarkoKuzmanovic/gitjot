package com.gitjot.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gitjot.ui.auth.LoginScreen
import com.gitjot.ui.auth.LoginViewModel
import com.gitjot.ui.onboarding.OnboardingScreen
import com.gitjot.ui.repos.RepositoryListScreen
import com.gitjot.ui.todos.TodoListScreen
import com.gitjot.ui.todos.AddEditTodoScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val loginViewModel: LoginViewModel = hiltViewModel()
    val isLoggedIn by loginViewModel.isLoggedIn.collectAsState(initial = false)
    val isOnboardingComplete by loginViewModel.isOnboardingComplete.collectAsState(initial = false)
    
    val startDestination = if (isLoggedIn) {
        if (isOnboardingComplete) Screen.Repositories.route else Screen.Onboarding.route
    } else {
        Screen.Login.route
    }
    
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    val destination = if (isOnboardingComplete) {
                        Screen.Repositories.route
                    } else {
                        Screen.Onboarding.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinished = {
                    loginViewModel.completeOnboarding()
                    navController.navigate(Screen.Repositories.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Repositories.route) {
            RepositoryListScreen(
                onRepositoryClick = { repoId ->
                    navController.navigate(Screen.TodoList.createRoute(repoId))
                },
                onLogout = {
                    loginViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        composable(
            route = Screen.TodoList.route,
            arguments = listOf(navArgument("repoId") { type = NavType.LongType })
        ) { backStackEntry ->
            val repoId = backStackEntry.arguments?.getLong("repoId") ?: 0L
            TodoListScreen(
                repoId = repoId,
                onBackClick = { navController.popBackStack() },
                onAddTodoClick = {
                    navController.navigate(Screen.AddTodo.createRoute(repoId))
                },
                onEditTodoClick = { todoId ->
                    navController.navigate(Screen.EditTodo.createRoute(todoId))
                }
            )
        }
        
        composable(
            route = Screen.AddTodo.route,
            arguments = listOf(navArgument("repoId") { type = NavType.LongType })
        ) { backStackEntry ->
            val repoId = backStackEntry.arguments?.getLong("repoId") ?: 0L
            AddEditTodoScreen(
                repoId = repoId,
                todoId = null,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(
            route = Screen.EditTodo.route,
            arguments = listOf(navArgument("todoId") { type = NavType.StringType })
        ) { backStackEntry ->
            val todoId = backStackEntry.arguments?.getString("todoId")
            AddEditTodoScreen(
                repoId = null,
                todoId = todoId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
