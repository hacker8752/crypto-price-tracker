package com.cryptopulse.app.presentation.coin

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cryptopulse.app.domain.model.ChartTimeRange
import com.cryptopulse.app.domain.model.PricePoint
import com.cryptopulse.app.presentation.components.FormatUtils
import com.cryptopulse.app.presentation.theme.CryptoPulseTheme
import com.cryptopulse.app.presentation.theme.GainGreen
import com.cryptopulse.app.presentation.theme.LossRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Custom Canvas-based price chart.
 *
 * Design decisions:
 * - Built from scratch using Compose Canvas for full control and zero external chart dependency
 * - Cubic bezier interpolation for smooth curves
 * - Gradient fill under the line for visual depth
 * - Touch interaction with crosshair and tooltip
 * - Color changes based on overall price direction
 */
@Composable
fun PriceChart(
    prices: List<PricePoint>,
    currency: String,
    modifier: Modifier = Modifier,
) {
    if (prices.size < 2) return

    val lineColor = if (prices.last().price >= prices.first().price) GainGreen else LossRed
    val animatedColor by animateColorAsState(targetValue = lineColor, label = "chart_color")

    var touchX by remember { mutableFloatStateOf(-1f) }
    var selectedPoint by remember { mutableStateOf<PricePoint?>(null) }

    val textMeasurer = rememberTextMeasurer()

    Column(modifier = modifier) {
        // Tooltip
        if (selectedPoint != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = FormatUtils.formatPrice(selectedPoint!!.price, currency),
                    style = MaterialTheme.typography.titleMedium,
                    color = animatedColor,
                )
                Text(
                    text = formatChartDate(selectedPoint!!.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        // Chart canvas
        val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .pointerInput(prices) {
                    detectTapGestures { offset ->
                        touchX = offset.x
                        selectedPoint = findNearestPoint(prices, offset.x, size.width.toFloat())
                    }
                }
                .pointerInput(prices) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            touchX = -1f
                            selectedPoint = null
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            touchX = (touchX + dragAmount).coerceIn(0f, size.width.toFloat())
                            selectedPoint = findNearestPoint(prices, touchX, size.width.toFloat())
                        }
                    )
                }
        ) {
            val width = size.width
            val height = size.height
            val paddingTop = 8f
            val paddingBottom = 8f
            val chartHeight = height - paddingTop - paddingBottom

            val minPrice = prices.minOf { it.price }
            val maxPrice = prices.maxOf { it.price }
            val priceRange = (maxPrice - minPrice).let { if (it == 0.0) 1.0 else it }

            // Calculate points
            val points = prices.mapIndexed { index, point ->
                val x = (index.toFloat() / (prices.size - 1)) * width
                val y = paddingTop + chartHeight - ((point.price - minPrice) / priceRange * chartHeight).toFloat()
                Offset(x, y)
            }

            // Draw gradient fill
            val fillPath = Path().apply {
                moveTo(points.first().x, height)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, height)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        animatedColor.copy(alpha = 0.3f),
                        animatedColor.copy(alpha = 0.05f),
                        Color.Transparent,
                    ),
                ),
            )

            // Draw line
            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val prev = points[i - 1]
                    val curr = points[i]
                    val midX = (prev.x + curr.x) / 2
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }

            drawPath(
                path = linePath,
                color = animatedColor,
                style = Stroke(width = 2.5f, cap = StrokeCap.Round),
            )

            // Draw crosshair on touch
            if (touchX >= 0 && selectedPoint != null) {
                val touchIndex = ((touchX / width) * (prices.size - 1)).toInt()
                    .coerceIn(0, points.lastIndex)
                val touchPoint = points[touchIndex]

                // Vertical line
                drawLine(
                    color = surfaceVariant,
                    start = Offset(touchPoint.x, 0f),
                    end = Offset(touchPoint.x, height),
                    strokeWidth = 1f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 4f)),
                )

                // Dot
                drawCircle(
                    color = animatedColor,
                    radius = 6f,
                    center = touchPoint,
                )
                drawCircle(
                    color = Color.White,
                    radius = 3f,
                    center = touchPoint,
                )
            }
        }
    }
}

/**
 * Time range selector chips.
 */
@Composable
fun TimeRangeSelector(
    selectedRange: ChartTimeRange,
    onRangeSelected: (ChartTimeRange) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ChartTimeRange.entries.forEach { range ->
            FilterChip(
                selected = range == selectedRange,
                onClick = { onRangeSelected(range) },
                label = {
                    Text(
                        text = range.label,
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private fun findNearestPoint(
    prices: List<PricePoint>,
    touchX: Float,
    chartWidth: Float,
): PricePoint? {
    if (prices.isEmpty() || chartWidth <= 0) return null
    val index = ((touchX / chartWidth) * (prices.size - 1)).toInt()
        .coerceIn(0, prices.lastIndex)
    return prices[index]
}

private fun formatChartDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.US)
    return sdf.format(Date(timestamp))
}

@Preview(showBackground = true)
@Composable
private fun PriceChartPreview() {
    CryptoPulseTheme {
        val mockPrices = (0..50).map { i ->
            PricePoint(
                timestamp = System.currentTimeMillis() - (50 - i) * 3_600_000L,
                price = 65000.0 + (Math.sin(i * 0.3) * 2000) + (i * 50),
            )
        }
        PriceChart(
            prices = mockPrices,
            currency = "usd",
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TimeRangeSelectorPreview() {
    CryptoPulseTheme {
        TimeRangeSelector(
            selectedRange = ChartTimeRange.DAY_7,
            onRangeSelected = {},
        )
    }
}
