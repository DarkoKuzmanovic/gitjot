package com.gitjot.ui.todos

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gitjot.data.local.entity.Priority
import com.gitjot.data.local.entity.TodoCategory
import com.gitjot.data.repository.TodoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddEditTodoViewModel @Inject constructor(
    private val todoRepository: TodoRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val repoId: Long? = savedStateHandle.get<Long>("repoId")
    private val todoId: String? = savedStateHandle.get<String>("todoId")
    
    private val _content = MutableStateFlow("")
    val content: StateFlow<String> = _content.asStateFlow()
    
    private val _category = MutableStateFlow(TodoCategory.FEATURE)
    val category: StateFlow<TodoCategory> = _category.asStateFlow()
    
    private val _priority = MutableStateFlow(Priority.NORMAL)
    val priority: StateFlow<Priority> = _priority.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _isSaved = MutableStateFlow(false)
    val isSaved: StateFlow<Boolean> = _isSaved.asStateFlow()
    
    init {
        if (todoId != null) {
            loadTodo()
        }
    }
    
    private fun loadTodo() {
        viewModelScope.launch {
            todoId?.let { id ->
                val todo = todoRepository.getTodoById(id)
                todo?.let {
                    _content.value = it.content
                    _category.value = TodoCategory.valueOf(it.category)
                    _priority.value = Priority.valueOf(it.priority)
                }
            }
        }
    }
    
    fun onContentChange(newContent: String) {
        _content.value = newContent
    }
    
    fun onCategoryChange(newCategory: TodoCategory) {
        _category.value = newCategory
    }
    
    fun onPriorityChange(newPriority: Priority) {
        _priority.value = newPriority
    }
    
    fun saveTodo() {
        if (_content.value.isBlank()) return
        
        viewModelScope.launch {
            _isLoading.value = true
            try {
                if (todoId != null) {
                    todoRepository.updateTodo(
                        id = todoId,
                        content = _content.value,
                        category = _category.value,
                        priority = _priority.value
                    )
                } else if (repoId != null) {
                    todoRepository.createTodo(
                        repoId = repoId,
                        content = _content.value,
                        category = _category.value,
                        priority = _priority.value
                    )
                }
                _isSaved.value = true
            } finally {
                _isLoading.value = false
            }
        }
    }
}
