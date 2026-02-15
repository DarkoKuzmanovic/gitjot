package com.gitjot.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.gitjot.data.local.dao.RepositoryDao
import com.gitjot.data.local.dao.TodoDao
import com.gitjot.data.local.dao.UserDao
import com.gitjot.data.local.entity.RepositoryEntity
import com.gitjot.data.local.entity.TodoEntity
import com.gitjot.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        RepositoryEntity::class,
        TodoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GitJotDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun repositoryDao(): RepositoryDao
    abstract fun todoDao(): TodoDao
}
