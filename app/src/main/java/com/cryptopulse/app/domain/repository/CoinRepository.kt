package com.cryptopulse.app.domain.repository

import com.cryptopulse.app.domain.model.CoinDetail
import com.cryptopulse.app.domain.model.CryptoAsset
import com.cryptopulse.app.domain.model.MarketChart
import com.cryptopulse.app.domain.model.Result
import com.cryptopulse.app.domain.model.SearchCoin
import com.cryptopulse.app.domain.model.TrendingCoin

/**
 * Repository interface for cryptocurrency data.
 * The domain layer depends on this abstraction — it knows nothing about
 * Retrofit, Room, or CoinGecko specifics.
 */
interface CoinRepository {

    /**
     * Get market data for top coins, ordered by market cap.
     */
    suspend fun getTopCoins(
        currency: String = "usd",
        perPage: Int = 100,
        page: Int = 1,
        sparkline: Boolean = false,
    ): Result<List<CryptoAsset>>

    /**
     * Get market data for specific coin IDs — efficient for watchlist refresh.
     */
    suspend fun getCoinsByIds(
        ids: List<String>,
        currency: String = "usd",
    ): Result<List<CryptoAsset>>

    /**
     * Get detailed information about a specific coin.
     */
    suspend fun getCoinDetail(
        coinId: String,
        currency: String = "usd",
    ): Result<CoinDetail>

    /**
     * Get historical price chart data.
     */
    suspend fun getMarketChart(
        coinId: String,
        currency: String = "usd",
        days: Int = 1,
    ): Result<MarketChart>

    /**
     * Search coins by name or symbol.
     */
    suspend fun searchCoins(query: String): Result<List<SearchCoin>>

    /**
     * Get trending coins (top searched in last 24h).
     */
    suspend fun getTrendingCoins(): Result<List<TrendingCoin>>
}
