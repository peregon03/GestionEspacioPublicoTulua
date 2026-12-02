package co.gov.tulua.espaciopublico.ui.events.calendar

import java.time.LocalDate
import java.time.YearMonth

data class CalendarState(
    val currentMonth: YearMonth = YearMonth.now(),
    val selectedDay: LocalDate? = null,
    val eventDays: Map<LocalDate, List<CalendarEvent>> = emptyMap(),
)

data class CalendarEvent(
    val id: Long,
    val name: String,
    val color: Int,
)
