# GitHub Todo Android App - Technical Specification

## Project Overview

An Android application that allows users to quickly capture todo items and commit them directly to Todo.md files in their GitHub repositories.

**App Name:** GitJot

---

## Data Models

### 1. User / Authentication

```kotlin
data class GitHubUser(
    val id: Long,
    val login: String,                    // GitHub username
    val avatarUrl: String,
    val name: String?,
    val email: String?
)

data class AuthToken(
    val accessToken: String,
    val tokenType: String,                // "bearer"
    val scope: String,                    // "repo,user"
    val createdAt: Long,
    val expiresAt: Long?                  // null if no expiration
)
```

### 2. Repository

```kotlin
data class Repository(
    val id: Long,
    val name: String,                     // e.g., "my-cool-app"
    val fullName: String,                 // e.g., "quzma/my-cool-app"
    val description: String?,
    val language: String?,                // Primary language
    val isPrivate: Boolean,
    val defaultBranch: String,            // e.g., "main"
    val htmlUrl: String,                  // Web URL
    val updatedAt: String,                // ISO 8601 timestamp
    val stargazersCount: Int,
    val isFavorite: Boolean = false,      // Local flag
    val todoFilePath: String = "TODO.md", // Configurable per repo
    val todoTemplate: TodoTemplate? = null
)

data class RepositoryCache(
    val repositories: List<Repository>,
    val lastFetchedAt: Long,              // Unix timestamp
    val etag: String?                     // For conditional requests
)
```

### 3. Todo Item

```kotlin
data class TodoItem(
    val id: String,                       // UUID generated locally
    val repoId: Long,                     // Foreign key to Repository
    val content: String,                  // The actual todo text
    val category: TodoCategory,
    val priority: Priority,
    val createdAt: Long,                  // Unix timestamp
    val syncStatus: SyncStatus,
    val syncedAt: Long?,                  // When it was committed
    val commitSha: String?                // Reference to the commit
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
    PENDING,                              // Not yet committed
    SYNCING,                              // Currently being committed
    SYNCED,                               // Successfully committed
    FAILED,                               // Commit failed
    CONFLICT                              // Merge conflict detected
}
```

### 4. Todo File State

```kotlin
data class TodoFile(
    val repoId: Long,
    val path: String,                     // e.g., "TODO.md"
    val sha: String,                      // Required for GitHub API updates
    val content: String,                  // Raw markdown content
    val parsedItems: List<ParsedTodoItem>,
    val lastFetchedAt: Long,
    val branch: String
)

data class ParsedTodoItem(
    val lineNumber: Int,
    val rawText: String,
    val isCompleted: Boolean,             // Parsed from [x] vs [ ]
    val category: TodoCategory?,          // Parsed from content
    val indent: Int                       // For nested items
)
```

### 5. Sync Queue

```kotlin
data class SyncQueueItem(
    val id: String,                       // UUID
    val repoId: Long,
    val todoItems: List<TodoItem>,        // Batch of items to commit
    val commitMessage: String,
    val status: SyncStatus,
    val attemptCount: Int,
    val lastAttemptAt: Long?,
    val errorMessage: String?,
    val createdAt: Long
)
```

### 6. User Preferences / Settings

```kotlin
data class AppSettings(
    val defaultCategory: TodoCategory,
    val defaultPriority: Priority,
    val autoSync: Boolean,                // Sync immediately or queue
    val syncOnWifiOnly: Boolean,
    val defaultCommitMessageTemplate: String,  // e.g., "Add todo: {content}"
    val todoFileNameDefault: String,      // Default filename for new repos
    val theme: AppTheme,
    val notificationWidgetEnabled: Boolean,
    val quickAddShortcutEnabled: Boolean
)

enum class AppTheme {
    LIGHT,
    DARK,
    SYSTEM
}

data class RepoSettings(
    val repoId: Long,
    val todoFilePath: String,             // Override default path
    val targetBranch: String,             // Override default branch
    val template: TodoTemplate,
    val commitMessageTemplate: String?    // Override default
)
```

### 7. Todo Templates

```kotlin
data class TodoTemplate(
    val id: String,
    val name: String,
    val sections: List<TemplateSection>,
    val itemFormat: ItemFormat
)

data class TemplateSection(
    val header: String,                   // e.g., "## Features"
    val category: TodoCategory,           // Maps to this category
    val order: Int
)

enum class ItemFormat {
    SIMPLE_LIST,                          // - Item text
    CHECKBOX,                             // - [ ] Item text
    CHECKBOX_WITH_CATEGORY,               // - [ ] [FEATURE] Item text
    CHECKBOX_WITH_DATE                    // - [ ] Item text (2024-01-15)
}
```

### 8. Activity / History Log

```kotlin
data class ActivityLogEntry(
    val id: String,
    val type: ActivityType,
    val repoId: Long,
    val repoName: String,
    val todoItemId: String?,
    val content: String,                  // Summary of the action
    val timestamp: Long,
    val commitSha: String?,
    val commitUrl: String?
)

enum class ActivityType {
    TODO_ADDED,
    TODO_COMPLETED,
    TODO_DELETED,
    SYNC_SUCCESS,
    SYNC_FAILED,
    REPO_FAVORITED,
    SETTINGS_CHANGED
}
```

