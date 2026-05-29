package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Distinctive modern color palettes for charts
val ChartColors = listOf(
    Color(0xFF3B82F6), // Blue
    Color(0xFF10B981), // Green
    Color(0xFFF59E0B), // Yellow
    Color(0xFFEF4444), // Red
    Color(0xFF8B5CF6), // Purple
    Color(0xFFEC4899), // Pink
    Color(0xFF06B6D4), // Cyan
    Color(0xFFF97316), // Orange
    Color(0xFF14B8A6), // Teal
    Color(0xFF6366F1), // Indigo
    Color(0xFF84CC16), // Lime
    Color(0xFFD946EF)  // Magenta
)

@Composable
fun AnimatedPieChart(
    data: Map<String, Double>,
    modifier: Modifier = Modifier
) {
    val total = data.values.sum()
    if (total <= 0.0) {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No data available",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                fontSize = 14.sp
            )
        }
        return
    }

    val animationProgress = remember { Animatable(0f) }
    LaunchedEffect(data) {
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000)
        )
    }

    val segments = remember(data) {
        var currentSum = 0.0
        data.toList().mapIndexed { index, (category, amount) ->
            val sweep = (amount / total * 360).toFloat()
            val start = (currentSum / total * 360).toFloat()
            currentSum += amount
            PieSegment(
                category = category,
                amount = amount,
                startAngle = start,
                sweepAngle = sweep,
                color = ChartColors[index % ChartColors.size]
            )
        }
    }

    Row(
        modifier = modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Draw Pie Chart
        Box(
            modifier = Modifier
                .size(140.dp)
                .weight(1.2f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 32.dp.toPx()
                val radius = (size.minDimension - strokeWidth) / 2
                val centerOffset = Offset(size.width / 2, size.height / 2)
                val innerSize = Size(radius * 2, radius * 2)
                val topLeft = Offset((size.width - radius * 2) / 2, (size.height - radius * 2) / 2)

                segments.forEach { segment ->
                    drawArc(
                        color = segment.color,
                        startAngle = -90f + (segment.startAngle * animationProgress.value),
                        sweepAngle = segment.sweepAngle * animationProgress.value,
                        useCenter = false,
                        topLeft = topLeft,
                        size = innerSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }
            
            // Center breakdown label
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Total Spent",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Text(
                    text = "৳${"%.0f".format(total)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Side Legend (Max 5 to avoid overflow)
        Column(
            modifier = Modifier
                .weight(1.8f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center
        ) {
            data.toList().sortedByDescending { it.second }.take(4).forEachIndexed { i, (category, amount) ->
                val segmentColor = segments.find { it.category == category }?.color ?: ChartColors[i % ChartColors.size]
                val pct = (amount / total * 100).toInt()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(segmentColor)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = category,
                            fontSize = 12.sp,
                            maxLines = 1,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "$pct%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
            if (data.size > 4) {
                Text(
                    text = "+ ${data.size - 4} other categories",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.padding(start = 18.dp, top = 2.dp)
                )
            }
        }
    }
}

data class PieSegment(
    val category: String,
    val amount: Double,
    val startAngle: Float,
    val sweepAngle: Float,
    val color: Color
)

@Composable
fun ComparingBarChart(
    labelPrev: String,
    valPrev: Double,
    labelCurr: String,
    valCurr: Double,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val maxVal = maxOf(valPrev, valCurr, 100.0)
    
    val heightProgressPrev = remember { Animatable(0f) }
    val heightProgressCurr = remember { Animatable(0f) }

    LaunchedEffect(valPrev, valCurr) {
        heightProgressPrev.animateTo(
            targetValue = (valPrev / maxVal).toFloat(),
            animationSpec = tween(durationMillis = 800)
        )
    }
    LaunchedEffect(valPrev, valCurr) {
        heightProgressCurr.animateTo(
            targetValue = (valCurr / maxVal).toFloat(),
            animationSpec = tween(durationMillis = 1000)
        )
    }

    Row(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        // Left Column (Previous Month)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "$currencySymbol${"%.0f".format(valPrev)}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(140.dp * heightProgressPrev.value)
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .background(Color(0xFFFFB74D)) // Warm Orange-Gold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = labelPrev,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        // Right Column (Current Month)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "$currencySymbol${"%.0f".format(valCurr)}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(140.dp * heightProgressCurr.value)
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .background(MaterialTheme.colorScheme.primary) // Main Soft Blue
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = labelCurr,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
