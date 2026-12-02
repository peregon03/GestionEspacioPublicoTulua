package co.gov.tulua.espaciopublico.ui.reports

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object PdfExportHelper {

    private const val PAGE_WIDTH = 595  // A4
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f
    private const val ROW_HEIGHT = 22f

    fun exportReportToPdf(
        context: Context,
        rows: List<ReportRow>,
        filters: ReportFilterState,
    ): Uri {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        drawHeader(canvas, filters)
        drawTable(canvas, rows)

        document.finishPage(page)

        val file = File(
            context.cacheDir,
            "reporte_${filters.startDate}_${filters.endDate}_${System.currentTimeMillis()}.pdf",
        )

        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file,
        )
    }

    private fun drawHeader(canvas: Canvas, filters: ReportFilterState) {
        val titlePaint = Paint().apply {
            color = Color.parseColor("#1B5E20")
            textSize = 18f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 11f
            isAntiAlias = true
        }

        canvas.drawText(
            "Secretaria de Gobierno - Espacio Publico Tulua",
            MARGIN, MARGIN + 18f, titlePaint,
        )
        canvas.drawText(
            "Periodo: ${filters.startDate} - ${filters.endDate}" +
                (filters.sector?.let { " | Sector: $it" } ?: ""),
            MARGIN, MARGIN + 36f, subtitlePaint,
        )
    }

    private fun drawTable(canvas: Canvas, rows: List<ReportRow>) {
        val headerPaint = Paint().apply {
            color = Color.WHITE
            textSize = 10f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val cellPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 10f
            isAntiAlias = true
        }
        val headerBgPaint = Paint().apply {
            color = Color.parseColor("#2E7D32")
            style = Paint.Style.FILL
        }
        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 0.5f
        }

        val headers = listOf(
            "Sector", "Total", "Formales", "Informales", "Ocupacion", "Solicitudes",
        )
        val colWidths = floatArrayOf(130f, 65f, 75f, 80f, 75f, 80f)

        val tableTop = MARGIN + 60f
        var y = tableTop

        // Header row bg
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + ROW_HEIGHT, headerBgPaint)
        var x = MARGIN + 4f
        headers.forEachIndexed { i, header ->
            canvas.drawText(header, x, y + 15f, headerPaint)
            x += colWidths[i]
        }
        y += ROW_HEIGHT

        // Data rows
        rows.forEach { row ->
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
            x = MARGIN + 4f
            val values = listOf(
                row.sector,
                row.totalModulos.toString(),
                row.formales.toString(),
                row.informales.toString(),
                "%.1f%%".format(row.ocupacion * 100),
                row.solicitudesPendientes.toString(),
            )
            values.forEachIndexed { i, value ->
                canvas.drawText(value, x, y + 15f, cellPaint)
                x += colWidths[i]
            }
            y += ROW_HEIGHT
        }

        // Bottom line
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)

        // Footer
        val footerPaint = Paint().apply {
            color = Color.GRAY
            textSize = 9f
            isAntiAlias = true
        }
        canvas.drawText(
            "Generado automaticamente - Gestion Espacio Publico Tulua",
            MARGIN, PAGE_HEIGHT - MARGIN, footerPaint,
        )
    }
}
