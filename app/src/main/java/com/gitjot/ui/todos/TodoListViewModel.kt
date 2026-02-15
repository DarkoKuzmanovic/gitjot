package com.gitjot.ui.todos

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gitjot.data.local.entity.Priority
import com.gitjot.data.local.entity.SyncStatus
import com.gitjot.data.local.entity.TodoCategory
import com.gitjot.data.local.entity.TodoEntity
import com.gitjot.data.repository.RepositoryRepository
import com.gitjot.data.repository.TodoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TodoListViewModel @Inject constructor(
    private val todoRepository: TodoRepository,
    private val repositoryRepository: RepositoryRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val repoId: Long = savedStateHandle.get<Long>("repoId") ?: 0L
    private var lastDeletedTodo: TodoEntity? = null
    
    val repository = flow {
        val repo = repositoryRepository.getRepositoryById(repoId)
        emit(repo)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val sourceTodos: StateFlow<List<TodoEntity>> = todoRepository.getTodosByRepo(repoId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _categoryFilter = MutableStateFlow<TodoCategory?>(null)
    val categoryFilter: StateFlow<TodoCategory?> = _categoryFilter.asStateFlow()

    private val _priorityFilter = MutableStateFlow<Priority?>(null)
    val priorityFilter: StateFlow<Priority?> = _priorityFilter.asStateFlow()

    private val _syncStatusFilter = MutableStateFlow<SyncStatus?>(null)
    val syncStatusFilter: StateFlow<SyncStatus?> = _syncStatusFilter.asStateFlow()

    private val _sortOption = MutableStateFlow(TodoSortOption.NEWEST)
    val sortOption: StateFlow<TodoSortOption> = _sortOption.asStateFlow()

    val statusCounts: StateFlow<Map<SyncStatus, Int>> = sourceTodos
        .map { todos ->
            SyncStatus.values().associateWith { status ->
                todos.count { it.syncStatus == status.name }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SyncStatus.values().associateWith { 0 }
        )

    val todos: StateFlow<List<TodoEntity>> = combine(
        sourceTodos,
        categoryFilter,
        priorityFilter,
        syncStatusFilter,
        sortOption
    ) { todos, category, priority, syncStatus, sort ->
        todos
            .asSequence()
            .filter { todo ->
                category == null || todo.category == category.name
            }
            .filter { todo ->
                priority == null || todo.priority == priority.name
            }
            .filter { todo ->
                syncStatus == null || todo.syncStatus == syncStatus.name
            }
            .let { filtered ->
                when (sort) {
                    TodoSortOption.NEWEST -> filtered.sortedByDescending { it.createdAt }
                    TodoSortOption.PRIORITY -> filtered.sortedBy { Priority.valueOf(it.priority).ordinal }
                    TodoSortOption.PENDING_FIRST -> filtered.sortedWith(
                        compareBy<TodoEntity> { todo ->
                            when (SyncStatus.valueOf(todo.syncStatus)) {
                                SyncStatus.PENDING -> 0
                                SyncStatus.FAILED -> 1
                                SyncStatus.SYNCING -> 2
                                SyncStatus.CONFLICT -> 3
                                SyncStatus.SYNCED -> 4
                            }
                        }.thenByDescending { it.createdAt }
                    )
                }
            }
            .toList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    
    val pendingCount: StateFlow<Int> = todoRepository.getPendingCount(repoId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
    
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()
    
    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError.asStateFlow()
    
    fun syncTodos() {
        if (_isSyncing.value) return

        viewModelScope.launch {
            _isSyncing.value = true
            _syncError.value = null
            todoRepository.syncTodos(repoId)
                .onSuccess {
                    _isSyncing.value = false
                }
                .onFailure { exception ->
                    _isSyncing.value = false
                    _syncError.value = exception.message ?: "Sync failed"
                }
        }
    }

    fun retryFailedTodos() {
        syncTodos()
    }

    fun queueTodoForSync(todoId: String) {
        viewModelScope.launch {
            val isQueued = todoRepository.queueTodoForSync(todoId)
            if (isQueued) {
                syncTodos()
            }
        }
    }

    fun deleteTodo(todo: TodoEntity) {
        viewModelScope.launch {
            lastDeletedTodo = todo
            todoRepository.deleteTodo(todo.id)
        }
    }

    fun undoDelete() {
        val todo = lastDeletedTodo ?: return
        viewModelScope.launch {
            todoRepository.restoreTodo(todo)
            lastDeletedTodo = null
        }
    }

    fun setCategoryFilter(category: TodoCategory?) {
        _categoryFilter.value = category
    }

    fun setPriorityFilter(priority: Priority?) {
        _priorityFilter.value = priority
    }

    fun setSyncStatusFilter(status: SyncStatus?) {
        _syncStatusFilter.value = status
    }

    fun setSortOption(option: TodoSortOption) {
        _sortOption.value = option
    }

    fun clearFilters() {
        _categoryFilter.value = null
        _priorityFilter.value = null
        _syncStatusFilter.value = null
        _sortOption.value = TodoSortOption.NEWEST
    }
    
    fun clearSyncError() {
        _syncError.value = null
    }
}

enum class TodoSortOption(val label: String) {
    NEWEST("Newest"),
    PRIORITY("Priority"),
    PENDING_FIRST("Pending First")
}