---

## Database Schema (Room)

```kotlin
@Database(
    entities = [
        RepositoryEntity::class,
        TodoItemEntity::class,
        TodoFileEntity::class,
        SyncQueueEntity::class,
        RepoSettingsEntity::class,
        ActivityLogEntity::class
    ],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun repositoryDao(): RepositoryDao
    abstract fun todoItemDao(): TodoItemDao
    abstract fun todoFileDao(): TodoFileDao
    abstract fun syncQueueDao(): SyncQueueDao
    abstract fun repoSettingsDao(): RepoSettingsDao
    abstract fun activityLogDao(): ActivityLogDao
}
```

### Key DAOs

```kotlin
@Dao
interface RepositoryDao {
    @Query("SELECT * FROM repositories ORDER BY isFavorite DESC, updatedAt DESC")
    fun getAllRepositories(): Flow<List<RepositoryEntity>>
    
    @Query("SELECT * FROM repositories WHERE isFavorite = 1")
    fun getFavoriteRepositories(): Flow<List<RepositoryEntity>>
    
    @Query("SELECT * FROM repositories WHERE id = :repoId")
    suspend fun getRepositoryById(repoId: Long): RepositoryEntity?
    
    @Query("SELECT * FROM repositories WHERE fullName LIKE '%' || :query || '%'")
    fun searchRepositories(query: String): Flow<List<RepositoryEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(repos: List<RepositoryEntity>)
    
    @Query("UPDATE repositories SET isFavorite = :isFavorite WHERE id = :repoId")
    suspend fun setFavorite(repoId: Long, isFavorite: Boolean)
}

@Dao
interface TodoItemDao {
    @Query("SELECT * FROM todo_items WHERE repoId = :repoId ORDER BY createdAt DESC")
    fun getTodoItemsForRepo(repoId: Long): Flow<List<TodoItemEntity>>
    
    @Query("SELECT * FROM todo_items WHERE syncStatus = 'PENDING'")
    fun getPendingItems(): Flow<List<TodoItemEntity>>
    
    @Query("SELECT * FROM todo_items WHERE syncStatus = 'PENDING' AND repoId = :repoId")
    suspend fun getPendingItemsForRepo(repoId: Long): List<TodoItemEntity>
    
    @Insert
    suspend fun insert(item: TodoItemEntity): Long
    
    @Update
    suspend fun update(item: TodoItemEntity)
    
    @Query("UPDATE todo_items SET syncStatus = :status, syncedAt = :syncedAt, commitSha = :commitSha WHERE id = :itemId")
    suspend fun updateSyncStatus(itemId: String, status: String, syncedAt: Long?, commitSha: String?)
}

@Dao
interface SyncQueueDao {
    @Query("SELECT * FROM sync_queue WHERE status IN ('PENDING', 'FAILED') ORDER BY createdAt ASC")
    fun getQueuedItems(): Flow<List<SyncQueueEntity>>
    
    @Insert
    suspend fun insert(item: SyncQueueEntity)
    
    @Query("DELETE FROM sync_queue WHERE id = :id")
    suspend fun delete(id: String)
    
    @Query("UPDATE sync_queue SET status = :status, attemptCount = attemptCount + 1, lastAttemptAt = :timestamp, errorMessage = :error WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, timestamp: Long, error: String?)
}
```

---

## UI/UX Flow

### App Navigation Structure

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           NAVIGATION GRAPH                               │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│   ┌──────────┐      ┌──────────────┐      ┌─────────────────────────┐   │
│   │  Splash  │─────►│    Auth      │─────►│         Home            │   │
│   │  Screen  │      │   Screen     │      │   (Bottom Nav Host)     │   │
│   └──────────┘      └──────────────┘      └───────────┬─────────────┘   │
│                                                       │                  │
│                     ┌─────────────────────────────────┼─────────────┐   │
│                     │                                 │             │   │
│                     ▼                                 ▼             ▼   │
│              ┌─────────────┐                  ┌────────────┐  ┌────────┐│
│              │   Repos     │                  │  Activity  │  │Settings││
│              │    Tab      │                  │    Tab     │  │  Tab   ││
│              └──────┬──────┘                  └────────────┘  └────────┘│
│                     │                                                    │
│                     ▼                                                    │
│              ┌─────────────┐      ┌─────────────┐                       │
│              │ Repo Detail │─────►│  Add Todo   │                       │
│              │   Screen    │      │   Sheet     │                       │
│              └─────────────┘      └─────────────┘                       │
│                                                                          │
│   ┌─────────────────────────────────────────────────────────────────┐   │
│   │                     QUICK ENTRY POINTS                           │   │
│   │  • Home Widget ──────────────────────────► Add Todo Sheet       │   │
│   │  • Quick Settings Tile ──────────────────► Add Todo Sheet       │   │
│   │  • Share Intent ─────────────────────────► Add Todo Sheet       │   │
│   │  • Notification Action ──────────────────► Add Todo Sheet       │   │
│   └─────────────────────────────────────────────────────────────────┘   │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

