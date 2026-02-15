package com.gitjot.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey
    val id: String,
    val repoId: Long,
    val content: String,
    val category: String,
    val priority: String,
    val createdAt: Long,
    val syncStatus: String,
    val syncedAt: Long?,
    val commitSha: String?
)

enum class TodoCategory {
    FEATURE,
    BUG,
    REFACTOR,
    DOCS,
    IDEA,
    OTHER
}

enum class Priority {
    HIGH,
    NORMAL,
    LOW
}

enum class SyncStatus {
    PENDING,
    SYNCING,
    SYNCED,
    FAILED,
    CONFLICT
}
