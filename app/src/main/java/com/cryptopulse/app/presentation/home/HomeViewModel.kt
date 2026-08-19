package com.cryptopulse.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cryptopulse.app.domain.model.Result
import com.cryptopulse.app.domain.usecase.GetGainersUseCase
import com.cryptopulse.app.domain.usecase.GetLosersUseCase
import com.cryptopulse.app.domain.usecase.GetTopCoinsUseCase
import com.cryptopulse.app.domain.usecase.GetTrendingCoinsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.cryptopulse.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.collectLatest

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTopCoins: GetTopCoinsUseCase,
    private val getTrendingCoins: GetTrendingCoinsUseCase,
    private val getGainers: GetGainersUseCase,
    private val getLosers: GetLosersUseCase,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Track last successful state for offline-friendly error handling
    private var lastSuccessState: HomeUiState.Success? = null
    private var currentCurrency: String = "usd"

    init {
        viewModelScope.launch {
            preferencesRepository.currency.collectLatest { currency ->
                currentCurrency = currency
                loadData(currency)
            }
        }
    }

    fun refresh() {
        // Show refreshing indicator on existing data
        val currentState = _uiState.value
        if (currentState is HomeUiState.Success) {
            _uiState.value = currentState.copy(isRefreshing = true)
        }
        loadData(currentCurrency)
    }

    private fun loadData(currency: String) {
        viewModelScope.launch {
            // Only show Loading state if we have no cached data
            if (lastSuccessState == null) {
                _uiState.value = HomeUiState.Loading
            }

            // Fetch top coins and trending in parallel
            val topCoinsDeferred = async { getTopCoins(currency) }
            val trendingDeferred = async { getTrendingCoins() }

            val topCoinsResult = topCoinsDeferred.await()
            val trendingResult = trendingDeferred.await()

            when (topCoinsResult) {
                is Result.Success -> {
                    val topCoins = topCoinsResult.data
                    val trending = when (trendingResult) {
                        is Result.Success -> trendingResult.data
                        else -> emptyList() // Trending is non-critical
                    }

                    val successState = HomeUiState.Success(
                        topCoins = topCoins.take(20),
                        trendingCoins = trending,
                        gainers = getGainers(topCoins),
                        losers = getLosers(topCoins),
                        isRefreshing = false,
                    )
                    lastSuccessState = successState
                    _uiState.value = successState
                }

                is Result.Error -> {
                    _uiState.value = HomeUiState.Error(
                        error = topCoinsResult.error,
                        cachedData = lastSuccessState,
                    )
                }

                is Result.Loading -> {
                    // Should not happen with suspend functions
                }
            }
        }
    }
}
