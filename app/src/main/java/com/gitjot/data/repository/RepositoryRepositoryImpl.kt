package com.gitjot.data.repository

import com.gitjot.data.local.dao.RepositoryDao
import com.gitjot.data.local.entity.RepositoryEntity
import com.gitjot.data.remote.api.GitHubApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RepositoryRepositoryImpl @Inject constructor(
    private val repositoryDao: RepositoryDao,
    private val gitHubApi: GitHubApi
) : RepositoryRepository {
    
    override fun getAllRepositories(): Flow<List<RepositoryEntity>> {
        return repositoryDao.getAllRepositories()
    }
    
    override fun getFavoriteRepositories(): Flow<List<RepositoryEntity>> {
        return repositoryDao.getFavoriteRepositories()
    }
    
    override suspend fun getRepositoryById(id: Long): RepositoryEntity? {
        return repositoryDao.getRepositoryById(id)
    }
    
    override fun searchRepositories(query: String): Flow<List<RepositoryEntity>> {
        return repositoryDao.searchRepositories(query)
    }
    
    override suspend fun syncRepositories(): Result<Unit> {
        return try {
            val allRepositories = mutableListOf<RepositoryEntity>()
            val perPage = 100
            var page = 1

            while (true) {
                val response = gitHubApi.getUserRepositories(perPage = perPage, page = page)
                if (!response.isSuccessful || response.body() == null) {
                    return Result.failure(
                        Exception("Failed to fetch repositories on page $page: ${response.code()}")
                    )
                }

                val pageItems = response.body()!!
                if (pageItems.isEmpty()) {
                    break
                }

                val repos = pageItems.map { dto ->
                    val existing = repositoryDao.getRepositoryById(dto.id)
                    RepositoryEntity(
                        id = dto.id,
                        name = dto.name,
                        fullName = dto.fullName,
                        description = dto.description,
                        language = dto.language,
                        isPrivate = dto.isPrivate,
                        defaultBranch = dto.defaultBranch,
                        htmlUrl = dto.htmlUrl,
                        updatedAt = dto.updatedAt,
                        stargazersCount = dto.stargazersCount,
                        isFavorite = existing?.isFavorite ?: false,
                        todoFilePath = existing?.todoFilePath ?: "TODO.md",
                        lastSyncedSha = existing?.lastSyncedSha,
                        lastSyncedAt = existing?.lastSyncedAt
                    )
                }

                allRepositories.addAll(repos)

                if (pageItems.size < perPage) {
                    break
                }

                page += 1
            }

            repositoryDao.insertRepositories(allRepositories)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun toggleFavorite(id: Long) {
        val repo = repositoryDao.getRepositoryById(id)
        repo?.let {
            repositoryDao.updateFavoriteStatus(id, !it.isFavorite)
        }
    }
    
    override suspend fun updateTodoFilePath(id: Long, path: String) {
        val repo = repositoryDao.getRepositoryById(id)
        repo?.let {
            repositoryDao.updateRepository(it.copy(todoFilePath = path))
        }
    }
}

interface RepositoryRepository {
    fun getAllRepositories(): Flow<List<RepositoryEntity>>
    fun getFavoriteRepositories(): Flow<List<RepositoryEntity>>
    suspend fun getRepositoryById(id: Long): RepositoryEntity?
    fun searchRepositories(query: String): Flow<List<RepositoryEntity>>
    suspend fun syncRepositories(): Result<Unit>
    suspend fun toggleFavorite(id: Long)
    suspend fun updateTodoFilePath(id: Long, path: String)
}
