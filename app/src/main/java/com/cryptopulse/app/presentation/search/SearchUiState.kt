package com.cryptopulse.app.presentation.search

import com.cryptopulse.app.domain.model.NetworkError
import com.cryptopulse.app.domain.model.SearchCoin

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Success(val results: List<SearchCoin>) : SearchUiState
    data object Empty : SearchUiState
    data class Error(val error: NetworkError) : SearchUiState
}
