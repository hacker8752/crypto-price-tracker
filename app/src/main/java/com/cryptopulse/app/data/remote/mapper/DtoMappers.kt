package com.cryptopulse.app.data.remote.mapper

import com.cryptopulse.app.data.remote.dto.CoinDetailDto
import com.cryptopulse.app.data.remote.dto.CoinMarketDto
import com.cryptopulse.app.data.remote.dto.MarketChartDto
import com.cryptopulse.app.data.remote.dto.SearchCoinDto
import com.cryptopulse.app.data.remote.dto.TrendingCoinDto
import com.cryptopulse.app.domain.model.CoinDetail
import com.cryptopulse.app.domain.model.CryptoAsset
import com.cryptopulse.app.domain.model.MarketChart
import com.cryptopulse.app.domain.model.PricePoint
import com.cryptopulse.app.domain.model.SearchCoin
import com.cryptopulse.app.domain.model.TrendingCoin

/**
 * Maps CoinGecko API DTOs to domain models.
 * Centralizes all DTO -> domain transformation logic.
 * Provides safe defaults for nullable fields.
 */

fun CoinMarketDto.toDomain(currency: String): CryptoAsset = CryptoAsset(
    id = id,
    symbol = symbol?.uppercase() ?: "",
    name = name ?: "",
    imageUrl = image ?: "",
    currentPrice = currentPrice ?: 0.0,
    marketCap = marketCap ?: 0L,
    marketCapRank = marketCapRank,
    totalVolume = totalVolume ?: 0.0,
    priceChange24h = priceChange24h ?: 0.0,
    priceChangePercentage24h = priceChangePercentage24h ?: 0.0,
    high24h = high24h ?: 0.0,
    low24h = low24h ?: 0.0,
    ath = ath ?: 0.0,
    athChangePercentage = athChangePercentage ?: 0.0,
    athDate = athDate,
    circulatingSupply = circulatingSupply ?: 0.0,
    totalSupply = totalSupply,
    maxSupply = maxSupply,
    currency = currency,
    lastUpdated = lastUpdated,
    sparklineIn7d = sparklineIn7d?.price,
)

fun CoinDetailDto.toDomain(currency: String = "usd"): CoinDetail {
    val md = marketData
    return CoinDetail(
        id = id,
        symbol = symbol?.uppercase() ?: "",
        name = name ?: "",
        imageUrl = image?.large ?: image?.small ?: image?.thumb ?: "",
        description = sanitizeHtml(description?.en ?: ""),
        currency = currency,
        websiteUrl = links?.homepage?.firstOrNull { it.isNotBlank() },
        subredditUrl = links?.subredditUrl?.takeIf { it.isNotBlank() },
        githubUrl = links?.reposUrl?.github?.firstOrNull { it.isNotBlank() },
        twitterHandle = links?.twitterScreenName?.takeIf { it.isNotBlank() },
        currentPrice = md?.currentPrice?.get(currency) ?: 0.0,
        marketCap = md?.marketCap?.get(currency) ?: 0L,
        marketCapRank = marketCapRank,
        totalVolume = md?.totalVolume?.get(currency) ?: 0.0,
        priceChange24h = md?.priceChange24h ?: 0.0,
        priceChangePercentage24h = md?.priceChangePercentage24h ?: 0.0,
        high24h = md?.high24h?.get(currency) ?: 0.0,
        low24h = md?.low24h?.get(currency) ?: 0.0,
        ath = md?.ath?.get(currency) ?: 0.0,
        athChangePercentage = md?.athChangePercentage?.get(currency) ?: 0.0,
        athDate = md?.athDate?.get(currency),
        circulatingSupply = md?.circulatingSupply ?: 0.0,
        totalSupply = md?.totalSupply,
        maxSupply = md?.maxSupply,
        lastUpdated = lastUpdated,
    )
}

fun MarketChartDto.toDomain(): MarketChart {
    val pricePoints = prices?.mapNotNull { pair ->
        if (pair.size >= 2) {
            PricePoint(
                timestamp = pair[0].toLong(),
                price = pair[1]
            )
        } else null
    } ?: emptyList()
    
    return MarketChart(prices = pricePoints)
}

fun SearchCoinDto.toDomain(): SearchCoin = SearchCoin(
    id = id,
    name = name ?: "",
    symbol = symbol?.uppercase() ?: "",
    imageUrl = large ?: thumb,
    marketCapRank = marketCapRank,
)

fun TrendingCoinDto.toDomain(): TrendingCoin = TrendingCoin(
    id = id,
    name = name ?: "",
    symbol = symbol?.uppercase() ?: "",
    imageUrl = large ?: small ?: thumb ?: "",
    marketCapRank = marketCapRank,
    currentPrice = data?.price,
    priceChangePercentage24h = data?.priceChangePercentage24h?.get("usd"),
)

/**
 * Strips HTML tags from CoinGecko descriptions.
 * CoinGecko returns descriptions with HTML formatting.
 */
private fun sanitizeHtml(html: String): String {
    return html
        .replace(Regex("<[^>]*>"), "")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&nbsp;", " ")
        .trim()
}
