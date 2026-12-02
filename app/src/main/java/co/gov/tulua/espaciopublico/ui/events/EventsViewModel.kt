package co.gov.tulua.espaciopublico.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.gov.tulua.espaciopublico.domain.model.Event
import co.gov.tulua.espaciopublico.domain.model.EventStatus
import co.gov.tulua.espaciopublico.domain.repository.EventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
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

    init {
        selectedFilter
            .onEach { status -> fetchEvents(status) }
            .launchIn(viewModelScope)
    }

    fun refresh() {
        _uiState.value = EventsUiState.Loading
        fetchEvents(selectedFilter.value)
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
        }
    }
}
