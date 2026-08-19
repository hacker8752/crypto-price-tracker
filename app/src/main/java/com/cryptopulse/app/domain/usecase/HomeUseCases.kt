package com.cryptopulse.app.domain.usecase

import com.cryptopulse.app.domain.model.CryptoAsset
import com.cryptopulse.app.domain.model.Result
import com.cryptopulse.app.domain.model.TrendingCoin
import com.cryptopulse.app.domain.repository.CoinRepository
import javax.inject.Inject

class GetTopCoinsUseCase @Inject constructor(
    private val repository: CoinRepository,
) {
    suspend operator fun invoke(
        currency: String = "usd",
        perPage: Int = 100,
    ): Result<List<CryptoAsset>> = repository.getTopCoins(
        currency = currency,
        perPage = perPage,
        sparkline = true,
    )
}

class GetTrendingCoinsUseCase @Inject constructor(
    private val repository: CoinRepository,
) {
    suspend operator fun invoke(): Result<List<TrendingCoin>> =
        repository.getTrendingCoins()
}

/**
 * Extracts the top gainers from a list of coins.
 * Filters by positive 24h change and sorts descending.
 */
class GetGainersUseCase @Inject constructor() {
    operator fun invoke(
        coins: List<CryptoAsset>,
        limit: Int = 10,
    ): List<CryptoAsset> = coins
        .filter { it.priceChangePercentage24h > 0 }
        .sortedByDescending { it.priceChangePercentage24h }
        .take(limit)
}

/**
 * Extracts the top losers from a list of coins.
 * Filters by negative 24h change and sorts ascending.
 */
class GetLosersUseCase @Inject constructor() {
    operator fun invoke(
        coins: List<CryptoAsset>,
        limit: Int = 10,
    ): List<CryptoAsset> = coins
        .filter { it.priceChangePercentage24h < 0 }
        .sortedBy { it.priceChangePercentage24h }
        .take(limit)
}
