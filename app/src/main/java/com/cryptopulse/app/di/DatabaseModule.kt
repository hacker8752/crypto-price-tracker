package com.cryptopulse.app.di

import android.content.Context
import androidx.room.Room
import com.cryptopulse.app.data.local.database.CryptoPulseDatabase
import com.cryptopulse.app.data.local.database.dao.RecentSearchDao
import com.cryptopulse.app.data.local.database.dao.WatchlistDao
import com.cryptopulse.app.data.repository.WatchlistRepositoryImpl
import com.cryptopulse.app.domain.repository.WatchlistRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): CryptoPulseDatabase {
        return Room.databaseBuilder(
            context,
            CryptoPulseDatabase::class.java,
            "cryptopulse_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideWatchlistDao(database: CryptoPulseDatabase): WatchlistDao {
        return database.watchlistDao()
    }

    @Provides
    @Singleton
    fun provideRecentSearchDao(database: CryptoPulseDatabase): RecentSearchDao {
        return database.recentSearchDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class WatchlistModule {
    @Binds
    @Singleton
    abstract fun bindWatchlistRepository(
        impl: WatchlistRepositoryImpl
    ): WatchlistRepository
}
