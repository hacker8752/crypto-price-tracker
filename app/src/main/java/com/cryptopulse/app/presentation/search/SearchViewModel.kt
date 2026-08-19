package com.cryptopulse.app.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cryptopulse.app.domain.model.Result
import com.cryptopulse.app.domain.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    val recentSearches: StateFlow<List<String>> = searchRepository.getRecentSearches()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var searchJob: Job? = null

    fun onSearchQueryChange(query: String) {
        _searchQuery.update { query }
        if (query.isBlank()) {
            searchJob?.cancel()
            _uiState.update { SearchUiState.Idle }
        } else {
            debounceSearch(query)
        }
    }

    private fun debounceSearch(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update { SearchUiState.Loading }
            delay(500L) // 500ms debounce
            performSearch(query)
        }
    }

    private suspend fun performSearch(query: String) {
        when (val result = searchRepository.searchCoins(query)) {
            is Result.Success -> {
                if (result.data.isEmpty()) {
                    _uiState.update { SearchUiState.Empty }
                } else {
                    _uiState.update { SearchUiState.Success(result.data) }
                }
            }
            is Result.Error -> {
                _uiState.update { SearchUiState.Error(result.error) }
            }
            is Result.Loading -> {}
        }
    }

    fun onSearchSubmitted(query: String) {
        if (query.isNotBlank()) {
            viewModelScope.launch {
                searchRepository.addRecentSearch(query)
            }
        }
    }

    fun onClearRecentSearches() {
        viewModelScope.launch {
            searchRepository.clearRecentSearches()
        }
    }
}
