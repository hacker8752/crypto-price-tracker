package com.cryptopulse.app.data.remote.api

import com.cryptopulse.app.data.remote.dto.CoinDetailDto
import com.cryptopulse.app.data.remote.dto.CoinMarketDto
import com.cryptopulse.app.data.remote.dto.MarketChartDto
import com.cryptopulse.app.data.remote.dto.SearchResponseDto
import com.cryptopulse.app.data.remote.dto.TrendingResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * CoinGecko API v3 interface.
 *
 * All methods return Response<T> to allow the repository to inspect HTTP status codes
 * and handle errors (especially 429 rate limiting) explicitly.
 */
interface CoinGeckoApi {

    /**
     * Get market data for coins — the primary endpoint for the home screen.
     * Supports ordering, pagination, and optional sparkline data.
     */
    @GET("coins/markets")
    suspend fun getCoinsMarkets(
        @Query("vs_currency") vsCurrency: String = ApiConstants.DEFAULT_CURRENCY,
        @Query("order") order: String = ApiConstants.DEFAULT_ORDER,
        @Query("per_page") perPage: Int = ApiConstants.DEFAULT_PER_PAGE,
        @Query("page") page: Int = ApiConstants.DEFAULT_PAGE,
        @Query("sparkline") sparkline: Boolean = false,
        @Query("price_change_percentage") priceChangePercentage: String? = null,
    ): Response<List<CoinMarketDto>>

    /**
     * Get market data for specific coins by ID — used for watchlist price refresh.
     * More efficient than fetching all markets when we only need a few coins.
     */
    @GET("coins/markets")
    suspend fun getCoinsMarketsByIds(
        @Query("ids") ids: String,
        @Query("vs_currency") vsCurrency: String = ApiConstants.DEFAULT_CURRENCY,
        @Query("order") order: String = ApiConstants.DEFAULT_ORDER,
        @Query("sparkline") sparkline: Boolean = false,
    ): Response<List<CoinMarketDto>>

    /**
     * Get detailed information about a specific coin.
     * Includes description, links, and full market data.
     */
    @GET("coins/{id}")
    suspend fun getCoinDetail(
        @Path("id") id: String,
        @Query("localization") localization: Boolean = false,
        @Query("tickers") tickers: Boolean = false,
        @Query("market_data") marketData: Boolean = true,
        @Query("community_data") communityData: Boolean = false,
        @Query("developer_data") developerData: Boolean = false,
        @Query("sparkline") sparkline: Boolean = false,
    ): Response<CoinDetailDto>

    /**
     * Get historical market chart data for a coin.
     * Used for the price chart on the coin detail screen.
     */
    @GET("coins/{id}/market_chart")
    suspend fun getMarketChart(
        @Path("id") id: String,
        @Query("vs_currency") vsCurrency: String = ApiConstants.DEFAULT_CURRENCY,
        @Query("days") days: Int,
    ): Response<MarketChartDto>

    /**
     * Search for coins by name or symbol.
     * Used by the search screen with debounced input.
     */
    @GET("search")
    suspend fun searchCoins(
        @Query("query") query: String,
    ): Response<SearchResponseDto>

    /**
     * Get trending coins — top searched coins in the last 24 hours.
     * Used on the home screen's trending section.
     */
    @GET("search/trending")
    suspend fun getTrendingCoins(): Response<TrendingResponseDto>
}
