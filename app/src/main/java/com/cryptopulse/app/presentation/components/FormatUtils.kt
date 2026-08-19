package com.cryptopulse.app.presentation.components

import java.text.NumberFormat
import java.util.Locale

/**
 * Centralized formatting utilities for prices, market caps, and percentages.
 * Avoids duplicating format logic across composables.
 */
object FormatUtils {

    /**
     * Resolves the appropriate currency symbol for a given currency code.
     */
    fun getCurrencySymbol(currencyCode: String): String {
        return when (currencyCode.lowercase(Locale.US)) {
            "usd", "cad", "aud" -> "$"
            "eur" -> "€"
            "gbp" -> "£"
            "jpy" -> "¥"
            "chf" -> "CHF "
            "inr" -> "₹"
            else -> "$"
        }
    }

    /**
     * Formats a price value with appropriate decimal places.
     * Small prices (< $1) show more decimals for meaningful precision.
     */
    fun formatPrice(price: Double, currency: String = "usd"): String {
        val currencySymbol = getCurrencySymbol(currency)
        return when {
            price >= 1_000 -> "$currencySymbol${formatWithCommas(price, 2)}"
            price >= 1 -> "$currencySymbol${String.format(Locale.US, "%.2f", price)}"
            price >= 0.01 -> "$currencySymbol${String.format(Locale.US, "%.4f", price)}"
            price > 0 -> "$currencySymbol${String.format(Locale.US, "%.6f", price)}"
            else -> "${currencySymbol}0.00"
        }
    }

    /**
     * Formats a percentage with sign indicator.
     */
    fun formatPercentage(percentage: Double): String {
        val sign = if (percentage >= 0) "+" else ""
        return "$sign${String.format(Locale.US, "%.2f", percentage)}%"
    }

    /**
     * Formats large numbers with abbreviations (B, M, K).
     */
    fun formatLargeNumber(value: Double, currency: String = "usd"): String {
        val currencySymbol = getCurrencySymbol(currency)
        return when {
            value >= 1_000_000_000_000 -> "$currencySymbol${String.format(Locale.US, "%.2f", value / 1_000_000_000_000)}T"
            value >= 1_000_000_000 -> "$currencySymbol${String.format(Locale.US, "%.2f", value / 1_000_000_000)}B"
            value >= 1_000_000 -> "$currencySymbol${String.format(Locale.US, "%.2f", value / 1_000_000)}M"
            value >= 1_000 -> "$currencySymbol${String.format(Locale.US, "%.2f", value / 1_000)}K"
            else -> "$currencySymbol${String.format(Locale.US, "%.2f", value)}"
        }
    }

    /**
     * Formats market cap (which is a Long).
     */
    fun formatMarketCap(value: Long, currency: String = "usd"): String {
        return formatLargeNumber(value.toDouble(), currency)
    }

    /**
     * Formats supply numbers without currency symbol.
     */
    fun formatSupply(value: Double): String {
        return when {
            value >= 1_000_000_000 -> "${String.format(Locale.US, "%.2f", value / 1_000_000_000)}B"
            value >= 1_000_000 -> "${String.format(Locale.US, "%.2f", value / 1_000_000)}M"
            value >= 1_000 -> "${String.format(Locale.US, "%.2f", value / 1_000)}K"
            else -> String.format(Locale.US, "%.2f", value)
        }
    }

    private fun formatWithCommas(value: Double, decimals: Int): String {
        val format = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = decimals
            maximumFractionDigits = decimals
        }
        return format.format(value)
    }
}
