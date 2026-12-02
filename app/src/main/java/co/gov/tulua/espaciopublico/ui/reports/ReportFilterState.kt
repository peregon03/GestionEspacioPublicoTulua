package co.gov.tulua.espaciopublico.ui.reports

import java.time.LocalDate

enum class DateShortcut { MONTH, QUARTER, YEAR, CUSTOM }

data class ReportFilterState(
    val startDate: LocalDate = LocalDate.now().minusDays(30),
    val endDate: LocalDate = LocalDate.now(),
    val sector: String? = null,
    val shortcut: DateShortcut = DateShortcut.MONTH,
)
