package com.cryptopulse.app.domain.model

/**
 * Search result — lightweight representation of a coin from the search API.
 */
data class SearchCoin(
    val id: String,
    val name: String,
    val symbol: String,
    val imageUrl: String?,
    val marketCapRank: Int?,
)

/**
 * Trending coin from the CoinGecko trending endpoint.
 */
data class TrendingCoin(
    val id: String,
    val name: String,
    val symbol: String,
    val imageUrl: String,
    val marketCapRank: Int?,
    val currentPrice: Double?,
    val priceChangePercentage24h: Double?,
)
