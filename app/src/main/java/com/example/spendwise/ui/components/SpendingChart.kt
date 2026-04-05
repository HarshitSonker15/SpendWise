package com.example.spendwise.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.spendwise.ui.theme.ChartColors
import com.example.spendwise.utils.CurrencyUtils
import com.example.spendwise.viewmodel.CategorySpending
import com.example.spendwise.viewmodel.DailySpending

@Composable
fun DonutChart(
    data: List<CategorySpending>,
    totalAmount: Double,
    modifier: Modifier = Modifier
) {
    var animationPlayed by remember { mutableStateOf(false) }
    val animProgress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "donutAnim"
    )
    LaunchedEffect(Unit) { animationPlayed = true }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(180.dp)) {
            val strokeWidth = 36.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2
            val topLeft = Offset(
                (size.width - 2 * radius) / 2 - strokeWidth / 2 + strokeWidth / 2,
                (size.height - 2 * radius) / 2 - strokeWidth / 2 + strokeWidth / 2
            )
            val arcSize = Size(radius * 2, radius * 2)

            var startAngle = -90f
            data.forEachIndexed { index, item ->
                val sweepAngle = (item.percentage / 100f) * 360f * animProgress
                drawArc(
                    color = ChartColors[index % ChartColors.size],
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                startAngle += (item.percentage / 100f) * 360f
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = CurrencyUtils.formatAmount(totalAmount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "This Month",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun WeeklyBarChart(
    data: List<DailySpending>,
    modifier: Modifier = Modifier
) {
    val maxAmount = data.maxOfOrNull { it.amount } ?: 1.0
    var animationPlayed by remember { mutableStateOf(false) }
    val animProgress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "barAnim"
    )
    LaunchedEffect(Unit) { animationPlayed = true }

    val barColor = MaterialTheme.colorScheme.primary
    val barBgColor = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            data.forEach { dayData ->
                val barHeight = if (maxAmount > 0) {
                    (dayData.amount / maxAmount * 100 * animProgress).toFloat()
                } else 0f

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Canvas(
                        modifier = Modifier
                            .width(24.dp)
                            .fillMaxHeight()
                    ) {
                        // Background bar
                        drawRoundRect(
                            color = barBgColor,
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f),
                            size = Size(size.width, size.height)
                        )
                        // Value bar
                        val barHeightPx = (barHeight / 100f) * size.height
                        drawRoundRect(
                            color = barColor,
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f),
                            topLeft = Offset(0f, size.height - barHeightPx),
                            size = Size(size.width, barHeightPx)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            data.forEach { dayData ->
                Text(
                    text = dayData.dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun CategoryLegend(
    data: List<CategorySpending>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        data.forEachIndexed { index, item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Canvas(modifier = Modifier.size(12.dp)) {
                    drawCircle(
                        color = ChartColors[index % ChartColors.size],
                        radius = size.minDimension / 2
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item.category,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${item.percentage.toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = CurrencyUtils.formatAmount(item.amount),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
