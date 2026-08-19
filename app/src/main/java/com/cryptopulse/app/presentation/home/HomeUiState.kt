package com.cryptopulse.app.presentation.home

import com.cryptopulse.app.domain.model.CryptoAsset
import com.cryptopulse.app.domain.model.NetworkError
import com.cryptopulse.app.domain.model.TrendingCoin

/**
 * Immutable UI state for the Home screen.
 * Uses sealed interface for clean when-expressions in the Composable.
 */
sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Success(
        val topCoins: List<CryptoAsset>,
        val trendingCoins: List<TrendingCoin>,
        val gainers: List<CryptoAsset>,
        val losers: List<CryptoAsset>,
        val isRefreshing: Boolean = false,
        val lastUpdated: Long = System.currentTimeMillis(),
    ) : HomeUiState

    data class Error(
        val error: NetworkError,
        val cachedData: Success? = null,
    ) : HomeUiState
}
