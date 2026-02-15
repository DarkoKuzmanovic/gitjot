package com.gitjot.ui.todos

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gitjot.data.local.entity.Priority
import com.gitjot.data.local.entity.SyncStatus
import com.gitjot.data.local.entity.TodoCategory
import com.gitjot.data.local.entity.TodoEntity
import com.gitjot.ui.theme.StatusConflict
import com.gitjot.ui.theme.StatusFailed
import com.gitjot.ui.theme.StatusPending
import com.gitjot.ui.theme.StatusSynced
import com.gitjot.ui.theme.StatusSyncing
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(
    repoId: Long,
    viewModel: TodoListViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onAddTodoClick: () -> Unit,
    onEditTodoClick: (String) -> Unit
) {
    val repository by viewModel.repository.collectAsState()
    val todos by viewModel.todos.collectAsState()
    val categoryFilter by viewModel.categoryFilter.collectAsState()
    val priorityFilter by viewModel.priorityFilter.collectAsState()
    val syncStatusFilter by viewModel.syncStatusFilter.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()
    val statusCounts by viewModel.statusCounts.collectAsState()
    val pendingCount by viewModel.pendingCount.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val syncError by viewModel.syncError.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showStatusCenter by rememberSaveable { mutableStateOf(false) }

    if (showStatusCenter) {
        ModalBottomSheet(
            onDismissRequest = { showStatusCenter = false }
        ) {
            SyncStatusCenterSheet(
                statusCounts = statusCounts,
                onRetryFailed = {
                    viewModel.retryFailedTodos()
                    showStatusCenter = false
                },
                onSyncNow = {
                    viewModel.syncTodos()
                    showStatusCenter = false
                }
            )
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(repository?.name ?: "Todos") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    if (pendingCount > 0) {
                        Badge(
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(pendingCount.toString())
                        }
                    }
                    IconButton(onClick = { showStatusCenter = true }) {
                        Icon(Icons.Default.Analytics, "Sync Status")
                    }
                }
            )
        },
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (pendingCount > 0) {
                    FloatingActionButton(
                        onClick = { viewModel.syncTodos() },
                        containerColor = MaterialTheme.colorScheme.secondary
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onSecondary
                            )
                        } else {
                            Icon(Icons.Default.CloudUpload, "Sync")
                        }
                    }
                }
                FloatingActionButton(onClick = onAddTodoClick) {
                    Icon(Icons.Default.Add, "Add Todo")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            syncError?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { viewModel.clearSyncError() }) {
                            Icon(Icons.Default.Close, "Dismiss")
                        }
                    }
                }
            }

            val isInitialLoading = repository == null && todos.isEmpty()

            if (isInitialLoading) {
                TodoListSkeleton()
            } else if (todos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(44.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "No todos yet",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Create your first todo and swipe right to queue sync when you're ready.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(onClick = onAddTodoClick) {
                                Text("Create First Todo")
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    TodoFiltersHeader(
                        categoryFilter = categoryFilter,
                        priorityFilter = priorityFilter,
                        syncStatusFilter = syncStatusFilter,
                        sortOption = sortOption,
                        onCategoryFilterSelected = viewModel::setCategoryFilter,
                        onPriorityFilterSelected = viewModel::setPriorityFilter,
                        onSyncStatusFilterSelected = viewModel::setSyncStatusFilter,
                        onSortSelected = viewModel::setSortOption,
                        onClearFilters = viewModel::clearFilters
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(todos, key = { it.id }) { todo ->
                            SwipeableTodoCard(
                                todo = todo,
                                onClick = { onEditTodoClick(todo.id) },
                                onQueueSync = {
                                    viewModel.queueTodoForSync(todo.id)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Todo queued for sync")
                                    }
                                },
                                onDelete = {
                                    viewModel.deleteTodo(todo)
                                    scope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = "Todo deleted",
                                            actionLabel = "Undo",
                                            withDismissAction = true
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.undoDelete()
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableTodoCard(
    todo: TodoEntity,
    onClick: () -> Unit,
    onQueueSync: () -> Unit,
    onDelete: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    onQueueSync()
                    false
                }

                SwipeToDismissBoxValue.EndToStart -> {
                    onDelete()
                    true
                }

                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val backgroundColor by animateColorAsState(
                targetValue = when (dismissState.targetValue) {
                    SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.secondaryContainer
                    SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.errorContainer
                    SwipeToDismissBoxValue.Settled -> MaterialTheme.colorScheme.surfaceVariant
                },
                label = "swipeBackground"
            )

            val alignment = when (dismissState.targetValue) {
                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                SwipeToDismissBoxValue.Settled -> Alignment.Center
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .background(backgroundColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = alignment
            ) {
                when (dismissState.targetValue) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CloudDone, contentDescription = null)
                            Text("Queue Sync")
                        }
                    }

                    SwipeToDismissBoxValue.EndToStart -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Delete")
                            Icon(Icons.Default.Delete, contentDescription = null)
                        }
                    }

                    SwipeToDismissBoxValue.Settled -> Unit
                }
            }
        }
    ) {
        TodoCard(
            todo = todo,
            onClick = onClick
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TodoCard(
    todo: TodoEntity,
    onClick: () -> Unit
) {
    val priority = Priority.valueOf(todo.priority)
    val category = TodoCategory.valueOf(todo.category)
    val syncStatus = SyncStatus.valueOf(todo.syncStatus)

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (priority) {
                            Priority.HIGH -> "🔴"
                            Priority.NORMAL -> "🟡"
                            Priority.LOW -> "🟢"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = todo.content,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AssistChip(
                        onClick = {},
                        label = { Text(category.name) },
                        enabled = false
                    )
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(
                                when (syncStatus) {
                                    SyncStatus.PENDING -> "Pending"
                                    SyncStatus.SYNCING -> "Syncing..."
                                    SyncStatus.SYNCED -> "Synced"
                                    SyncStatus.FAILED -> "Failed"
                                    SyncStatus.CONFLICT -> "Conflict"
                                }
                            )
                        },
                        enabled = false,
                        colors = AssistChipDefaults.assistChipColors(
                            disabledContainerColor = when (syncStatus) {
                                SyncStatus.PENDING -> StatusPending
                                SyncStatus.SYNCING -> StatusSyncing
                                SyncStatus.SYNCED -> StatusSynced
                                SyncStatus.FAILED -> StatusFailed
                                SyncStatus.CONFLICT -> StatusConflict
                            }
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun TodoFiltersHeader(
    categoryFilter: TodoCategory?,
    priorityFilter: Priority?,
    syncStatusFilter: SyncStatus?,
    sortOption: TodoSortOption,
    onCategoryFilterSelected: (TodoCategory?) -> Unit,
    onPriorityFilterSelected: (Priority?) -> Unit,
    onSyncStatusFilterSelected: (SyncStatus?) -> Unit,
    onSortSelected: (TodoSortOption) -> Unit,
    onClearFilters: () -> Unit
) {
    val hasCustomFilters = categoryFilter != null ||
        priorityFilter != null ||
        syncStatusFilter != null ||
        sortOption != TodoSortOption.NEWEST
    var showSortMenu by remember { mutableStateOf(false) }

    Surface(
        tonalElevation = 2.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Filters",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = categoryFilter == null,
                        onClick = { onCategoryFilterSelected(null) },
                        label = { Text("Category: All") }
                    )
                }
                items(TodoCategory.values()) { category ->
                    FilterChip(
                        selected = categoryFilter == category,
                        onClick = { onCategoryFilterSelected(category) },
                        label = { Text(category.name) }
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = priorityFilter == null,
                        onClick = { onPriorityFilterSelected(null) },
                        label = { Text("Priority: All") }
                    )
                }
                items(Priority.values()) { priority ->
                    FilterChip(
                        selected = priorityFilter == priority,
                        onClick = { onPriorityFilterSelected(priority) },
                        label = { Text(priority.name) }
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = syncStatusFilter == null,
                        onClick = { onSyncStatusFilterSelected(null) },
                        label = { Text("Status: All") }
                    )
                }
                items(SyncStatus.values()) { status ->
                    FilterChip(
                        selected = syncStatusFilter == status,
                        onClick = { onSyncStatusFilterSelected(status) },
                        label = { Text(status.name) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    OutlinedButton(onClick = { showSortMenu = true }) {
                        Text("Sort: ${sortOption.label}")
                    }
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        TodoSortOption.values().forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    onSortSelected(option)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }

                if (hasCustomFilters) {
                    TextButton(onClick = onClearFilters) {
                        Text("Clear")
                    }
                }
            }

            Text(
                text = "Tip: Swipe right to queue sync, swipe left to delete with undo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
private fun SyncStatusCenterSheet(
    statusCounts: Map<SyncStatus, Int>,
    onRetryFailed: () -> Unit,
    onSyncNow: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Sync Status Center",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        SyncStatus.values().forEach { status ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(status.name)
                Badge {
                    Text((statusCounts[status] ?: 0).toString())
                }
            }
        }

        Button(
            onClick = onSyncNow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sync Pending/Failed")
        }

        OutlinedButton(
            onClick = onRetryFailed,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Retry Failed")
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun TodoListSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(4) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(20.dp)
                            .background(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                                shape = MaterialTheme.shapes.small
                            )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.45f)
                            .height(14.dp)
                            .background(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                shape = MaterialTheme.shapes.small
                            )
                    )
                }
            }
        }
    }
}
