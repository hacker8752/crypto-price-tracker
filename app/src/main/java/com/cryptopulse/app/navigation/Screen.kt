package com.cryptopulse.app.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation destinations for CryptoPulse.
 * Uses Kotlin Serialization with Navigation Compose 2.8+ for compile-time safe routes.
 */
sealed interface Screen {

    /** Main market dashboard */
    @Serializable
    data object Home : Screen

    /** Coin search with debounced input */
    @Serializable
    data object Search : Screen

    /** User's persistent watchlist */
    @Serializable
    data object Watchlist : Screen

    /** Detailed coin information with charts */
    @Serializable
    data class CoinDetail(val coinId: String) : Screen

    /** App settings — currency, theme, preferences */
    @Serializable
    data object Settings : Screen
}
