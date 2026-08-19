package com.cryptopulse.app.data.repository

import com.cryptopulse.app.data.remote.api.CoinGeckoApi
import com.cryptopulse.app.data.remote.dto.CoinMarketDto
import com.cryptopulse.app.domain.model.NetworkError
import com.cryptopulse.app.domain.model.Result
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class CoinRepositoryImplTest {

    private lateinit var api: CoinGeckoApi
    private lateinit var repository: CoinRepositoryImpl

    @Before
    fun setup() {
        api = mockk()
        repository = CoinRepositoryImpl(api)
    }

    @Test
    fun `getTopCoins returns success when api call is successful`() = runTest {
        // Given
        val mockDto = CoinMarketDto(id = "bitcoin", symbol = "btc")
        coEvery { 
            api.getCoinsMarkets(any(), any(), any(), any(), any(), any()) 
        } returns Response.success(listOf(mockDto))

        // When
        val result = repository.getTopCoins()

        // Then
        assertTrue(result is Result.Success)
        val data = (result as Result.Success).data
        assertEquals(1, data.size)
        assertEquals("bitcoin", data.first().id)
    }

    @Test
    fun `getTopCoins maps HTTP 429 to RateLimited error`() = runTest {
        // Given
        val errorResponseBody = "Rate Limit Exceeded".toResponseBody("text/plain".toMediaTypeOrNull())
        coEvery { 
            api.getCoinsMarkets(any(), any(), any(), any(), any(), any()) 
        } returns Response.error(429, errorResponseBody)

        // When
        val result = repository.getTopCoins()

        // Then
        assertTrue(result is Result.Error)
        val error = (result as Result.Error).error
        assertEquals(NetworkError.RateLimited, error)
    }
}
