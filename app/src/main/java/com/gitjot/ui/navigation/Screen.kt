package com.gitjot.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Onboarding : Screen("onboarding")
    object Repositories : Screen("repositories")
    object TodoList : Screen("todos/{repoId}") {
        fun createRoute(repoId: Long) = "todos/$repoId"
    }
    object AddTodo : Screen("add_todo/{repoId}") {
        fun createRoute(repoId: Long) = "add_todo/$repoId"
    }
    object EditTodo : Screen("edit_todo/{todoId}") {
        fun createRoute(todoId: String) = "edit_todo/$todoId"
    }
    object Settings : Screen("settings")
}
