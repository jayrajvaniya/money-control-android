package com.moneycontrol.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.moneycontrol.app.data.CategoryTotal
import com.moneycontrol.app.ui.theme.ChartColors
import com.moneycontrol.app.ui.theme.Surface1
import com.moneycontrol.app.ui.theme.TextOnDark
import com.moneycontrol.app.ui.theme.TextSecondary
import kotlin.math.min

@Composable
fun CategoryPieChart(data: List<CategoryTotal>, modifier: Modifier = Modifier) {
    val total = data.sumOf { it.total }
    if (total <= 0 || data.isEmpty()) {
        Box(modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
            Text("No expenses yet this period", color = TextSecondary)
        }
        return
    }

    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(160.dp)) {
                var startAngle = -90f
                val diameter = min(size.width, size.height)
                val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
                data.forEachIndexed { index, item ->
                    val sweep = (item.total / total * 360).toFloat()
                    drawArc(
                        color = ChartColors[index % ChartColors.size],
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = true,
                        topLeft = topLeft,
                        size = Size(diameter, diameter)
                    )
                    startAngle += sweep
                }
                // Donut hole to match the modern card style
                drawArc(
                    color = Surface1,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = true,
                    topLeft = Offset(topLeft.x + diameter * 0.3f, topLeft.y + diameter * 0.3f),
                    size = Size(diameter * 0.4f, diameter * 0.4f)
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            data.take(6).forEachIndexed { index, item ->
                val percent = (item.total / total * 100).toInt()
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .background(ChartColors[index % ChartColors.size], shape = androidx.compose.foundation.shape.CircleShape)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${item.category} • $percent%",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = TextOnDark
                    )
                }
            }
        }
    }
}

@Composable
fun SimpleBarChart(
    labels: List<String>,
    values: List<Float>,
    barColor: Color = ChartColors[0],
    modifier: Modifier = Modifier
) {
    val maxValue = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        values.forEachIndexed { index, value ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val heightFraction = (value / maxValue).coerceIn(0f, 1f)
                Box(
                    Modifier
                        .width(20.dp)
                        .height((120 * heightFraction).dp)
                        .background(barColor, shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                )
                Spacer(Modifier.height(4.dp))
                Text(labels.getOrElse(index) { "" }, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun TargetProgressBar(progress: Float, modifier: Modifier = Modifier, warningThreshold: Float = 0.85f) {
    val color = when {
        progress >= 1f -> com.moneycontrol.app.ui.theme.Coral
        progress >= warningThreshold -> com.moneycontrol.app.ui.theme.Amber
        else -> com.moneycontrol.app.ui.theme.Violet
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .background(com.moneycontrol.app.ui.theme.Surface2, shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(color, shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
        )
    }
}
