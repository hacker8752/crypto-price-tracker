package com.cryptopulse.app.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for the user's watchlist.
 * Stores only the coin ID and timestamp — market data is fetched fresh from the API.
 * This separation prevents stale price data from persisting locally.
 */
@Entity(tableName = "watchlist")
data class WatchlistEntity(
    @PrimaryKey
    val coinId: String,
    val addedAt: Long = System.currentTimeMillis(),
)
