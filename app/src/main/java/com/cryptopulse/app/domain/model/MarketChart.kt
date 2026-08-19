package com.cryptopulse.app.domain.model

/**
 * A single point on a price chart.
 */
data class PricePoint(
    val timestamp: Long,
    val price: Double,
)

/**
 * Historical market chart data for a specific coin.
 */
data class MarketChart(
    val prices: List<PricePoint>,
)

/**
 * Time range for chart data requests.
 */
enum class ChartTimeRange(val days: Int, val label: String) {
    DAY_1(1, "1D"),
    DAY_7(7, "7D"),
    DAY_30(30, "30D"),
    YEAR_1(365, "1Y"),
}
