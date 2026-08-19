package com.cryptopulse.app.presentation.coin

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.cryptopulse.app.domain.model.ChartTimeRange
import com.cryptopulse.app.domain.model.Result
import com.cryptopulse.app.domain.repository.WatchlistRepository
import com.cryptopulse.app.domain.usecase.GetCoinDetailUseCase
import com.cryptopulse.app.domain.usecase.GetMarketChartUseCase
import com.cryptopulse.app.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.cryptopulse.app.domain.repository.PreferencesRepository

@HiltViewModel
class CoinDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCoinDetail: GetCoinDetailUseCase,
    private val getMarketChart: GetMarketChartUseCase,
    private val watchlistRepository: WatchlistRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val coinId: String = savedStateHandle.toRoute<Screen.CoinDetail>().coinId

    private val _uiState = MutableStateFlow(CoinDetailUiState())
    val uiState: StateFlow<CoinDetailUiState> = _uiState.asStateFlow()

    private var currentCurrency: String = "usd"

    init {
        viewModelScope.launch {
            preferencesRepository.currency.collectLatest { currency ->
                currentCurrency = currency
                loadDetail(currency)
                loadChart(_uiState.value.selectedTimeRange, currency)
            }
        }
        observeWatchlist()
    }

    fun onTimeRangeSelected(timeRange: ChartTimeRange) {
        if (timeRange == _uiState.value.selectedTimeRange) return
        _uiState.update { it.copy(selectedTimeRange = timeRange) }
        loadChart(timeRange, currentCurrency)
    }

    fun toggleWatchlist() {
        viewModelScope.launch {
            watchlistRepository.toggleWatchlist(coinId)
        }
    }

    fun retryDetail() = loadDetail(currentCurrency)
    fun retryChart() = loadChart(_uiState.value.selectedTimeRange, currentCurrency)

    private fun observeWatchlist() {
        viewModelScope.launch {
            watchlistRepository.isInWatchlist(coinId).collectLatest { isIn ->
                _uiState.update { it.copy(isInWatchlist = isIn) }
            }
        }
    }

    private fun loadDetail(currency: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(detailState = DetailState.Loading) }
            val result = getCoinDetail(coinId, currency)
            _uiState.update {
                when (result) {
                    is Result.Success -> it.copy(detailState = DetailState.Success(result.data))
                    is Result.Error -> it.copy(detailState = DetailState.Error(result.error))
                    is Result.Loading -> it
                }
            }
        }
    }

    private fun loadChart(timeRange: ChartTimeRange, currency: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(chartState = ChartState.Loading) }
            val result = getMarketChart(coinId, currency, timeRange.days)
            _uiState.update {
                when (result) {
                    is Result.Success -> it.copy(chartState = ChartState.Success(result.data))
                    is Result.Error -> it.copy(chartState = ChartState.Error(result.error))
                    is Result.Loading -> it
                }
            }
        }
    }
}
