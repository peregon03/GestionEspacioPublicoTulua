package co.gov.tulua.espaciopublico.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.gov.tulua.espaciopublico.domain.model.Event
import co.gov.tulua.espaciopublico.domain.model.EventStatus
import co.gov.tulua.espaciopublico.domain.repository.EventRepository
import co.gov.tulua.espaciopublico.ui.events.calendar.CalendarEvent
import co.gov.tulua.espaciopublico.ui.events.calendar.CalendarState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject

sealed interface EventsUiState {
    data object Loading : EventsUiState
    data class Success(val events: List<Event>) : EventsUiState
    data class Error(val message: String) : EventsUiState
}

@HiltViewModel
class EventsViewModel @Inject constructor(
    private val eventRepository: EventRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<EventsUiState>(EventsUiState.Loading)
    val uiState: StateFlow<EventsUiState> = _uiState.asStateFlow()

    val selectedFilter = MutableStateFlow<EventStatus?>(null)

    private val _calendarState = MutableStateFlow(CalendarState())
    val calendarState: StateFlow<CalendarState> = _calendarState.asStateFlow()

    private val dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    init {
        selectedFilter
            .onEach { status -> fetchEvents(status) }
            .launchIn(viewModelScope)
    }

    fun refresh() {
        _uiState.value = EventsUiState.Loading
        fetchEvents(selectedFilter.value)
    }

    fun selectDay(day: LocalDate) {
        _calendarState.value = _calendarState.value.copy(selectedDay = day)
    }

    fun previousMonth() {
        val current = _calendarState.value.currentMonth
        _calendarState.value = _calendarState.value.copy(
            currentMonth = current.minusMonths(1),
            selectedDay = null,
        )
        loadCalendarEvents(current.minusMonths(1))
    }

    fun nextMonth() {
        val current = _calendarState.value.currentMonth
        _calendarState.value = _calendarState.value.copy(
            currentMonth = current.plusMonths(1),
            selectedDay = null,
        )
        loadCalendarEvents(current.plusMonths(1))
    }

    private fun fetchEvents(status: EventStatus?) {
        viewModelScope.launch {
            _uiState.value = EventsUiState.Loading

            val result = eventRepository.getEvents(status = status)

            if (result.isFailure) {
                _uiState.value = EventsUiState.Error(
                    result.exceptionOrNull()?.message ?: "Error al cargar eventos"
                )
                return@launch
            }

            val events = result.getOrThrow()
            _uiState.value = EventsUiState.Success(events = events)
            buildCalendarDays(events)
        }
    }

    private fun buildCalendarDays(events: List<Event>) {
        val map = mutableMapOf<LocalDate, MutableList<CalendarEvent>>()
        events.forEach { event ->
            try {
                val start = LocalDate.parse(event.startDate.take(10), dateFormat)
                val end = LocalDate.parse(event.endDate.take(10), dateFormat)
                var d = start
                while (!d.isAfter(end)) {
                    map.getOrPut(d) { mutableListOf() }
                        .add(CalendarEvent(event.id, event.name, 0))
                    d = d.plusDays(1)
                }
            } catch (_: Exception) { /* skip malformed dates */ }
        }
        _calendarState.value = _calendarState.value.copy(eventDays = map)
    }

    private fun loadCalendarEvents(month: YearMonth) {
        val current = (_uiState.value as? EventsUiState.Success)?.events ?: return
        buildCalendarDays(current)
    }
}
