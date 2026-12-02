package co.gov.tulua.espaciopublico.ui.reports.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.gov.tulua.espaciopublico.core.designsystem.TuluaTheme

data class DonutSlice(
    val label: String,
    val value: Float,
    val color: Color,
)

@Composable
fun DonutChart(
    title: String,
    slices: List<DonutSlice>,
    modifier: Modifier = Modifier,
    centerText: String? = null,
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Donut
                val textOnSurface = MaterialTheme.colorScheme.onSurface

                Canvas(
                    modifier = Modifier.size(120.dp),
                ) {
                    val total = slices.sumOf { it.value.toDouble() }.toFloat()
                    if (total <= 0f) return@Canvas

                    val strokeWidth = 24.dp.toPx()
                    val radius = (size.minDimension - strokeWidth) / 2
                    val topLeft = androidx.compose.ui.geometry.Offset(
                        (size.width - radius * 2) / 2,
                        (size.height - radius * 2) / 2,
                    )
                    val arcSize = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)

                    var startAngle = -90f
                    slices.forEach { slice ->
                        val sweep = (slice.value / total) * 360f
                        drawArc(
                            color = slice.color,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                        )
                        startAngle += sweep
                    }

                    // Center text
                    if (centerText != null) {
                        drawContext.canvas.nativeCanvas.drawText(
                            centerText,
                            size.width / 2,
                            size.height / 2 + 5.dp.toPx(),
                            android.graphics.Paint().apply {
                                color = textOnSurface.hashCode()
                                textSize = 14.dp.toPx()
                                textAlign = android.graphics.Paint.Align.CENTER
                                isFakeBoldText = true
                                isAntiAlias = true
                            },
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                // Legend
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    slices.forEach { slice ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Canvas(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape),
                            ) {
                                drawCircle(slice.color)
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${slice.label}: ${slice.value.toInt()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DonutChartPreview() {
    TuluaTheme {
        DonutChart(
            title = "Ocupacion de eventos",
            centerText = "78%",
            slices = listOf(
                DonutSlice("Ocupados", 78f, Color(0xFF2E7D32)),
                DonutSlice("Libres", 22f, Color(0xFFBDBDBD)),
            ),
            modifier = Modifier.padding(12.dp),
        )
    }
}
