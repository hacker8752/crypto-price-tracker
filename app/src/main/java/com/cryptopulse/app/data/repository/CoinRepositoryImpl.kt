package com.cryptopulse.app.data.repository

import com.cryptopulse.app.data.remote.api.CoinGeckoApi
import com.cryptopulse.app.data.remote.mapper.toDomain
import com.cryptopulse.app.domain.model.CoinDetail
import com.cryptopulse.app.domain.model.CryptoAsset
import com.cryptopulse.app.domain.model.MarketChart
import com.cryptopulse.app.domain.model.NetworkError
import com.cryptopulse.app.domain.model.Result
import com.cryptopulse.app.domain.model.SearchCoin
import com.cryptopulse.app.domain.model.TrendingCoin
import com.cryptopulse.app.domain.repository.CoinRepository
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * CoinGecko-backed implementation of CoinRepository.
 * Handles HTTP status code mapping and exception-to-NetworkError conversion.
 */
@Singleton
class CoinRepositoryImpl @Inject constructor(
    private val api: CoinGeckoApi,
) : CoinRepository {

    override suspend fun getTopCoins(
        currency: String,
        perPage: Int,
        page: Int,
        sparkline: Boolean,
    ): Result<List<CryptoAsset>> = safeApiCall {
        api.getCoinsMarkets(
            vsCurrency = currency,
            perPage = perPage,
            page = page,
            sparkline = sparkline,
            priceChangePercentage = "1h,24h,7d",
        )
    }.map { dtos ->
        dtos.map { it.toDomain(currency) }
    }

    override suspend fun getCoinsByIds(
        ids: List<String>,
        currency: String,
    ): Result<List<CryptoAsset>> {
        if (ids.isEmpty()) return Result.Success(emptyList())
        
        return safeApiCall {
            api.getCoinsMarketsByIds(
                ids = ids.joinToString(","),
                vsCurrency = currency,
            )
        }.map { dtos ->
            dtos.map { it.toDomain(currency) }
        }
    }

    override suspend fun getCoinDetail(
        coinId: String,
        currency: String,
    ): Result<CoinDetail> = safeApiCall {
        api.getCoinDetail(id = coinId)
    }.map { dto ->
        dto.toDomain(currency)
    }

    override suspend fun getMarketChart(
        coinId: String,
        currency: String,
        days: Int,
    ): Result<MarketChart> = safeApiCall {
        api.getMarketChart(
            id = coinId,
            vsCurrency = currency,
            days = days,
        )
    }.map { dto ->
        dto.toDomain()
    }

    override suspend fun searchCoins(query: String): Result<List<SearchCoin>> = safeApiCall {
        api.searchCoins(query = query)
    }.map { dto ->
        dto.coins?.map { it.toDomain() } ?: emptyList()
    }

    override suspend fun getTrendingCoins(): Result<List<TrendingCoin>> = safeApiCall {
        api.getTrendingCoins()
    }.map { dto ->
        dto.coins?.map { it.item.toDomain() } ?: emptyList()
    }

    /**
     * Wraps an API call with standardized error handling.
     * Maps HTTP status codes and exceptions to [NetworkError] variants.
     */
    private suspend fun <T> safeApiCall(
        apiCall: suspend () -> Response<T>
    ): Result<T> {
        return try {
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.Success(body)
                } else {
                    Result.Error(NetworkError.Unknown())
                }
            } else {
                Result.Error(mapHttpError(response.code()))
            }
        } catch (e: UnknownHostException) {
            Result.Error(NetworkError.NoInternet)
        } catch (e: SocketTimeoutException) {
            Result.Error(NetworkError.Timeout)
        } catch (e: IOException) {
            Result.Error(NetworkError.NoInternet)
        } catch (e: Exception) {
            Result.Error(NetworkError.Unknown(e))
        }
    }

    /**
     * Maps HTTP error codes to domain error types.
     */
    private fun mapHttpError(code: Int): NetworkError = when (code) {
        401 -> NetworkError.Unauthorized
        403 -> NetworkError.Unauthorized
        404 -> NetworkError.NotFound
        429 -> NetworkError.RateLimited
        in 400..499 -> NetworkError.ClientError(code)
        in 500..599 -> NetworkError.ServerError(code)
        else -> NetworkError.Unknown()
    }

    /**
     * Extension to transform the data inside a successful Result.
     */
    private inline fun <T, R> Result<T>.map(transform: (T) -> R): Result<R> = when (this) {
        is Result.Success -> Result.Success(transform(data))
        is Result.Error -> this
        is Result.Loading -> this
    }
}
