package co.gov.tulua.espaciopublico.ui.reports.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.gov.tulua.espaciopublico.core.designsystem.TuluaTheme

data class BarEntry(
    val label: String,
    val value: Float,
    val color: Color,
)

@Composable
fun BarChart(
    title: String,
    entries: List<BarEntry>,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(Modifier.height(8.dp))

            val textColor = MaterialTheme.colorScheme.onSurfaceVariant
            val axisColor = MaterialTheme.colorScheme.outlineVariant

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
            ) {
                if (entries.isEmpty()) return@Canvas

                val maxVal = entries.maxOf { it.value }.coerceAtLeast(1f)
                val barSpacing = 8.dp.toPx()
                val labelHeight = 20.dp.toPx()
                val chartHeight = size.height - labelHeight
                val barWidth = (size.width - barSpacing * (entries.size + 1)) / entries.size

                // Axis line
                drawLine(
                    color = axisColor,
                    start = Offset(0f, chartHeight),
                    end = Offset(size.width, chartHeight),
                    strokeWidth = 1.dp.toPx(),
                )

                entries.forEachIndexed { index, entry ->
                    val barHeight = (entry.value / maxVal) * (chartHeight - 8.dp.toPx())
                    val x = barSpacing + index * (barWidth + barSpacing)
                    val y = chartHeight - barHeight

                    // Bar
                    drawRect(
                        color = entry.color,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                    )

                    // Value on top
                    drawContext.canvas.nativeCanvas.drawText(
                        entry.value.toInt().toString(),
                        x + barWidth / 2,
                        y - 4.dp.toPx(),
                        android.graphics.Paint().apply {
                            color = textColor.hashCode()
                            textSize = 10.dp.toPx()
                            textAlign = android.graphics.Paint.Align.CENTER
                            isAntiAlias = true
                        },
                    )

                    // Label below
                    drawContext.canvas.nativeCanvas.drawText(
                        entry.label,
                        x + barWidth / 2,
                        size.height - 2.dp.toPx(),
                        android.graphics.Paint().apply {
                            color = textColor.hashCode()
                            textSize = 9.dp.toPx()
                            textAlign = android.graphics.Paint.Align.CENTER
                            isAntiAlias = true
                        },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BarChartPreview() {
    TuluaTheme {
        BarChart(
            title = "Modulos por sector",
            entries = listOf(
                BarEntry("S1", 45f, Color(0xFF2E7D32)),
                BarEntry("S2", 32f, Color(0xFF1565C0)),
                BarEntry("S3", 28f, Color(0xFFE65100)),
                BarEntry("S4", 15f, Color(0xFF6A1B9A)),
                BarEntry("S5", 52f, Color(0xFFC62828)),
            ),
            modifier = Modifier.padding(12.dp),
        )
    }
}