### Screen-by-Screen Breakdown

#### 1. Splash Screen
```
┌─────────────────────────────┐
│                             │
│                             │
│                             │
│         [App Logo]          │
│                             │
│          GitJot             │
│                             │
│        ○ ○ ○ (loading)      │
│                             │
│                             │
│                             │
└─────────────────────────────┘

Purpose: Check auth state, load cached data
Duration: Max 2 seconds
Transitions:
  - Has valid token → Home
  - No token → Auth Screen
```

#### 2. Auth Screen
```
┌─────────────────────────────┐
│                             │
│         [App Logo]          │
│                             │
│    Capture ideas instantly  │
│    Push to your repos       │
│                             │
│  ┌───────────────────────┐  │
│  │  ◉ Sign in with GitHub │  │
│  └───────────────────────┘  │
│                             │
│   We only access your repos │
│   to read/write TODO.md     │
│                             │
│                             │
└─────────────────────────────┘

Flow:
1. User taps "Sign in with GitHub"
2. Opens Custom Tab with GitHub OAuth
3. User authorizes app
4. Redirect back with code
5. Exchange code for token
6. Navigate to Home

Error States:
- Network error → Retry button
- Auth denied → Explanation + retry
- Auth cancelled → Stay on screen
```

#### 3. Home Screen (Repos Tab - Default)
```
┌─────────────────────────────┐
│ GitJot                [👤]  │
├─────────────────────────────┤
│ ┌─────────────────────────┐ │
│ │ 🔍 Search repositories  │ │
│ └─────────────────────────┘ │
│                             │
│ ★ FAVORITES                 │
│ ┌─────────────────────────┐ │
│ │ 📁 my-cool-app          │ │
│ │    3 pending • Kotlin   │ │
│ ├─────────────────────────┤ │
│ │ 📁 website              │ │
│ │    synced • TypeScript  │ │
│ └─────────────────────────┘ │
│                             │
│ ALL REPOS                   │
│ ┌─────────────────────────┐ │
│ │ 📁 dotfiles             │ │
│ │    1 pending • Shell    │ │
│ ├─────────────────────────┤ │
│ │ 📁 old-project     ···  │ │
│ └─────────────────────────┘ │
│                             │
│         [＋ FAB]            │
├─────────────────────────────┤
│  [Repos]  [Activity] [⚙️]   │
└─────────────────────────────┘

Interactions:
- Tap repo → Repo Detail Screen
- Long press repo → Context menu (Favorite, Settings, Open on GitHub)
- Pull down → Refresh repo list
- Tap search → Filter repos locally
- Tap FAB → Quick Add Sheet (with repo picker)
- Tap avatar → Account info / Logout

Repo List Item States:
- "3 pending" = unsynced items (orange dot)
- "synced" = all items committed (green checkmark)
- "sync failed" = needs attention (red dot)
```

#### 4. Repo Detail Screen
```
┌─────────────────────────────┐
│ ← my-cool-app         [⋮]  │
├─────────────────────────────┤
│                             │
│ ┌─────────────────────────┐ │
│ │ PENDING (3)        [Sync]│ │
│ ├─────────────────────────┤ │
│ │ ☐ Add dark mode support │ │
│ │   FEATURE • High • 2m   │ │
│ ├─────────────────────────┤ │
│ │ ☐ Fix login crash       │ │
│ │   BUG • High • 5m       │ │
│ ├─────────────────────────┤ │
│ │ ☐ Refactor API layer    │ │
│ │   REFACTOR • Normal • 1h│ │
│ └─────────────────────────┘ │
│                             │
│ ┌─────────────────────────┐ │
│ │ IN TODO.MD              │ │
│ ├─────────────────────────┤ │
│ │ ☑ Setup CI pipeline     │ │
│ │   FEATURE • Synced 2d   │ │
│ ├─────────────────────────┤ │
│ │ ☐ Write unit tests      │ │
│ │   DOCS • Synced 1w      │ │
│ └─────────────────────────┘ │
│                             │
│         [＋ FAB]            │
└─────────────────────────────┘

Sections:
1. PENDING - Local items not yet committed
2. IN TODO.MD - Items fetched from remote file

Interactions:
- Tap item → Edit todo sheet
- Swipe left → Delete (with undo snackbar)
- Swipe right → Mark complete/incomplete
- Tap [Sync] → Commit pending items now
- Tap FAB → Add Todo Sheet (repo pre-selected)
- Tap [⋮] → Repo settings, Open on GitHub, View TODO.md

Overflow Menu [⋮]:
┌─────────────────────┐
│ ★ Add to favorites  │
│ ⚙️ Repo settings    │
│ 📄 View TODO.md     │
│ 🔗 Open on GitHub   │
│ 🔄 Force refresh    │
└─────────────────────┘
```

