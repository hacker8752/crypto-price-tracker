package com.cryptopulse.app.domain.model

/**
 * Core cryptocurrency asset model used throughout the app.
 * This is the domain model — completely independent of CoinGecko DTOs.
 */
data class CryptoAsset(
    val id: String,
    val symbol: String,
    val name: String,
    val imageUrl: String,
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
    val currency: String,
    val lastUpdated: String?,
    val sparklineIn7d: List<Double>? = null,
)
