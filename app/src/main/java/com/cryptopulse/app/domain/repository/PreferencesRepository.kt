package com.cryptopulse.app.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Manages user preferences.
 */
interface PreferencesRepository {
    val currency: Flow<String>
    val themeMode: Flow<ThemeMode>

    suspend fun setCurrency(currency: String)
    suspend fun setThemeMode(mode: ThemeMode)
}

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}
