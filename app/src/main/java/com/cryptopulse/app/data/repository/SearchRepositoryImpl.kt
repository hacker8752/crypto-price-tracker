package com.cryptopulse.app.data.repository

import com.cryptopulse.app.data.local.database.dao.RecentSearchDao
import com.cryptopulse.app.data.local.database.entities.RecentSearchEntity
import com.cryptopulse.app.domain.model.Result
import com.cryptopulse.app.domain.model.SearchCoin
import com.cryptopulse.app.domain.repository.CoinRepository
import com.cryptopulse.app.domain.repository.SearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchRepositoryImpl @Inject constructor(
    private val coinRepository: CoinRepository,
    private val recentSearchDao: RecentSearchDao,
) : SearchRepository {

    override suspend fun searchCoins(query: String): Result<List<SearchCoin>> {
        return coinRepository.searchCoins(query)
    }

    override fun getRecentSearches(): Flow<List<String>> {
        return recentSearchDao.getRecentSearches().map { entities ->
            entities.map { it.query }
        }
    }

    override suspend fun addRecentSearch(query: String) {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isNotEmpty()) {
            recentSearchDao.insertSearch(RecentSearchEntity(query = trimmedQuery))
        }
    }

    override suspend fun clearRecentSearches() {
        recentSearchDao.clearAll()
    }
}