#### 5. Add Todo Sheet (Bottom Sheet)
```
┌─────────────────────────────┐
│ ═══════════════════════════ │  ← Drag handle
│                             │
│ Add Todo                    │
│                             │
│ Repository                  │
│ ┌─────────────────────────┐ │
│ │ 📁 my-cool-app        ▼ │ │
│ └─────────────────────────┘ │
│                             │
│ What needs to be done?      │
│ ┌─────────────────────────┐ │
│ │                         │ │
│ │ Add user preferences    │ │
│ │ screen with theme       │ │
│ │ selection               │ │
│ │                         │ │
│ └─────────────────────────┘ │
│                             │
│ Category                    │
│ [FEATURE] [BUG] [REFACTOR]  │
│ [DOCS] [IDEA] [OTHER]       │
│                             │
│ Priority                    │
│ ( ) High  (•) Normal  ( ) Low│
│                             │
│ ┌─────────────────────────┐ │
│ │      Add Todo           │ │  ← Primary button
│ └─────────────────────────┘ │
│                             │
│   [ Add & Sync Now ]        │  ← Secondary action
│                             │
└─────────────────────────────┘

States:
- Empty → "Add Todo" button disabled
- Filled → "Add Todo" enabled
- Submitting → Loading indicator
- Success → Sheet dismisses, snackbar shows

Entry Points:
1. FAB from Home → Repo picker shown
2. FAB from Repo Detail → Repo pre-selected, picker hidden
3. Widget → Repo picker or last-used repo
4. Share intent → Text pre-filled, repo picker shown
5. Quick tile → Opens to empty state

Keyboard Behavior:
- Sheet expands when keyboard opens
- "Done" on keyboard = "Add Todo"
```

#### 6. Activity Tab
```
┌─────────────────────────────┐
│ Activity                    │
├─────────────────────────────┤
│                             │
│ TODAY                       │
│ ┌─────────────────────────┐ │
│ │ ✓ Synced 3 items        │ │
│ │   my-cool-app • 2:34 PM │ │
│ ├─────────────────────────┤ │
│ │ + Added "Fix login..."  │ │
│ │   my-cool-app • 2:30 PM │ │
│ ├─────────────────────────┤ │
│ │ + Added "Add dark..."   │ │
│ │   my-cool-app • 11:20 AM│ │
│ └─────────────────────────┘ │
│                             │
│ YESTERDAY                   │
│ ┌─────────────────────────┐ │
│ │ ✓ Synced 1 item         │ │
│ │   website • 6:45 PM     │ │
│ ├─────────────────────────┤ │
│ │ ✗ Sync failed           │ │
│ │   dotfiles • 3:12 PM    │ │
│ │   [Retry]               │ │
│ └─────────────────────────┘ │
│                             │
│ LAST WEEK                   │
│ ┌─────────────────────────┐ │
│ │ ...                     │ │
│ └─────────────────────────┘ │
│                             │
├─────────────────────────────┤
│  [Repos]  [Activity] [⚙️]   │
└─────────────────────────────┘

Interactions:
- Tap sync entry → Open commit on GitHub
- Tap failed entry → Show error, retry option
- Tap added entry → Open repo detail
```

#### 7. Settings Tab
```
┌─────────────────────────────┐
│ Settings                    │
├─────────────────────────────┤
│                             │
│ ACCOUNT                     │
│ ┌─────────────────────────┐ │
│ │ 👤 quzma                │ │
│ │    darko@example.com    │ │
│ │                 [Logout]│ │
│ └─────────────────────────┘ │
│                             │
│ DEFAULTS                    │
│ ┌─────────────────────────┐ │
│ │ Default category        │ │
│ │ FEATURE               ▶ │ │
│ ├─────────────────────────┤ │
│ │ Default priority        │ │
│ │ Normal                ▶ │ │
│ ├─────────────────────────┤ │
│ │ Todo filename           │ │
│ │ TODO.md               ▶ │ │
│ ├─────────────────────────┤ │
│ │ Commit message template │ │
│ │ "Add todo: {content}" ▶ │ │
│ └─────────────────────────┘ │
│                             │
│ SYNC                        │
│ ┌─────────────────────────┐ │
│ │ Auto-sync            [●]│ │
│ ├─────────────────────────┤ │
│ │ Sync on Wi-Fi only   [○]│ │
│ └─────────────────────────┘ │
│                             │
│ APPEARANCE                  │
│ ┌─────────────────────────┐ │
│ │ Theme                   │ │
│ │ System default        ▶ │ │
│ └─────────────────────────┘ │
│                             │
│ SHORTCUTS                   │
│ ┌─────────────────────────┐ │
│ │ Home widget          [●]│ │
│ ├─────────────────────────┤ │
│ │ Quick Settings tile  [●]│ │
│ └─────────────────────────┘ │
│                             │
│ ABOUT                       │
│ ┌─────────────────────────┐ │
│ │ Version 1.0.0           │ │
│ │ View on GitHub        ▶ │ │
│ │ Privacy Policy        ▶ │ │
│ └─────────────────────────┘ │
│                             │
├─────────────────────────────┤
│  [Repos]  [Activity] [⚙️]   │
└─────────────────────────────┘
```

