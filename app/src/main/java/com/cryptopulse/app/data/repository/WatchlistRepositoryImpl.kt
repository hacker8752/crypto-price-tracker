package com.cryptopulse.app.data.repository

import com.cryptopulse.app.data.local.database.dao.WatchlistDao
import com.cryptopulse.app.data.local.database.entities.WatchlistEntity
import com.cryptopulse.app.domain.model.CryptoAsset
import com.cryptopulse.app.domain.model.Result
import com.cryptopulse.app.domain.repository.CoinRepository
import com.cryptopulse.app.domain.repository.WatchlistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WatchlistRepositoryImpl @Inject constructor(
    private val watchlistDao: WatchlistDao,
    private val coinRepository: CoinRepository,
) : WatchlistRepository {

    override fun getWatchlistCoinIds(): Flow<List<String>> =
        watchlistDao.getAllWatchlistItems().map { entities ->
            entities.map { it.coinId }
        }

    override fun isInWatchlist(coinId: String): Flow<Boolean> =
        watchlistDao.isInWatchlist(coinId)

    override suspend fun addToWatchlist(coinId: String) {
        watchlistDao.addToWatchlist(WatchlistEntity(coinId = coinId))
    }

    override suspend fun removeFromWatchlist(coinId: String) {
        watchlistDao.removeFromWatchlist(coinId)
    }

    override suspend fun toggleWatchlist(coinId: String) {
        val ids = watchlistDao.getAllCoinIds()
        if (coinId in ids) {
            removeFromWatchlist(coinId)
        } else {
            addToWatchlist(coinId)
        }
    }

    /**
     * Fetches market data for watchlisted coins using the efficient
     * /coins/markets?ids=... endpoint (single API call for all coins).
     */
    override suspend fun getWatchlistWithMarketData(
        currency: String,
    ): Result<List<CryptoAsset>> {
        val ids = watchlistDao.getAllCoinIds()
        if (ids.isEmpty()) return Result.Success(emptyList())
        return coinRepository.getCoinsByIds(ids, currency)
    }
}
