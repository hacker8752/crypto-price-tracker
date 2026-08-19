package com.cryptopulse.app.domain.usecase

import com.cryptopulse.app.domain.model.CoinDetail
import com.cryptopulse.app.domain.model.MarketChart
import com.cryptopulse.app.domain.model.Result
import com.cryptopulse.app.domain.repository.CoinRepository
import javax.inject.Inject

class GetCoinDetailUseCase @Inject constructor(
    private val repository: CoinRepository,
) {
    suspend operator fun invoke(
        coinId: String,
        currency: String = "usd",
    ): Result<CoinDetail> = repository.getCoinDetail(coinId, currency)
}

class GetMarketChartUseCase @Inject constructor(
    private val repository: CoinRepository,
) {
    suspend operator fun invoke(
        coinId: String,
        currency: String = "usd",
        days: Int = 1,
    ): Result<MarketChart> = repository.getMarketChart(coinId, currency, days)
}
