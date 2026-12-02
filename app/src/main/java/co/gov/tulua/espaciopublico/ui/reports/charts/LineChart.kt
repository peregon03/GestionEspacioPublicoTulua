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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.gov.tulua.espaciopublico.core.designsystem.TuluaTheme

data class LineSeries(
    val label: String,
    val values: List<Float>,
    val color: Color,
)

@Composable
fun LineChart(
    title: String,
    series: List<LineSeries>,
    xLabels: List<String>,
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
            val gridColor = MaterialTheme.colorScheme.outlineVariant

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
            ) {
                val allValues = series.flatMap { it.values }
                if (allValues.isEmpty()) return@Canvas

                val maxVal = allValues.max().coerceAtLeast(1f)
                val labelHeight = 20.dp.toPx()
                val chartHeight = size.height - labelHeight
                val pointCount = xLabels.size.coerceAtLeast(2)
                val stepX = size.width / (pointCount - 1).coerceAtLeast(1)

                // Grid lines
                for (i in 0..3) {
                    val y = chartHeight * i / 3f
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 0.5.dp.toPx())
                }

                // X labels
                xLabels.forEachIndexed { i, label ->
                    drawContext.canvas.nativeCanvas.drawText(
                        label,
                        stepX * i,
                        size.height - 2.dp.toPx(),
                        android.graphics.Paint().apply {
                            color = textColor.hashCode()
                            textSize = 9.dp.toPx()
                            textAlign = android.graphics.Paint.Align.CENTER
                            isAntiAlias = true
                        },
                    )
                }

                // Draw each series
                series.forEach { line ->
                    val path = Path()
                    line.values.forEachIndexed { i, value ->
                        val x = stepX * i
                        val y = chartHeight - (value / maxVal) * (chartHeight - 8.dp.toPx())
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }

                    drawPath(
                        path = path,
                        color = line.color,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                    )

                    // Dots
                    line.values.forEachIndexed { i, value ->
                        val x = stepX * i
                        val y = chartHeight - (value / maxVal) * (chartHeight - 8.dp.toPx())
                        drawCircle(line.color, radius = 3.dp.toPx(), center = Offset(x, y))
                    }
                }
            }

            // Legend
            Spacer(Modifier.height(4.dp))
            androidx.compose.foundation.layout.Row(
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
            ) {
                series.forEach { line ->
                    androidx.compose.foundation.layout.Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp),
                    ) {
                        Canvas(Modifier.height(8.dp).padding(end = 2.dp)) {
                            drawCircle(line.color, radius = 4.dp.toPx())
                        }
                        Text(
                            text = line.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LineChartPreview() {
    TuluaTheme {
        LineChart(
            title = "Formales vs Informales",
            series = listOf(
                LineSeries("Formales", listOf(20f, 25f, 30f, 28f, 35f, 40f), Color(0xFF2E7D32)),
                LineSeries("Informales", listOf(15f, 12f, 18f, 14f, 10f, 8f), Color(0xFFE65100)),
            ),
            xLabels = listOf("Jul", "Ago", "Sep", "Oct", "Nov", "Dic"),
            modifier = Modifier.padding(12.dp),
        )
    }
}
