package com.cryptopulse.app.domain.repository

import com.cryptopulse.app.domain.model.Result
import com.cryptopulse.app.domain.model.SearchCoin
import kotlinx.coroutines.flow.Flow

interface SearchRepository {
    suspend fun searchCoins(query: String): Result<List<SearchCoin>>
    fun getRecentSearches(): Flow<List<String>>
    suspend fun addRecentSearch(query: String)
    suspend fun clearRecentSearches()
}
