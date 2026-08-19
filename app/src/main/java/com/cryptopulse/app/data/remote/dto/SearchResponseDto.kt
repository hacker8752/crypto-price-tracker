package com.cryptopulse.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO for CoinGecko /search endpoint response.
 */
@Serializable
data class SearchResponseDto(
    @SerialName("coins") val coins: List<SearchCoinDto>? = null,
)

@Serializable
data class SearchCoinDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String? = null,
    @SerialName("symbol") val symbol: String? = null,
    @SerialName("thumb") val thumb: String? = null,
    @SerialName("large") val large: String? = null,
    @SerialName("market_cap_rank") val marketCapRank: Int? = null,
)
