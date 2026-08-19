package com.cryptopulse.app.data.remote.api

/**
 * Centralized API configuration.
 * The base URL is read from BuildConfig so it can differ between debug/release.
 */
object ApiConstants {
    const val BASE_URL = "https://api.coingecko.com/api/v3/"
    
    const val CONNECT_TIMEOUT_SECONDS = 15L
    const val READ_TIMEOUT_SECONDS = 30L
    const val WRITE_TIMEOUT_SECONDS = 15L
    
    const val DEFAULT_CURRENCY = "usd"
    const val DEFAULT_ORDER = "market_cap_desc"
    const val DEFAULT_PER_PAGE = 100
    const val DEFAULT_PAGE = 1
    
    // Rate limiting
    const val MAX_RETRIES = 3
    const val INITIAL_BACKOFF_MS = 1000L
    const val MAX_BACKOFF_MS = 16000L
    
    // Cache freshness
    const val CACHE_FRESHNESS_MS = 60_000L // 1 minute
    const val STALE_DATA_THRESHOLD_MS = 300_000L // 5 minutes
}
