package com.cryptopulse.app.data.remote.mapper

import com.cryptopulse.app.data.remote.dto.CoinMarketDto
import org.junit.Assert.assertEquals
import org.junit.Test

class DtoMappersTest {

    @Test
    fun `CoinMarketDto toDomain maps correctly with complete data`() {
        // Given
        val dto = CoinMarketDto(
            id = "bitcoin",
            symbol = "btc",
            name = "Bitcoin",
            image = "http://example.com/btc.png",
            currentPrice = 60000.0,
            marketCap = 1000000000L,
            marketCapRank = 1,
            totalVolume = 50000000.0,
            priceChange24h = 1500.0,
            priceChangePercentage24h = 2.5,
            high24h = 61000.0,
            low24h = 58000.0,
            ath = 69000.0,
            athChangePercentage = -13.04,
            athDate = "2021-11-10T14:24:11.849Z",
            circulatingSupply = 19000000.0,
            totalSupply = 21000000.0,
            maxSupply = 21000000.0,
            lastUpdated = "2024-05-20T10:00:00.000Z",
            sparklineIn7d = null
        )

        // When
        val domain = dto.toDomain("usd")

        // Then
        assertEquals("bitcoin", domain.id)
        assertEquals("BTC", domain.symbol) // Should uppercase symbol
        assertEquals("Bitcoin", domain.name)
        assertEquals(60000.0, domain.currentPrice, 0.0)
        assertEquals(2.5, domain.priceChangePercentage24h, 0.0)
    }

    @Test
    fun `CoinMarketDto toDomain provides safe defaults for nulls`() {
        // Given
        val dto = CoinMarketDto(
            id = "unknown_coin",
            symbol = null,
            name = null,
            image = null,
            currentPrice = null,
            marketCap = null,
            marketCapRank = null,
            totalVolume = null,
            priceChange24h = null,
            priceChangePercentage24h = null,
            high24h = null,
            low24h = null,
            ath = null,
            athChangePercentage = null,
            athDate = null,
            circulatingSupply = null,
            totalSupply = null,
            maxSupply = null,
            lastUpdated = null,
            sparklineIn7d = null
        )

        // When
        val domain = dto.toDomain("usd")

        // Then
        assertEquals("unknown_coin", domain.id)
        assertEquals("", domain.symbol)
        assertEquals("", domain.name)
        assertEquals("", domain.imageUrl)
        assertEquals(0.0, domain.currentPrice, 0.0)
        assertEquals(0L, domain.marketCap)
        assertEquals(0.0, domain.priceChangePercentage24h, 0.0)
    }
}
