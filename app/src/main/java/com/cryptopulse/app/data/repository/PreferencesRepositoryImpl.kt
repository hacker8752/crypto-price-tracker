package com.cryptopulse.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.cryptopulse.app.domain.repository.PreferencesRepository
import com.cryptopulse.app.domain.repository.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : PreferencesRepository {

    private object Keys {
        val CURRENCY = stringPreferencesKey("currency")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    override val currency: Flow<String> = dataStore.data.map { preferences ->
        preferences[Keys.CURRENCY] ?: "usd"
    }

    override val themeMode: Flow<ThemeMode> = dataStore.data.map { preferences ->
        val modeString = preferences[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        try {
            ThemeMode.valueOf(modeString)
        } catch (e: IllegalArgumentException) {
            ThemeMode.SYSTEM
        }
    }

    override suspend fun setCurrency(currency: String) {
        dataStore.edit { preferences ->
            preferences[Keys.CURRENCY] = currency.lowercase()
        }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[Keys.THEME_MODE] = mode.name
        }
    }
}