#### 8. Repo Settings Screen
```
┌─────────────────────────────┐
│ ← my-cool-app Settings      │
├─────────────────────────────┤
│                             │
│ TODO FILE                   │
│ ┌─────────────────────────┐ │
│ │ File path               │ │
│ │ TODO.md               ▶ │ │
│ ├─────────────────────────┤ │
│ │ Target branch           │ │
│ │ main                  ▶ │ │
│ └─────────────────────────┘ │
│                             │
│ TEMPLATE                    │
│ ┌─────────────────────────┐ │
│ │ Format                  │ │
│ │ Checkbox with category▶ │ │
│ ├─────────────────────────┤ │
│ │ Preview                 │ │
│ │ ┌─────────────────────┐ │ │
│ │ │ ## Features         │ │ │
│ │ │ - [ ] [FEATURE] ... │ │ │
│ │ │                     │ │ │
│ │ │ ## Bugs             │ │ │
│ │ │ - [ ] [BUG] ...     │ │ │
│ │ └─────────────────────┘ │ │
│ └─────────────────────────┘ │
│                             │
│ COMMIT                      │
│ ┌─────────────────────────┐ │
│ │ Custom commit message   │ │
│ │ (use app default)     ▶ │ │
│ └─────────────────────────┘ │
│                             │
│ ┌─────────────────────────┐ │
│ │    Reset to Defaults    │ │
│ └─────────────────────────┘ │
│                             │
└─────────────────────────────┘
```

### Widgets & Quick Actions

#### Home Screen Widget (Small - 2x1)
```
┌─────────────────────────────┐
│  GitJot       [＋]          │
│  3 pending                  │
└─────────────────────────────┘

Tap [+] → Opens Add Todo Sheet
Tap anywhere else → Opens app
```

#### Home Screen Widget (Medium - 4x2)
```
┌─────────────────────────────────────────────────┐
│  GitJot                                    [＋]     │
├─────────────────────────────────────────────────┤
│  📁 my-cool-app         3 pending    [→]       │
│  📁 website             synced       [→]       │
│  📁 dotfiles            1 pending    [→]       │
└─────────────────────────────────────────────────┘

Tap [+] → Add Todo Sheet
Tap [→] → Opens Repo Detail
Tap repo name → Opens Repo Detail
```

#### Quick Settings Tile
```
┌─────────┐
│   📝    │
│ GitJot  │
└─────────┘

Tap → Opens Add Todo Sheet directly
Long press → Opens app settings
```

#### Share Intent Handler
```
When user shares text to GitJot:

1. App receives shared text
2. Opens Add Todo Sheet
3. Text pre-filled in content field
4. User selects repo and category
5. Saves todo
```

### User Flows

#### Flow 1: First-Time User
```
1. Open app
2. Splash screen (brief)
3. Auth screen with GitHub sign-in
4. Authorize in browser
5. Return to app → Home screen
6. See empty state: "No repositories yet"
7. Pull to refresh → Repos load
8. Tap a repo → Repo Detail
9. Tap FAB → Add first todo
10. See success snackbar
```

#### Flow 2: Quick Capture (Power User)
```
1. Idea strikes while on the go
2. Pull down notification shade
3. Tap Quick Settings tile
4. Add Todo Sheet opens immediately
5. Type idea, select repo from recents
6. Tap "Add & Sync Now"
7. Done in < 10 seconds
```

#### Flow 3: Review & Sync
```
1. Open app
2. See repos with pending count badges
3. Tap repo with pending items
4. Review items in PENDING section
5. Swipe to delete any bad ideas
6. Tap [Sync] button
7. Watch items move to IN TODO.MD section
8. Optional: Tap synced item → Opens commit on GitHub
```

#### Flow 4: Share Intent
```
1. Reading article, find relevant idea
2. Select text, tap Share
3. Choose RepoTodo
4. Add Todo Sheet opens with text
5. Select repo, adjust category
6. Save
```

### Empty States

#### No Repositories
```
┌─────────────────────────────┐
│                             │
│         [📂 icon]           │
│                             │
│   No repositories found     │
│                             │
│   Make sure you have repos  │
│   on GitHub and pull to     │
│   refresh.                  │
│                             │
│   [Refresh]                 │
│                             │
└─────────────────────────────┘
```

#### No Todos in Repo
```
┌─────────────────────────────┐
│                             │
│         [✨ icon]           │
│                             │
│   No todos yet              │
│                             │
│   Tap + to capture your     │
│   first idea for this repo  │
│                             │
└─────────────────────────────┘
```

#### No Activity
```
┌─────────────────────────────┐
│                             │
│         [📋 icon]           │
│                             │
│   No activity yet           │
│                             │
│   Your sync history will    │
│   appear here               │
│                             │
└─────────────────────────────┘
```

### Error States & Feedback

#### Sync Failed
```
┌─────────────────────────────┐
│ ⚠️ Sync failed              │
│                             │
│ Could not reach GitHub.     │
│ Your todos are saved        │
│ locally and will sync       │
│ when connection is back.    │
│                             │
│ [Retry Now]  [Dismiss]      │
└─────────────────────────────┘
```

