package com.cryptopulse.app.presentation.coin

import com.cryptopulse.app.domain.model.ChartTimeRange
import com.cryptopulse.app.domain.model.CoinDetail
import com.cryptopulse.app.domain.model.MarketChart
import com.cryptopulse.app.domain.model.NetworkError

/**
 * UI state for the Coin Detail screen.
 * Detail and chart states are independent so the chart can reload
 * without re-fetching the entire detail.
 */
data class CoinDetailUiState(
    val detailState: DetailState = DetailState.Loading,
    val chartState: ChartState = ChartState.Loading,
    val selectedTimeRange: ChartTimeRange = ChartTimeRange.DAY_7,
    val isInWatchlist: Boolean = false,
)

sealed interface DetailState {
    data object Loading : DetailState
    data class Success(val detail: CoinDetail) : DetailState
    data class Error(val error: NetworkError) : DetailState
}

sealed interface ChartState {
    data object Loading : ChartState
    data class Success(val chart: MarketChart) : ChartState
    data class Error(val error: NetworkError) : ChartState
}
