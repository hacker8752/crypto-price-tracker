package com.cryptopulse.app.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.cryptopulse.app.domain.model.CryptoAsset
import com.cryptopulse.app.domain.model.TrendingCoin
import com.cryptopulse.app.presentation.components.CoinCard
import com.cryptopulse.app.presentation.components.CoinListItem
import com.cryptopulse.app.presentation.components.ErrorStateView
import com.cryptopulse.app.presentation.components.FormatUtils
import com.cryptopulse.app.presentation.components.HomeLoadingSkeleton
import com.cryptopulse.app.presentation.components.PriceChangeChip
import com.cryptopulse.app.presentation.components.previewBitcoin
import com.cryptopulse.app.presentation.components.previewEthereum
import com.cryptopulse.app.presentation.theme.CryptoPulseTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToCoin: (String) -> Unit = {},
    onNavigateToSearch: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Coinpeek",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToSearch) {
                        Icon(Icons.Outlined.Search, contentDescription = "Search coins")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Open settings")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (val state = uiState) {
                is HomeUiState.Loading -> {
                    HomeLoadingSkeleton()
                }

                is HomeUiState.Success -> {
                    HomeContent(
                        state = state,
                        onRefresh = viewModel::refresh,
                        onCoinClick = onNavigateToCoin,
                    )
                }

                is HomeUiState.Error -> {
                    if (state.cachedData != null) {
                        // Show cached data with a stale indicator
                        HomeContent(
                            state = state.cachedData,
                            onRefresh = viewModel::refresh,
                            onCoinClick = onNavigateToCoin,
                            isStale = true,
                        )
                    } else {
                        ErrorStateView(
                            error = state.error,
                            onRetry = viewModel::refresh,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeContent(
    state: HomeUiState.Success,
    onRefresh: () -> Unit,
    onCoinClick: (String) -> Unit,
    isStale: Boolean = false,
) {
    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Stale data indicator
            if (isStale) {
                item(key = "stale_banner") {
                    Text(
                        text = "⏱ Showing cached data — pull to refresh",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }

            // Trending section
            if (state.trendingCoins.isNotEmpty()) {
                item(key = "trending_header") {
                    SectionHeader(title = "Trending", icon = Icons.Filled.Whatshot)
                }
                item(key = "trending_row") {
                    TrendingRow(
                        coins = state.trendingCoins,
                        onCoinClick = onCoinClick,
                    )
                }
            }

            // Gainers section
            if (state.gainers.isNotEmpty()) {
                item(key = "gainers_header") {
                    SectionHeader(title = "Biggest Gainers", icon = Icons.Filled.TrendingUp)
                }
                item(key = "gainers_row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = state.gainers,
                            key = { "gainer_${it.id}" },
                        ) { coin ->
                            CoinCard(
                                asset = coin,
                                onClick = { onCoinClick(coin.id) },
                            )
                        }
                    }
                }
            }

            // Losers section
            if (state.losers.isNotEmpty()) {
                item(key = "losers_header") {
                    SectionHeader(title = "Biggest Losers", icon = Icons.Filled.TrendingDown)
                }
                item(key = "losers_row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = state.losers,
                            key = { "loser_${it.id}" },
                        ) { coin ->
                            CoinCard(
                                asset = coin,
                                onClick = { onCoinClick(coin.id) },
                            )
                        }
                    }
                }
            }

            // Top Coins section
            item(key = "top_coins_header") {
                SectionHeader(title = "Top Coins", icon = Icons.Filled.MonetizationOn)
            }

            itemsIndexed(
                items = state.topCoins,
                key = { _, coin -> "top_${coin.id}" },
            ) { index, coin ->
                CoinListItem(
                    asset = coin,
                    onClick = { onCoinClick(coin.id) },
                )
                if (index < state.topCoins.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            }

            // Bottom spacing
            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun TrendingRow(
    coins: List<TrendingCoin>,
    onCoinClick: (String) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            items = coins,
            key = { "trending_${it.id}" },
        ) { coin ->
            TrendingCoinCard(
                coin = coin,
                onClick = { onCoinClick(coin.id) },
            )
        }
    }
}

@Composable
private fun TrendingCoinCard(
    coin: TrendingCoin,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(150.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = coin.imageUrl,
                    contentDescription = "${coin.name} logo",
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = coin.symbol,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Text(
                        text = coin.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (coin.currentPrice != null) {
                Text(
                    text = FormatUtils.formatPrice(coin.currentPrice),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            if (coin.priceChangePercentage24h != null) {
                Spacer(modifier = Modifier.height(4.dp))
                PriceChangeChip(
                    percentage = coin.priceChangePercentage24h,
                    isPositive = coin.priceChangePercentage24h >= 0,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    CryptoPulseTheme {
        val mockState = HomeUiState.Success(
            topCoins = listOf(previewBitcoin, previewEthereum),
            trendingCoins = listOf(
                TrendingCoin("bitcoin", "Bitcoin", "BTC", "", 1, 67234.0, 2.45),
                TrendingCoin("ethereum", "Ethereum", "ETH", "", 2, 3456.78, -2.51),
            ),
            gainers = listOf(previewBitcoin),
            losers = listOf(previewEthereum),
        )
        HomeContent(
            state = mockState,
            onRefresh = {},
            onCoinClick = {},
        )
    }
}
