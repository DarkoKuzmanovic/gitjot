package com.gitjot.data.repository

import com.gitjot.data.local.dao.RepositoryDao
import com.gitjot.data.remote.api.GitHubApi
import com.gitjot.data.remote.dto.RepositoryDto
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.Response

class RepositoryRepositoryImplTest {
    @Test
    fun syncRepositories_fetchesAllPagesAndPersistsAllRepositories() = runTest {
        val repositoryDao = mockk<RepositoryDao>()
        val gitHubApi = mockk<GitHubApi>()
        val insertedRepositories = slot<List<com.gitjot.data.local.entity.RepositoryEntity>>()

        val page1 = (1L..100L).map { id -> repositoryDto(id) }
        val page2 = listOf(repositoryDto(101), repositoryDto(102))

        coEvery { repositoryDao.getRepositoryById(any()) } returns null
        coEvery { repositoryDao.insertRepositories(capture(insertedRepositories)) } returns
            List(102) { index -> index.toLong() }
        coEvery { gitHubApi.getUserRepositories(100, 1, any(), any()) } returns Response.success(page1)
        coEvery { gitHubApi.getUserRepositories(100, 2, any(), any()) } returns Response.success(page2)

        val repository = RepositoryRepositoryImpl(repositoryDao, gitHubApi)
        val result = repository.syncRepositories()

        assertThat(result.isSuccess).isTrue()
        assertThat(insertedRepositories.isCaptured).isTrue()
        assertThat(insertedRepositories.captured).hasSize(102)
        coVerify(exactly = 1) { gitHubApi.getUserRepositories(100, 1, any(), any()) }
        coVerify(exactly = 1) { gitHubApi.getUserRepositories(100, 2, any(), any()) }
        coVerify(exactly = 1) { repositoryDao.insertRepositories(any()) }
    }

    @Test
    fun syncRepositories_whenSecondPageFails_returnsFailureAndDoesNotPersist() = runTest {
        val repositoryDao = mockk<RepositoryDao>()
        val gitHubApi = mockk<GitHubApi>()

        val page1 = (1L..100L).map { id -> repositoryDto(id) }
        val errorBody = "{}".toResponseBody("application/json".toMediaType())

        coEvery { repositoryDao.getRepositoryById(any()) } returns null
        coEvery { gitHubApi.getUserRepositories(100, 1, any(), any()) } returns Response.success(page1)
        coEvery { gitHubApi.getUserRepositories(100, 2, any(), any()) } returns Response.error(
            500,
            errorBody
        )

        val repository = RepositoryRepositoryImpl(repositoryDao, gitHubApi)
        val result = repository.syncRepositories()

        assertThat(result.isFailure).isTrue()
        coVerify(exactly = 0) { repositoryDao.insertRepositories(any()) }
    }

    private fun repositoryDto(id: Long): RepositoryDto {
        return RepositoryDto(
            id = id,
            name = "repo-$id",
            fullName = "owner/repo-$id",
            description = "Repository $id",
            language = "Kotlin",
            isPrivate = false,
            defaultBranch = "main",
            htmlUrl = "https://github.com/owner/repo-$id",
            updatedAt = "2026-02-13T00:00:00Z",
            stargazersCount = id.toInt()
        )
    }
}
