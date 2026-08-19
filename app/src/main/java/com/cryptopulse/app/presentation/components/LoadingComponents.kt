package com.cryptopulse.app.presentation.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cryptopulse.app.presentation.theme.CryptoPulseTheme

/**
 * Shimmer loading effect for skeleton placeholders.
 * Provides a premium loading experience instead of a spinner.
 */
@Composable
fun ShimmerEffect(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_translate"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        ),
        start = Offset(translateAnim.value - 200, translateAnim.value - 200),
        end = Offset(translateAnim.value, translateAnim.value),
    )

    Box(
        modifier = modifier
            .background(brush = shimmerBrush, shape = MaterialTheme.shapes.small)
    )
}

/**
 * Skeleton placeholder for a coin list item — matches CoinListItem dimensions.
 */
@Composable
fun CoinListItemSkeleton(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShimmerEffect(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            ShimmerEffect(
                modifier = Modifier
                    .width(100.dp)
                    .height(14.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            ShimmerEffect(
                modifier = Modifier
                    .width(50.dp)
                    .height(12.dp)
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            ShimmerEffect(
                modifier = Modifier
                    .width(80.dp)
                    .height(14.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            ShimmerEffect(
                modifier = Modifier
                    .width(60.dp)
                    .height(12.dp)
            )
        }
    }
}

/**
 * Skeleton placeholder for a horizontal coin card.
 */
@Composable
fun CoinCardSkeleton(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .width(160.dp)
            .height(120.dp)
            .clip(MaterialTheme.shapes.medium)
    ) {
        ShimmerEffect(modifier = Modifier.matchParentSize())
    }
}

/**
 * Loading skeleton for the home screen — multiple rows.
 */
@Composable
fun HomeLoadingSkeleton() {
    Column {
        // Section header skeleton
        ShimmerEffect(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .width(120.dp)
                .height(20.dp)
        )

        // Card row skeleton
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            repeat(3) {
                CoinCardSkeleton()
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Section header skeleton
        ShimmerEffect(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .width(100.dp)
                .height(20.dp)
        )

        // List item skeletons
        repeat(5) {
            CoinListItemSkeleton()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeLoadingSkeletonPreview() {
    CryptoPulseTheme {
        HomeLoadingSkeleton()
    }
}
