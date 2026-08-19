package com.cryptopulse.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO for CoinGecko /search/trending endpoint response.
 */
@Serializable
data class TrendingResponseDto(
    @SerialName("coins") val coins: List<TrendingCoinItemDto>? = null,
)

@Serializable
data class TrendingCoinItemDto(
    @SerialName("item") val item: TrendingCoinDto,
)

@Serializable
data class TrendingCoinDto(
    @SerialName("id") val id: String,
    @SerialName("coin_id") val coinId: Int? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("symbol") val symbol: String? = null,
    @SerialName("thumb") val thumb: String? = null,
    @SerialName("small") val small: String? = null,
    @SerialName("large") val large: String? = null,
    @SerialName("market_cap_rank") val marketCapRank: Int? = null,
    @SerialName("price_btc") val priceBtc: Double? = null,
    @SerialName("data") val data: TrendingCoinDataDto? = null,
)

@Serializable
data class TrendingCoinDataDto(
    @SerialName("price") val price: Double? = null,
    @SerialName("price_change_percentage_24h") val priceChangePercentage24h: Map<String, Double>? = null,
)
