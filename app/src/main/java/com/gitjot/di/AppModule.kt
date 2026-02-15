package com.gitjot.di

import android.content.Context
import androidx.room.Room
import com.gitjot.data.local.GitJotDatabase
import com.gitjot.data.local.dao.RepositoryDao
import com.gitjot.data.local.dao.TodoDao
import com.gitjot.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideGitJotDatabase(@ApplicationContext context: Context): GitJotDatabase {
        return Room.databaseBuilder(
            context,
            GitJotDatabase::class.java,
            "gitjot_db"
        ).build()
    }
    
    @Provides
    @Singleton
    fun provideUserDao(database: GitJotDatabase): UserDao {
        return database.userDao()
    }
    
    @Provides
    @Singleton
    fun provideRepositoryDao(database: GitJotDatabase): RepositoryDao {
        return database.repositoryDao()
    }
    
    @Provides
    @Singleton
    fun provideTodoDao(database: GitJotDatabase): TodoDao {
        return database.todoDao()
    }
}
