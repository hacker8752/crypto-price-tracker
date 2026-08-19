package com.cryptopulse.app.presentation.watchlist

import com.cryptopulse.app.domain.model.CryptoAsset
import com.cryptopulse.app.domain.model.NetworkError

sealed interface WatchlistUiState {
    data object Loading : WatchlistUiState
    data class Success(
        val coins: List<CryptoAsset>,
        val isRefreshing: Boolean = false,
    ) : WatchlistUiState
    data object Empty : WatchlistUiState
    data class Error(val error: NetworkError) : WatchlistUiState
}