#### Conflict Detected
```
┌─────────────────────────────┐
│ ⚠️ Conflict detected        │
│                             │
│ TODO.md was modified on     │
│ GitHub. How should we       │
│ handle this?                │
│                             │
│ [Keep my changes]           │
│ [Keep GitHub version]       │
│ [Merge both]                │
│ [View diff]                 │
└─────────────────────────────┘
```

#### Offline Banner
```
┌─────────────────────────────┐
│ 📴 Offline - Changes saved  │
│    locally                  │
└─────────────────────────────┘
(Appears at top of screen when offline)
```

### Snackbars & Toasts

```
✓ Todo added                    [View]
✓ 3 todos synced to my-cool-app [View Commit]
✓ Todo deleted                  [Undo]
✓ Added to favorites
⚠️ Sync failed                  [Retry]
```

### Animations & Micro-interactions

1. **Pull to refresh** - Standard Material pull indicator
2. **FAB press** - Ripple + slight scale
3. **Item added** - Slide in from bottom with fade
4. **Item deleted** - Slide out to left with fade
5. **Sync in progress** - Circular progress on sync button
6. **Item synced** - Checkmark animation, move to synced section
7. **Category chip selection** - Scale bounce + color fill
8. **Bottom sheet** - Standard Material bottom sheet behavior
9. **Tab switch** - Crossfade between tab contents

### Accessibility Considerations

1. All interactive elements have minimum 48dp touch targets
2. Content descriptions for all icons
3. Support for TalkBack screen reader
4. High contrast mode support
5. Dynamic text sizing support
6. Reduced motion option respects system settings

---

## Technical Architecture

### Architecture Pattern: MVVM + Clean Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        PRESENTATION LAYER                        │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────────┐  │
│  │   Screens   │  │  ViewModels │  │      UI State          │  │
│  │  (Compose)  │◄─┤             │◄─┤   (StateFlow/Flow)     │  │
│  └─────────────┘  └──────┬──────┘  └─────────────────────────┘  │
└──────────────────────────┼──────────────────────────────────────┘
                           │
┌──────────────────────────┼──────────────────────────────────────┐
│                      DOMAIN LAYER                                │
│  ┌─────────────────┐  ┌──┴───────────┐  ┌────────────────────┐  │
│  │    Use Cases    │  │  Repository  │  │   Domain Models    │  │
│  │                 │  │  Interfaces  │  │                    │  │
│  └─────────────────┘  └──────────────┘  └────────────────────┘  │
└──────────────────────────┼──────────────────────────────────────┘
                           │
┌──────────────────────────┼──────────────────────────────────────┐
│                       DATA LAYER                                 │
│  ┌────────────────────┐  │  ┌────────────────────────────────┐  │
│  │   Repository Impl  │◄─┘  │        Data Sources            │  │
│  │                    │     │  ┌──────────┐  ┌────────────┐  │  │
│  └────────────────────┘     │  │  Remote  │  │   Local    │  │  │
│                             │  │ (GitHub) │  │  (Room)    │  │  │
│                             │  └──────────┘  └────────────┘  │  │
│                             └────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

### Module Structure

