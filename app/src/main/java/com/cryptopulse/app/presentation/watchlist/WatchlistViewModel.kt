package com.cryptopulse.app.presentation.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cryptopulse.app.domain.model.Result
import com.cryptopulse.app.domain.repository.WatchlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.cryptopulse.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest

@HiltViewModel
class WatchlistViewModel @Inject constructor(
    private val watchlistRepository: WatchlistRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<WatchlistUiState>(WatchlistUiState.Loading)
    val uiState: StateFlow<WatchlistUiState> = _uiState.asStateFlow()

    private var currentCurrency: String = "usd"

    init {
        // Observe watchlist and currency changes reactively
        viewModelScope.launch {
            combine(
                watchlistRepository.getWatchlistCoinIds(),
                preferencesRepository.currency
            ) { ids, currency ->
                Pair(ids, currency)
            }.collectLatest { (ids, currency) ->
                currentCurrency = currency
                if (ids.isEmpty()) {
                    _uiState.value = WatchlistUiState.Empty
                } else {
                    loadMarketData(currency)
                }
            }
        }
    }

    fun refresh() {
        val currentState = _uiState.value
        if (currentState is WatchlistUiState.Success) {
            _uiState.value = currentState.copy(isRefreshing = true)
        }
        loadMarketData(currentCurrency)
    }

    fun removeFromWatchlist(coinId: String) {
        viewModelScope.launch {
            watchlistRepository.removeFromWatchlist(coinId)
            // The Flow collector above will automatically trigger a reload
        }
    }

    private fun loadMarketData(currency: String) {
        viewModelScope.launch {
            when (val result = watchlistRepository.getWatchlistWithMarketData(currency)) {
                is Result.Success -> {
                    if (result.data.isEmpty()) {
                        _uiState.value = WatchlistUiState.Empty
                    } else {
                        _uiState.value = WatchlistUiState.Success(
                            coins = result.data,
                            isRefreshing = false,
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.value = WatchlistUiState.Error(result.error)
                }
                is Result.Loading -> {}
            }
        }
    }
}
