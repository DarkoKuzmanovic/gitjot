package com.gitjot.data.local.dao

import androidx.room.*
import com.gitjot.data.local.entity.RepositoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RepositoryDao {
    @Query("SELECT * FROM repositories ORDER BY updatedAt DESC")
    fun getAllRepositories(): Flow<List<RepositoryEntity>>
    
    @Query("SELECT * FROM repositories WHERE isFavorite = 1 ORDER BY updatedAt DESC")
    fun getFavoriteRepositories(): Flow<List<RepositoryEntity>>
    
    @Query("SELECT * FROM repositories WHERE id = :id")
    suspend fun getRepositoryById(id: Long): RepositoryEntity?
    
    @Query("SELECT * FROM repositories WHERE name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    fun searchRepositories(query: String): Flow<List<RepositoryEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepository(repository: RepositoryEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepositories(repositories: List<RepositoryEntity>): List<Long>
    
    @Update
    suspend fun updateRepository(repository: RepositoryEntity): Int
    
    @Delete
    suspend fun deleteRepository(repository: RepositoryEntity): Int
    
    @Query("UPDATE repositories SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Long, isFavorite: Boolean): Int
    
    @Query("DELETE FROM repositories")
    suspend fun deleteAllRepositories(): Int
}
