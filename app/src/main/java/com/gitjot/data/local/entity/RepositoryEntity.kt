package com.gitjot.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "repositories")
data class RepositoryEntity(
    @PrimaryKey
    val id: Long,
    val name: String,
    val fullName: String,
    val description: String?,
    val language: String?,
    val isPrivate: Boolean,
    val defaultBranch: String,
    val htmlUrl: String,
    val updatedAt: String,
    val stargazersCount: Int,
    val isFavorite: Boolean = false,
    val todoFilePath: String = "TODO.md",
    val lastSyncedSha: String? = null,
    val lastSyncedAt: Long? = null
)
