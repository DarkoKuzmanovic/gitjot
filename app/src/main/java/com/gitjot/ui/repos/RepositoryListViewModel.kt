package com.gitjot.ui.repos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gitjot.data.local.entity.RepositoryEntity
import com.gitjot.data.repository.RepositoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class RepositoryListViewModel @Inject constructor(
    private val repositoryRepository: RepositoryRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    val repositories: StateFlow<List<RepositoryEntity>> = searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isEmpty()) {
                repositoryRepository.getAllRepositories()
            } else {
                repositoryRepository.searchRepositories(query)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        syncRepositories()
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun syncRepositories() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            repositoryRepository.syncRepositories()
                .onSuccess {
                    _isLoading.value = false
                }
                .onFailure { exception ->
                    _isLoading.value = false
                    _error.value = exception.message ?: "Failed to sync repositories"
                }
        }
    }

    fun toggleFavorite(repoId: Long) {
        viewModelScope.launch {
            repositoryRepository.toggleFavorite(repoId)
        }
    }
}
