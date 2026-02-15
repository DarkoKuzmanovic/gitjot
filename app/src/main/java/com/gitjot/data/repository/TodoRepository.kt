package com.gitjot.data.repository

import com.gitjot.data.local.dao.RepositoryDao
import com.gitjot.data.local.dao.TodoDao
import com.gitjot.data.local.entity.Priority
import com.gitjot.data.local.entity.SyncStatus
import com.gitjot.data.local.entity.TodoCategory
import com.gitjot.data.local.entity.TodoEntity
import com.gitjot.data.remote.api.GitHubApi
import com.gitjot.data.remote.dto.CommitRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.Base64
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TodoRepository @Inject constructor(
    private val todoDao: TodoDao,
    private val repositoryDao: RepositoryDao,
    private val gitHubApi: GitHubApi
) {

    fun getTodosByRepo(repoId: Long): Flow<List<TodoEntity>> {
        return todoDao.getTodosByRepo(repoId)
    }

    fun getPendingCount(repoId: Long): Flow<Int> {
        return todoDao.getPendingCount(repoId)
    }

    suspend fun getTodoById(id: String): TodoEntity? {
        return todoDao.getTodoById(id)
    }

    suspend fun createTodo(
        repoId: Long,
        content: String,
        category: TodoCategory,
        priority: Priority
    ) {
        val todo = TodoEntity(
            id = UUID.randomUUID().toString(),
            repoId = repoId,
            content = content,
            category = category.name,
            priority = priority.name,
            createdAt = System.currentTimeMillis(),
            syncStatus = SyncStatus.PENDING.name,
            syncedAt = null,
            commitSha = null
        )
        todoDao.insertTodo(todo)
    }

    suspend fun updateTodo(
        id: String,
        content: String,
        category: TodoCategory,
        priority: Priority
    ) {
        val existing = todoDao.getTodoById(id) ?: return
        val updated = existing.copy(
            content = content,
            category = category.name,
            priority = priority.name,
            syncStatus = SyncStatus.PENDING.name
        )
        todoDao.updateTodo(updated)
    }

    suspend fun deleteTodo(id: String) {
        todoDao.deleteTodoById(id)
    }

    suspend fun restoreTodo(todo: TodoEntity) {
        todoDao.insertTodo(
            todo.copy(
                syncStatus = SyncStatus.PENDING.name,
                syncedAt = null,
                commitSha = null
            )
        )
    }

    suspend fun queueTodoForSync(id: String): Boolean {
        val existing = todoDao.getTodoById(id) ?: return false
        if (existing.syncStatus == SyncStatus.SYNCING.name) {
            return false
        }

        if (existing.syncStatus != SyncStatus.PENDING.name) {
            todoDao.updateTodo(existing.copy(syncStatus = SyncStatus.PENDING.name))
        }
        return true
    }

    suspend fun syncTodos(repoId: Long): Result<Unit> {
        var todosToSync: List<TodoEntity> = emptyList()
        return try {
            val repo = repositoryDao.getRepositoryById(repoId)
                ?: return Result.failure(Exception("Repository not found"))

            val syncableTodos = todoDao.getTodosByRepoAndStatuses(
                repoId,
                listOf(SyncStatus.PENDING.name, SyncStatus.FAILED.name)
            )

            todosToSync = syncableTodos.first()

            if (todosToSync.isEmpty()) {
                return Result.success(Unit)
            }

            // Mark as syncing
            todosToSync.forEach { todo ->
                todoDao.updateTodo(todo.copy(syncStatus = SyncStatus.SYNCING.name))
            }

            // Build markdown content
            val markdown = buildMarkdownContent(todosToSync)

            // Get current file to check SHA
            val parts = repo.fullName.split("/", limit = 2)
            if (parts.size != 2) {
                todosToSync.forEach { todo ->
                    todoDao.updateTodo(todo.copy(syncStatus = SyncStatus.FAILED.name))
                }
                return Result.failure(Exception("Invalid repository name: ${repo.fullName}"))
            }
            val owner = parts[0]
            val repoName = parts[1]

            var currentSha: String? = null
            try {
                val fileResponse = gitHubApi.getFileContent(
                    owner = owner,
                    repo = repoName,
                    path = repo.todoFilePath,
                    ref = repo.defaultBranch
                )
                if (fileResponse.isSuccessful) {
                    currentSha = fileResponse.body()?.sha
                }
            } catch (e: Exception) {
                // File doesn't exist yet, that's okay
            }

            // Commit to GitHub
            val commitMessage = "Add ${todosToSync.size} todo(s) from GitJot"
            val base64Content = Base64.getEncoder()
                .encodeToString(markdown.toByteArray())

            val commitRequest = CommitRequest(
                message = commitMessage,
                content = base64Content,
                branch = repo.defaultBranch,
                sha = currentSha
            )

            val response = gitHubApi.createOrUpdateFile(
                owner = owner,
                repo = repoName,
                path = repo.todoFilePath,
                request = commitRequest
            )

            if (response.isSuccessful && response.body() != null) {
                val commitSha = response.body()!!.commit.sha
                val syncTime = System.currentTimeMillis()

                // Mark todos as synced
                todosToSync.forEach { todo ->
                    todoDao.updateTodo(
                        todo.copy(
                            syncStatus = SyncStatus.SYNCED.name,
                            syncedAt = syncTime,
                            commitSha = commitSha
                        )
                    )
                }

                // Update repo sync info
                repositoryDao.updateRepository(
                    repo.copy(
                        lastSyncedSha = commitSha,
                        lastSyncedAt = syncTime
                    )
                )

                Result.success(Unit)
            } else {
                // Mark as failed
                todosToSync.forEach { todo ->
                    todoDao.updateTodo(todo.copy(syncStatus = SyncStatus.FAILED.name))
                }
                Result.failure(Exception("Failed to commit: ${response.code()}"))
            }
        } catch (e: Exception) {
            todosToSync.forEach { todo ->
                runCatching {
                    todoDao.updateTodo(todo.copy(syncStatus = SyncStatus.FAILED.name))
                }
            }
            Result.failure(e)
        }
    }

    private fun buildMarkdownContent(todos: List<TodoEntity>): String {
        val grouped = todos.groupBy { it.category }
        val builder = StringBuilder()

        builder.appendLine("# TODO")
        builder.appendLine()

        TodoCategory.values().forEach { category ->
            val categoryTodos = grouped[category.name] ?: return@forEach
            if (categoryTodos.isEmpty()) return@forEach

            builder.appendLine("## ${category.name}")
            builder.appendLine()

            categoryTodos.sortedByDescending {
                Priority.valueOf(it.priority).ordinal
            }.forEach { todo ->
                val priorityPrefix = when (Priority.valueOf(todo.priority)) {
                    Priority.HIGH -> "🔴"
                    Priority.NORMAL -> "🟡"
                    Priority.LOW -> "🟢"
                }
                builder.appendLine("- $priorityPrefix ${todo.content}")
            }
            builder.appendLine()
        }

        return builder.toString()
    }
}
