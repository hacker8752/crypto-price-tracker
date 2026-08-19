package com.cryptopulse.app.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persists recent search queries for quick access.
 */
@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey
    val query: String,
    val searchedAt: Long = System.currentTimeMillis(),
)
