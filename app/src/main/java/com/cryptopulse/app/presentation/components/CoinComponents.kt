package com.cryptopulse.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.cryptopulse.app.domain.model.CryptoAsset
import com.cryptopulse.app.presentation.theme.CryptoPulseTheme
import com.cryptopulse.app.presentation.theme.GainGreen
import com.cryptopulse.app.presentation.theme.GainGreenLight
import com.cryptopulse.app.presentation.theme.LossRed
import com.cryptopulse.app.presentation.theme.LossRedLight

/**
 * Standard coin list item used throughout the app.
 * Shows logo, name, symbol, price, and 24h change with icon indicator.
 * Price movement is communicated via color AND icon (not color alone).
 */
@Composable
fun CoinListItem(
    asset: CryptoAsset,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPositive = asset.priceChangePercentage24h >= 0

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Coin logo
        AsyncImage(
            model = asset.imageUrl,
            contentDescription = "${asset.name} logo",
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop,
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Name & symbol
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = asset.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = asset.symbol,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Price & change
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = FormatUtils.formatPrice(asset.currentPrice, asset.currency),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            PriceChangeChip(
                percentage = asset.priceChangePercentage24h,
                isPositive = isPositive,
            )
        }
    }
}

/**
 * Compact coin card for horizontal scrolling sections (trending, gainers, losers).
 */
@Composable
fun CoinCard(
    asset: CryptoAsset,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPositive = asset.priceChangePercentage24h >= 0

    Card(
        onClick = onClick,
        modifier = modifier.width(160.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = asset.imageUrl,
                    contentDescription = "${asset.name} logo",
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = asset.symbol,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Text(
                        text = asset.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = FormatUtils.formatPrice(asset.currentPrice, asset.currency),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(modifier = Modifier.height(4.dp))

            PriceChangeChip(
                percentage = asset.priceChangePercentage24h,
                isPositive = isPositive,
            )
        }
    }
}

/**
 * Price change indicator chip with icon + text.
 * Uses both color and icon (↑/↓) to communicate direction — accessible.
 */
@Composable
fun PriceChangeChip(
    percentage: Double,
    isPositive: Boolean,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (isPositive) GainGreenLight else LossRedLight
    val contentColor = if (isPositive) GainGreen else LossRed
    val icon = if (isPositive) Icons.Filled.TrendingUp else Icons.Filled.TrendingDown
    val contentDescription = if (isPositive) "Price increased" else "Price decreased"

    Row(
        modifier = modifier
            .background(
                color = backgroundColor.copy(alpha = 0.3f),
                shape = MaterialTheme.shapes.small,
            )
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(14.dp),
            tint = contentColor,
        )
        Text(
            text = FormatUtils.formatPercentage(percentage),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
        )
    }
}

// Preview data
internal val previewBitcoin = CryptoAsset(
    id = "bitcoin", symbol = "BTC", name = "Bitcoin",
    imageUrl = "https://assets.coingecko.com/coins/images/1/large/bitcoin.png",
    currentPrice = 67234.0, marketCap = 1_320_000_000_000L, marketCapRank = 1,
    totalVolume = 28_500_000_000.0, priceChange24h = 1234.56,
    priceChangePercentage24h = 2.45, high24h = 68000.0, low24h = 65500.0,
    ath = 73737.0, athChangePercentage = -8.82, athDate = "2024-03-14",
    circulatingSupply = 19_600_000.0, totalSupply = 21_000_000.0, maxSupply = 21_000_000.0,
    lastUpdated = null, currency = "usd"
)

internal val previewEthereum = CryptoAsset(
    id = "ethereum", symbol = "ETH", name = "Ethereum",
    imageUrl = "https://assets.coingecko.com/coins/images/279/large/ethereum.png",
    currentPrice = 3456.78, marketCap = 415_000_000_000L, marketCapRank = 2,
    totalVolume = 12_300_000_000.0, priceChange24h = -89.12,
    priceChangePercentage24h = -2.51, high24h = 3550.0, low24h = 3400.0,
    ath = 4878.0, athChangePercentage = -29.14, athDate = "2021-11-10",
    circulatingSupply = 120_000_000.0, totalSupply = null, maxSupply = null,
    lastUpdated = null, currency = "usd"
)

@Preview(showBackground = true)
@Composable
private fun CoinListItemPreview() {
    CryptoPulseTheme {
        Column {
            CoinListItem(asset = previewBitcoin, onClick = {})
            CoinListItem(asset = previewEthereum, onClick = {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CoinCardPreview() {
    CryptoPulseTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CoinCard(asset = previewBitcoin, onClick = {})
            CoinCard(asset = previewEthereum, onClick = {})
        }
    }
}
