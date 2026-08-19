package com.cryptopulse.app.presentation.coin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.cryptopulse.app.domain.model.CoinDetail
import com.cryptopulse.app.domain.model.ChartTimeRange
import com.cryptopulse.app.domain.model.MarketChart
import com.cryptopulse.app.domain.model.PricePoint
import com.cryptopulse.app.presentation.components.ErrorStateView
import com.cryptopulse.app.presentation.components.FormatUtils
import com.cryptopulse.app.presentation.components.PriceChangeChip
import com.cryptopulse.app.presentation.components.ShimmerEffect
import com.cryptopulse.app.presentation.theme.CryptoPulseTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoinDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: CoinDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    when (val detail = uiState.detailState) {
                        is DetailState.Success -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = detail.detail.imageUrl,
                                    contentDescription = "${detail.detail.name} logo",
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = detail.detail.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = detail.detail.symbol,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        else -> Text("Coin Details")
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Navigate back")
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::toggleWatchlist) {
                        Icon(
                            imageVector = if (uiState.isInWatchlist) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = if (uiState.isInWatchlist) "Remove from watchlist" else "Add to watchlist",
                            tint = if (uiState.isInWatchlist) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Detail section
            when (val detail = uiState.detailState) {
                is DetailState.Loading -> {
                    DetailLoadingSkeleton()
                }
                is DetailState.Success -> {
                    PriceHeader(detail = detail.detail)
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    // Chart section
                    ChartSection(
                        chartState = uiState.chartState,
                        currency = detail.detail.currency,
                        selectedTimeRange = uiState.selectedTimeRange,
                        onTimeRangeSelected = viewModel::onTimeRangeSelected,
                        onRetry = viewModel::retryChart,
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    StatisticsSection(detail = detail.detail)

                    if (detail.detail.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(24.dp))
                        AboutSection(detail = detail.detail)
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }
                is DetailState.Error -> {
                    ErrorStateView(
                        error = detail.error,
                        onRetry = viewModel::retryDetail,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun PriceHeader(detail: CoinDetail) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = FormatUtils.formatPrice(detail.currentPrice, detail.currency),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PriceChangeChip(
                percentage = detail.priceChangePercentage24h,
                isPositive = detail.priceChangePercentage24h >= 0,
            )
            Text(
                text = FormatUtils.formatPrice(kotlin.math.abs(detail.priceChange24h), detail.currency),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "24h",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ChartSection(
    chartState: ChartState,
    currency: String,
    selectedTimeRange: ChartTimeRange,
    onTimeRangeSelected: (ChartTimeRange) -> Unit,
    onRetry: () -> Unit,
) {
    Column {
        when (chartState) {
            is ChartState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                }
            }
            is ChartState.Success -> {
                if (chartState.chart.prices.isNotEmpty()) {
                    PriceChart(
                        prices = chartState.chart.prices,
                        currency = currency,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
            }
            is ChartState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Chart unavailable",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = onRetry) { Text("Retry") }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        TimeRangeSelector(
            selectedRange = selectedTimeRange,
            onRangeSelected = onTimeRangeSelected,
        )
    }
}

@Composable
private fun StatisticsSection(detail: CoinDetail) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = "Statistics",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                StatRow("Market Cap", FormatUtils.formatMarketCap(detail.marketCap, detail.currency))
                if (detail.marketCapRank != null) {
                    StatRow("Rank", "#${detail.marketCapRank}")
                }
                StatRow("24h Volume", FormatUtils.formatLargeNumber(detail.totalVolume, detail.currency))
                StatRow("24h High", FormatUtils.formatPrice(detail.high24h, detail.currency))
                StatRow("24h Low", FormatUtils.formatPrice(detail.low24h, detail.currency))
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                StatRow("All-Time High", FormatUtils.formatPrice(detail.ath, detail.currency))
                if (detail.athDate != null) {
                    StatRow("ATH Date", detail.athDate.take(10))
                }
                StatRow("ATH Change", FormatUtils.formatPercentage(detail.athChangePercentage))
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                StatRow("Circulating Supply", FormatUtils.formatSupply(detail.circulatingSupply))
                if (detail.totalSupply != null) {
                    StatRow("Total Supply", FormatUtils.formatSupply(detail.totalSupply))
                }
                if (detail.maxSupply != null) {
                    StatRow("Max Supply", FormatUtils.formatSupply(detail.maxSupply))
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun AboutSection(detail: CoinDetail) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = "About ${detail.name}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = detail.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (detail.websiteUrl != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "🌐 ${detail.websiteUrl}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun DetailLoadingSkeleton() {
    Column(modifier = Modifier.padding(16.dp)) {
        ShimmerEffect(modifier = Modifier.width(200.dp).height(36.dp))
        Spacer(modifier = Modifier.height(8.dp))
        ShimmerEffect(modifier = Modifier.width(150.dp).height(24.dp))
        Spacer(modifier = Modifier.height(24.dp))
        ShimmerEffect(modifier = Modifier.fillMaxWidth().height(200.dp))
        Spacer(modifier = Modifier.height(24.dp))
        ShimmerEffect(modifier = Modifier.fillMaxWidth().height(300.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun PriceHeaderPreview() {
    CryptoPulseTheme {
        PriceHeader(
            detail = CoinDetail(
                id = "bitcoin", symbol = "BTC", name = "Bitcoin",
                imageUrl = "", description = "", websiteUrl = "https://bitcoin.org",
                subredditUrl = null, githubUrl = null, twitterHandle = null,
                currentPrice = 67234.0, marketCap = 1_320_000_000_000L,
                marketCapRank = 1, totalVolume = 28_500_000_000.0,
                priceChange24h = 1234.56, priceChangePercentage24h = 2.45,
                high24h = 68000.0, low24h = 65500.0, ath = 73737.0,
                athChangePercentage = -8.82, athDate = "2024-03-14",
                circulatingSupply = 19_600_000.0, totalSupply = 21_000_000.0,
                maxSupply = 21_000_000.0, lastUpdated = null, currency = "usd",
            )
        )
    }
}
