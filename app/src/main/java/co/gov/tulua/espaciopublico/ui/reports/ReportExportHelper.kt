package co.gov.tulua.espaciopublico.ui.reports

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileWriter

data class ReportRow(
    val sector: String,
    val totalModulos: Int,
    val formales: Int,
    val informales: Int,
    val ocupacion: Float,
    val solicitudesPendientes: Int,
)

fun exportReportToCsv(context: Context, rows: List<ReportRow>, filters: ReportFilterState): Uri {
    val archivo = File(
        context.cacheDir,
        "reporte_${filters.startDate}_${filters.endDate}_${System.currentTimeMillis()}.csv",
    )

    FileWriter(archivo, Charsets.UTF_8).use { writer ->
        writer.write(CSV_HEADER)
        writer.write("\n")

        rows.forEach { r ->
            val fila = listOf(
                r.sector.escaparCsv(),
                r.totalModulos.toString(),
                r.formales.toString(),
                r.informales.toString(),
                "%.1f%%".format(r.ocupacion * 100).escaparCsv(),
                r.solicitudesPendientes.toString(),
            ).joinToString(",")
            writer.write(fila)
            writer.write("\n")
        }
    }

    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        archivo,
    )
}

private const val CSV_HEADER =
    "Sector,Total Modulos,Formales,Informales,Ocupacion,Solicitudes Pendientes"

private fun String.escaparCsv(): String {
    val escapado = replace("\"", "\"\"")
    return "\"$escapado\""
}
