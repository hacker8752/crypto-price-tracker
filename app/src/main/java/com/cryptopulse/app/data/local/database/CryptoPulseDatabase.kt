package com.cryptopulse.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.cryptopulse.app.data.local.database.dao.RecentSearchDao
import com.cryptopulse.app.data.local.database.dao.WatchlistDao
import com.cryptopulse.app.data.local.database.entities.RecentSearchEntity
import com.cryptopulse.app.data.local.database.entities.WatchlistEntity

@Database(
    entities = [WatchlistEntity::class, RecentSearchEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class CryptoPulseDatabase : RoomDatabase() {
    abstract fun watchlistDao(): WatchlistDao
    abstract fun recentSearchDao(): RecentSearchDao
}
