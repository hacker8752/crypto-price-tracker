package com.cryptopulse.app.domain.repository

import com.cryptopulse.app.domain.model.CryptoAsset
import com.cryptopulse.app.domain.model.Result
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for watchlist operations.
 */
interface WatchlistRepository {
    fun getWatchlistCoinIds(): Flow<List<String>>
    fun isInWatchlist(coinId: String): Flow<Boolean>
    suspend fun addToWatchlist(coinId: String)
    suspend fun removeFromWatchlist(coinId: String)
    suspend fun toggleWatchlist(coinId: String)
    suspend fun getWatchlistWithMarketData(currency: String = "usd"): Result<List<CryptoAsset>>
}
