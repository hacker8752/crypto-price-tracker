package com.cryptopulse.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO for CoinGecko /coins/{id} endpoint response.
 * The response is deeply nested — we extract only the fields we need.
 */
@Serializable
data class CoinDetailDto(
    @SerialName("id") val id: String,
    @SerialName("symbol") val symbol: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("image") val image: CoinImageDto? = null,
    @SerialName("description") val description: CoinLocaleDto? = null,
    @SerialName("links") val links: CoinLinksDto? = null,
    @SerialName("market_cap_rank") val marketCapRank: Int? = null,
    @SerialName("market_data") val marketData: MarketDataDto? = null,
    @SerialName("last_updated") val lastUpdated: String? = null,
)

@Serializable
data class CoinImageDto(
    @SerialName("large") val large: String? = null,
    @SerialName("small") val small: String? = null,
    @SerialName("thumb") val thumb: String? = null,
)

@Serializable
data class CoinLocaleDto(
    @SerialName("en") val en: String? = null,
)

@Serializable
data class CoinLinksDto(
    @SerialName("homepage") val homepage: List<String>? = null,
    @SerialName("subreddit_url") val subredditUrl: String? = null,
    @SerialName("repos_url") val reposUrl: ReposUrlDto? = null,
    @SerialName("twitter_screen_name") val twitterScreenName: String? = null,
)

@Serializable
data class ReposUrlDto(
    @SerialName("github") val github: List<String>? = null,
)

@Serializable
data class MarketDataDto(
    @SerialName("current_price") val currentPrice: Map<String, Double>? = null,
    @SerialName("market_cap") val marketCap: Map<String, Long>? = null,
    @SerialName("total_volume") val totalVolume: Map<String, Double>? = null,
    @SerialName("high_24h") val high24h: Map<String, Double>? = null,
    @SerialName("low_24h") val low24h: Map<String, Double>? = null,
    @SerialName("price_change_24h") val priceChange24h: Double? = null,
    @SerialName("price_change_percentage_24h") val priceChangePercentage24h: Double? = null,
    @SerialName("ath") val ath: Map<String, Double>? = null,
    @SerialName("ath_change_percentage") val athChangePercentage: Map<String, Double>? = null,
    @SerialName("ath_date") val athDate: Map<String, String>? = null,
    @SerialName("circulating_supply") val circulatingSupply: Double? = null,
    @SerialName("total_supply") val totalSupply: Double? = null,
    @SerialName("max_supply") val maxSupply: Double? = null,
)
