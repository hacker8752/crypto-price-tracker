package com.cryptopulse.app.domain.model

/**
 * Extended coin detail model for the Coin Details screen.
 * Includes description, website/social links, and full market data.
 */
data class CoinDetail(
    val id: String,
    val symbol: String,
    val name: String,
    val imageUrl: String,
    val description: String,
    val currency: String,
    val websiteUrl: String?,
    val subredditUrl: String?,
    val githubUrl: String?,
    val twitterHandle: String?,
    val currentPrice: Double,
    val marketCap: Long,
    val marketCapRank: Int?,
    val totalVolume: Double,
    val priceChange24h: Double,
    val priceChangePercentage24h: Double,
    val high24h: Double,
    val low24h: Double,
    val ath: Double,
    val athChangePercentage: Double,
    val athDate: String?,
    val circulatingSupply: Double,
    val totalSupply: Double?,
    val maxSupply: Double?,
    val lastUpdated: String?,
)
