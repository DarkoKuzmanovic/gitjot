package com.gitjot.data.repository

import com.gitjot.data.local.dao.RepositoryDao
import com.gitjot.data.local.dao.TodoDao
import com.gitjot.data.local.entity.Priority
import com.gitjot.data.local.entity.RepositoryEntity
import com.gitjot.data.local.entity.SyncStatus
import com.gitjot.data.local.entity.TodoCategory
import com.gitjot.data.local.entity.TodoEntity
import com.gitjot.data.remote.api.GitHubApi
import com.gitjot.data.remote.dto.CommitInfo
import com.gitjot.data.remote.dto.CommitResponse
import com.gitjot.data.remote.dto.FileContentDto
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import retrofit2.Response

class TodoRepositoryTest {
    @Test
    fun syncTodos_whenApiThrows_marksTodosAsFailed() = runTest {
        val todoDao = mockk<TodoDao>()
        val repositoryDao = mockk<RepositoryDao>()
        val gitHubApi = mockk<GitHubApi>()

        val repoId = 101L
        val repo = testRepository(repoId)
        val pendingTodo = testTodo(repoId = repoId, syncStatus = SyncStatus.PENDING)
        val updatedTodos = mutableListOf<TodoEntity>()

        coEvery { repositoryDao.getRepositoryById(repoId) } returns repo
        every {
            todoDao.getTodosByRepoAndStatuses(
                repoId,
                listOf(SyncStatus.PENDING.name, SyncStatus.FAILED.name)
            )
        } returns flowOf(listOf(pendingTodo))
        coEvery { todoDao.updateTodo(capture(updatedTodos)) } returns 1
        coEvery { gitHubApi.getFileContent(any(), any(), any(), any()) } returns Response.success(
            testFileContent(sha = "current-sha")
        )
        coEvery { gitHubApi.createOrUpdateFile(any(), any(), any(), any()) } throws RuntimeException(
            "network failure"
        )

        val repository = TodoRepository(todoDao, repositoryDao, gitHubApi)

        val result = repository.syncTodos(repoId)

        assertThat(result.isFailure).isTrue()
        assertThat(updatedTodos).isNotEmpty()
        assertThat(updatedTodos.first().syncStatus).isEqualTo(SyncStatus.SYNCING.name)
        assertThat(updatedTodos.last().syncStatus).isEqualTo(SyncStatus.FAILED.name)
    }

    @Test
    fun syncTodos_includesFailedTodosInSyncCandidates() = runTest {
        val todoDao = mockk<TodoDao>()
        val repositoryDao = mockk<RepositoryDao>()
        val gitHubApi = mockk<GitHubApi>(relaxed = true)

        val repoId = 201L
        val repo = testRepository(repoId)
        val capturedStatuses = mutableListOf<List<String>>()

        coEvery { repositoryDao.getRepositoryById(repoId) } returns repo
        every {
            todoDao.getTodosByRepoAndStatuses(
                repoId,
                capture(capturedStatuses)
            )
        } returns flowOf(emptyList())

        val repository = TodoRepository(todoDao, repositoryDao, gitHubApi)
        val result = repository.syncTodos(repoId)

        assertThat(result.isSuccess).isTrue()
        assertThat(capturedStatuses).hasSize(1)
        assertThat(capturedStatuses.first()).containsExactly(
            SyncStatus.PENDING.name,
            SyncStatus.FAILED.name
        )
    }

    @Test
    fun syncTodos_withFailedTodo_successfullyRetriesAndMarksSynced() = runTest {
        val todoDao = mockk<TodoDao>()
        val repositoryDao = mockk<RepositoryDao>()
        val gitHubApi = mockk<GitHubApi>()

        val repoId = 301L
        val repo = testRepository(repoId)
        val failedTodo = testTodo(repoId = repoId, syncStatus = SyncStatus.FAILED)
        val updatedTodos = mutableListOf<TodoEntity>()

        coEvery { repositoryDao.getRepositoryById(repoId) } returns repo
        every {
            todoDao.getTodosByRepoAndStatuses(
                repoId,
                listOf(SyncStatus.PENDING.name, SyncStatus.FAILED.name)
            )
        } returns flowOf(listOf(failedTodo))
        coEvery { todoDao.updateTodo(capture(updatedTodos)) } returns 1
        coEvery { gitHubApi.getFileContent(any(), any(), any(), any()) } returns Response.success(
            testFileContent(sha = "previous-sha")
        )
        coEvery { gitHubApi.createOrUpdateFile(any(), any(), any(), any()) } returns Response.success(
            CommitResponse(
                content = testFileContent(sha = "new-content-sha"),
                commit = CommitInfo(sha = "commit-sha", message = "update")
            )
        )
        coEvery { repositoryDao.updateRepository(any()) } returns 1

        val repository = TodoRepository(todoDao, repositoryDao, gitHubApi)
        val result = repository.syncTodos(repoId)

        assertWithMessage("unexpected failure: ${result.exceptionOrNull()?.message}")
            .that(result.isSuccess)
            .isTrue()
        assertThat(updatedTodos).isNotEmpty()
        assertThat(updatedTodos.last().syncStatus).isEqualTo(SyncStatus.SYNCED.name)
        assertThat(updatedTodos.last().commitSha).isEqualTo("commit-sha")
    }

    private fun testRepository(repoId: Long): RepositoryEntity {
        return RepositoryEntity(
            id = repoId,
            name = "repo-$repoId",
            fullName = "owner/repo-$repoId",
            description = null,
            language = "Kotlin",
            isPrivate = false,
            defaultBranch = "main",
            htmlUrl = "https://github.com/owner/repo-$repoId",
            updatedAt = "2026-02-13T00:00:00Z",
            stargazersCount = 0
        )
    }

    private fun testTodo(repoId: Long, syncStatus: SyncStatus): TodoEntity {
        return TodoEntity(
            id = "todo-$repoId-$syncStatus",
            repoId = repoId,
            content = "Test todo",
            category = TodoCategory.FEATURE.name,
            priority = Priority.NORMAL.name,
            createdAt = 1_700_000_000_000,
            syncStatus = syncStatus.name,
            syncedAt = null,
            commitSha = null
        )
    }

    private fun testFileContent(sha: String): FileContentDto {
        return FileContentDto(
            name = "TODO.md",
            path = "TODO.md",
            sha = sha,
            size = 123,
            content = null,
            encoding = null
        )
    }
}