```
app/
├── src/main/java/com/quzma/gitjot/
│   ├── App.kt                          # Application class
│   ├── di/                             # Dependency Injection
│   │   ├── AppModule.kt
│   │   ├── NetworkModule.kt
│   │   ├── DatabaseModule.kt
│   │   └── RepositoryModule.kt
│   │
│   ├── data/
│   │   ├── local/
│   │   │   ├── database/
│   │   │   │   ├── AppDatabase.kt
│   │   │   │   ├── entities/
│   │   │   │   └── dao/
│   │   │   ├── datastore/
│   │   │   │   └── SettingsDataStore.kt
│   │   │   └── TokenManager.kt
│   │   │
│   │   ├── remote/
│   │   │   ├── api/
│   │   │   │   ├── GitHubApi.kt
│   │   │   │   └── AuthInterceptor.kt
│   │   │   ├── dto/
│   │   │   │   ├── RepositoryDto.kt
│   │   │   │   ├── ContentDto.kt
│   │   │   │   └── UserDto.kt
│   │   │   └── GitHubAuthManager.kt
│   │   │
│   │   ├── repository/
│   │   │   ├── AuthRepositoryImpl.kt
│   │   │   ├── RepoRepositoryImpl.kt
│   │   │   ├── TodoRepositoryImpl.kt
│   │   │   └── SyncRepositoryImpl.kt
│   │   │
│   │   └── mapper/
│   │       ├── RepositoryMapper.kt
│   │       └── TodoMapper.kt
│   │
│   ├── domain/
│   │   ├── model/
│   │   │   ├── Repository.kt
│   │   │   ├── TodoItem.kt
│   │   │   ├── TodoFile.kt
│   │   │   └── SyncResult.kt
│   │   │
│   │   ├── repository/
│   │   │   ├── AuthRepository.kt
│   │   │   ├── RepoRepository.kt
│   │   │   ├── TodoRepository.kt
│   │   │   └── SyncRepository.kt
│   │   │
│   │   └── usecase/
│   │       ├── auth/
│   │       │   ├── LoginUseCase.kt
│   │       │   └── LogoutUseCase.kt
│   │       ├── repo/
│   │       │   ├── GetRepositoriesUseCase.kt
│   │       │   ├── SearchRepositoriesUseCase.kt
│   │       │   └── ToggleFavoriteUseCase.kt
│   │       ├── todo/
│   │       │   ├── AddTodoUseCase.kt
│   │       │   ├── GetTodosForRepoUseCase.kt
│   │       │   ├── CompleteTodoUseCase.kt
│   │       │   └── ParseTodoFileUseCase.kt
│   │       └── sync/
│   │           ├── SyncTodosUseCase.kt
│   │           ├── ProcessSyncQueueUseCase.kt
│   │           └── ResolveConflictUseCase.kt
│   │
│   ├── presentation/
│   │   ├── navigation/
│   │   │   ├── NavGraph.kt
│   │   │   └── Screen.kt
│   │   │
│   │   ├── theme/
│   │   │   ├── Theme.kt
│   │   │   ├── Color.kt
│   │   │   └── Typography.kt
│   │   │
│   │   ├── components/
│   │   │   ├── TodoItemCard.kt
│   │   │   ├── RepoListItem.kt
│   │   │   ├── QuickAddSheet.kt
│   │   │   ├── CategoryChip.kt
│   │   │   └── SyncStatusIndicator.kt
│   │   │
│   │   └── screens/
│   │       ├── auth/
│   │       │   ├── AuthScreen.kt
│   │       │   └── AuthViewModel.kt
│   │       ├── home/
│   │       │   ├── HomeScreen.kt
│   │       │   └── HomeViewModel.kt
│   │       ├── repolist/
│   │       │   ├── RepoListScreen.kt
│   │       │   └── RepoListViewModel.kt
│   │       ├── repodetail/
│   │       │   ├── RepoDetailScreen.kt
│   │       │   └── RepoDetailViewModel.kt
│   │       ├── addtodo/
│   │       │   ├── AddTodoScreen.kt
│   │       │   └── AddTodoViewModel.kt
│   │       ├── settings/
│   │       │   ├── SettingsScreen.kt
│   │       │   └── SettingsViewModel.kt
│   │       └── activity/
│   │           ├── ActivityScreen.kt
│   │           └── ActivityViewModel.kt
│   │
│   ├── service/
│   │   ├── SyncWorker.kt               # WorkManager for background sync
│   │   └── QuickAddTileService.kt      # Quick Settings tile
│   │
│   └── widget/
│       ├── QuickAddWidget.kt           # Home screen widget
│       └── WidgetConfigActivity.kt
│
├── src/main/res/
│   ├── layout/
│   ├── values/
│   └── xml/
│       └── widget_info.xml
│
└── build.gradle.kts
```

---

## GitHub API Integration

### Required Endpoints

```kotlin
interface GitHubApi {
    
    // === Authentication ===
    @POST("https://github.com/login/oauth/access_token")
    @Headers("Accept: application/json")
    suspend fun getAccessToken(
        @Body request: AccessTokenRequest
    ): AccessTokenResponse
    
    // === User ===
    @GET("user")
    suspend fun getCurrentUser(): UserDto
    
    // === Repositories ===
    @GET("user/repos")
    suspend fun getUserRepositories(
        @Query("per_page") perPage: Int = 100,
        @Query("page") page: Int = 1,
        @Query("sort") sort: String = "updated",
        @Query("direction") direction: String = "desc",
        @Header("If-None-Match") etag: String? = null
    ): Response<List<RepositoryDto>>
    
    @GET("repos/{owner}/{repo}")
    suspend fun getRepository(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): RepositoryDto
    
    // === Contents (for Todo.md) ===
    @GET("repos/{owner}/{repo}/contents/{path}")
    suspend fun getFileContents(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("path") path: String,
        @Query("ref") ref: String? = null
    ): ContentDto
    
    @PUT("repos/{owner}/{repo}/contents/{path}")
    suspend fun createOrUpdateFile(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("path") path: String,
        @Body request: UpdateFileRequest
    ): UpdateFileResponse
    
    // === Search (optional, for repo search) ===
    @GET("search/repositories")
    suspend fun searchRepositories(
        @Query("q") query: String,
        @Query("per_page") perPage: Int = 30
    ): SearchResponse<RepositoryDto>
}

// DTOs for API requests/responses
data class AccessTokenRequest(
    @SerializedName("client_id") val clientId: String,
    @SerializedName("client_secret") val clientSecret: String,
    @SerializedName("code") val code: String
)

data class UpdateFileRequest(
    val message: String,
    val content: String,                  // Base64 encoded
    val sha: String?,                     // Required for updates, null for create
    val branch: String?
)

data class ContentDto(
    val name: String,
    val path: String,
    val sha: String,
    val size: Int,
    val content: String?,                 // Base64 encoded
    val encoding: String?,
    @SerializedName("download_url") val downloadUrl: String?
)
```

### OAuth Flow

