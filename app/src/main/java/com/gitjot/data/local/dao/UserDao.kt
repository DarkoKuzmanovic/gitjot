package com.gitjot.data.local.dao

import androidx.room.*
import com.gitjot.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user LIMIT 1")
    fun getUser(): Flow<UserEntity?>
    
    @Query("SELECT * FROM user LIMIT 1")
    suspend fun getUserOnce(): UserEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long
    
    @Query("DELETE FROM user")
    suspend fun deleteUser(): Int
}
