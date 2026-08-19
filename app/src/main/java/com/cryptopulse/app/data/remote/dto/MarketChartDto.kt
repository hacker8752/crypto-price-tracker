package com.cryptopulse.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO for CoinGecko /coins/{id}/market_chart endpoint response.
 * Prices are returned as [[timestamp, price], ...] arrays.
 */
@Serializable
data class MarketChartDto(
    @SerialName("prices") val prices: List<List<Double>>? = null,
    @SerialName("market_caps") val marketCaps: List<List<Double>>? = null,
    @SerialName("total_volumes") val totalVolumes: List<List<Double>>? = null,
)