```kotlin
class GitHubAuthManager(
    private val context: Context,
    private val tokenManager: TokenManager
) {
    companion object {
        const val CLIENT_ID = "your_github_client_id"
        const val REDIRECT_URI = "gitjot://callback"
        const val AUTH_URL = "https://github.com/login/oauth/authorize"
        const val SCOPES = "repo user"
    }
    
    fun getAuthorizationUrl(): String {
        return "$AUTH_URL?" +
            "client_id=$CLIENT_ID&" +
            "redirect_uri=$REDIRECT_URI&" +
            "scope=$SCOPES&" +
            "state=${generateState()}"
    }
    
    suspend fun handleCallback(code: String, state: String): Result<AuthToken> {
        // Exchange code for token
        // Store token securely
    }
}
```

---

## Sync Logic

### Sync Strategy

```kotlin
class SyncTodosUseCase(
    private val todoRepository: TodoRepository,
    private val gitHubApi: GitHubApi,
    private val todoFileParser: TodoFileParser
) {
    suspend operator fun invoke(repoId: Long): SyncResult {
        // 1. Get pending local items
        val pendingItems = todoRepository.getPendingItemsForRepo(repoId)
        if (pendingItems.isEmpty()) return SyncResult.NothingToSync
        
        // 2. Fetch current Todo.md from GitHub
        val (owner, repo) = getOwnerAndRepo(repoId)
        val currentFile = try {
            gitHubApi.getFileContents(owner, repo, "TODO.md")
        } catch (e: HttpException) {
            if (e.code() == 404) null else throw e
        }
        
        // 3. Parse existing content or create new
        val existingContent = currentFile?.content?.let { 
            Base64.decode(it, Base64.DEFAULT).toString(Charsets.UTF_8)
        } ?: getDefaultTemplate()
        
        // 4. Merge new items into content
        val newContent = todoFileParser.appendItems(existingContent, pendingItems)
        
        // 5. Commit to GitHub
        val result = gitHubApi.createOrUpdateFile(
            owner = owner,
            repo = repo,
            path = "TODO.md",
            request = UpdateFileRequest(
                message = generateCommitMessage(pendingItems),
                content = Base64.encodeToString(newContent.toByteArray(), Base64.NO_WRAP),
                sha = currentFile?.sha,
                branch = null  // Use default branch
            )
        )
        
        // 6. Update local items as synced
        pendingItems.forEach { item ->
            todoRepository.updateSyncStatus(
                itemId = item.id,
                status = SyncStatus.SYNCED,
                syncedAt = System.currentTimeMillis(),
                commitSha = result.commit.sha
            )
        }
        
        return SyncResult.Success(result.commit.sha)
    }
}
```

### Conflict Resolution

```kotlin
sealed class ConflictResolution {
    object KeepLocal : ConflictResolution()
    object KeepRemote : ConflictResolution()
    object MergeBoth : ConflictResolution()
    data class Manual(val resolvedContent: String) : ConflictResolution()
}
```

---

## Background Sync with WorkManager

```kotlin
class SyncWorker(
    context: Context,
    params: WorkerParameters,
    private val syncRepository: SyncRepository
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        return try {
            syncRepository.processQueue()
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
    
    companion object {
        fun enqueuePeriodicSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            
            val request = PeriodicWorkRequestBuilder<SyncWorker>(
                15, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    1, TimeUnit.MINUTES
                )
                .build()
            
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    "todo_sync",
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
        }
    }
}
```

---

## Key Dependencies (build.gradle.kts)

```kotlin
dependencies {
    // Core Android
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    
    // Compose
    implementation(platform("androidx.compose:compose-bom:2024.01.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.navigation:navigation-compose:2.7.6")
    
    // Dependency Injection
    implementation("com.google.dagger:hilt-android:2.50")
    kapt("com.google.dagger:hilt-compiler:2.50")
    implementation("androidx.hilt:hilt-navigation-compose:1.1.0")
    implementation("androidx.hilt:hilt-work:1.1.0")
    
    // Networking
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    
    // Local Storage
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")
    implementation("androidx.datastore:datastore-preferences:1.0.0")
    
    // Security (for token storage)
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    
    // Background Work
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    
    // Browser (for OAuth)
    implementation("androidx.browser:browser:1.7.0")
    
    // Widget
    implementation("androidx.glance:glance-appwidget:1.0.0")
}
```

---

## Quick Start Checklist

1. [ ] Register GitHub OAuth App (Settings > Developer settings > OAuth Apps)
   - Homepage URL: `https://your-app-url.com`
   - Callback URL: `gitjot://callback`
   
2. [ ] Set up project structure with Hilt DI

3. [ ] Implement OAuth flow with Custom Tabs

4. [ ] Create Room database and DAOs

5. [ ] Implement GitHub API with Retrofit

6. [ ] Build repository list screen

7. [ ] Build add todo screen with category/priority selection

8. [ ] Implement sync logic

9. [ ] Add WorkManager for background sync

10. [ ] Create home screen widget

11. [ ] Add Quick Settings tile

---

## Future Enhancements (v2+)

- GitLab / Bitbucket support
- Multiple file support (CHANGELOG.md, IDEAS.md)
- Rich markdown editor
- Share intent receiver
- Voice input
- Wear OS companion app
- GitHub Issues integration (create issues from todos)
