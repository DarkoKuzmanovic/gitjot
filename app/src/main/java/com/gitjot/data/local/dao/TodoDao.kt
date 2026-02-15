package com.gitjot.data.local.dao

import androidx.room.*
import com.gitjot.data.local.entity.TodoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query("SELECT * FROM todos WHERE repoId = :repoId ORDER BY createdAt DESC")
    fun getTodosByRepo(repoId: Long): Flow<List<TodoEntity>>
    
    @Query("SELECT * FROM todos WHERE id = :id")
    suspend fun getTodoById(id: String): TodoEntity?
    
    @Query("SELECT * FROM todos WHERE syncStatus = :status")
    fun getTodosByStatus(status: String): Flow<List<TodoEntity>>
    
    @Query("SELECT * FROM todos WHERE repoId = :repoId AND syncStatus IN (:statuses)")
    fun getTodosByRepoAndStatuses(repoId: Long, statuses: List<String>): Flow<List<TodoEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodo(todo: TodoEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodos(todos: List<TodoEntity>): List<Long>
    
    @Update
    suspend fun updateTodo(todo: TodoEntity): Int
    
    @Delete
    suspend fun deleteTodo(todo: TodoEntity): Int
    
    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun deleteTodoById(id: String): Int
    
    @Query("DELETE FROM todos WHERE repoId = :repoId")
    suspend fun deleteTodosByRepo(repoId: Long): Int
    
    @Query("SELECT COUNT(*) FROM todos WHERE repoId = :repoId AND syncStatus IN ('PENDING', 'FAILED')")
    fun getPendingCount(repoId: Long): Flow<Int>
}
