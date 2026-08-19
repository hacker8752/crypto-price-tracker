package com.cryptopulse.app.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cryptopulse.app.data.local.database.entities.WatchlistEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for watchlist operations.
 * Uses Flow for reactive UI updates when watchlist changes.
 */
@Dao
interface WatchlistDao {

    @Query("SELECT * FROM watchlist ORDER BY addedAt DESC")
    fun getAllWatchlistItems(): Flow<List<WatchlistEntity>>

    @Query("SELECT coinId FROM watchlist")
    suspend fun getAllCoinIds(): List<String>

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE coinId = :coinId)")
    fun isInWatchlist(coinId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addToWatchlist(entity: WatchlistEntity)

    @Query("DELETE FROM watchlist WHERE coinId = :coinId")
    suspend fun removeFromWatchlist(coinId: String)

    @Query("SELECT COUNT(*) FROM watchlist")
    suspend fun getWatchlistCount(): Int
}
