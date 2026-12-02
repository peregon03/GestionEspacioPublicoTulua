package co.gov.tulua.espaciopublico.ui.events.create

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.gov.tulua.espaciopublico.domain.model.Event
import co.gov.tulua.espaciopublico.domain.model.EventStatus
import co.gov.tulua.espaciopublico.domain.model.GeoLocation
import co.gov.tulua.espaciopublico.domain.repository.EventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CreateEventFormState(
    val name: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val locationAddress: String = "",
    val locationLat: Double? = null,
    val locationLng: Double? = null,
    val organizer: String = "",
    val comuna: String = "",
    val totalSpots: String = "",
    val isEditing: Boolean = false,
    val editEventId: Long? = null,
)

sealed interface CreateEventUiState {
    data object Idle : CreateEventUiState
    data object Saving : CreateEventUiState
    data object Success : CreateEventUiState
    data class Error(val message: String) : CreateEventUiState
}

@HiltViewModel
class CreateEventViewModel @Inject constructor(
    private val eventRepository: EventRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val eventId: Long? = savedStateHandle.get<Long>("eventId")

    private val _form = MutableStateFlow(CreateEventFormState())
    val form: StateFlow<CreateEventFormState> = _form.asStateFlow()

    private val _uiState = MutableStateFlow<CreateEventUiState>(CreateEventUiState.Idle)
    val uiState: StateFlow<CreateEventUiState> = _uiState.asStateFlow()

    val isFormValid: StateFlow<Boolean> = MutableStateFlow(false)

    init {
        // Validación reactiva
        _form.onEach { f ->
            val valid = f.name.isNotBlank() &&
                f.startDate.isNotBlank() &&
                f.endDate.isNotBlank() &&
                f.endDate >= f.startDate &&
                f.organizer.isNotBlank() &&
                f.comuna.isNotBlank() &&
                (f.totalSpots.toIntOrNull() ?: 0) > 0
            (isFormValid as MutableStateFlow).value = valid
        }.launchIn(viewModelScope)

        // Modo edición
        if (eventId != null) {
            loadEvent(eventId)
        }
    }

    fun updateName(value: String) = _form.update { it.copy(name = value) }
    fun updateStartDate(value: String) = _form.update { it.copy(startDate = value) }
    fun updateEndDate(value: String) = _form.update { it.copy(endDate = value) }
    fun updateOrganizer(value: String) = _form.update { it.copy(organizer = value) }
    fun updateComuna(value: String) = _form.update { it.copy(comuna = value) }
    fun updateTotalSpots(value: String) = _form.update { it.copy(totalSpots = value) }

    fun updateLocation(lat: Double, lng: Double, address: String = "") {
        _form.update {
            it.copy(
                locationLat = lat,
                locationLng = lng,
                locationAddress = address.ifBlank { "%.4f, %.4f".format(lat, lng) },
            )
        }
    }

    fun save() {
        val f = _form.value
        viewModelScope.launch {
            _uiState.value = CreateEventUiState.Saving

            val event = Event(
                id = f.editEventId ?: 0L,
                code = "RAD-EV-NEW",
                name = f.name,
                status = EventStatus.PROGRAMADA,
                startDate = f.startDate,
                endDate = f.endDate,
                location = GeoLocation(
                    address = f.locationAddress,
                    latitude = f.locationLat ?: 4.0853,
                    longitude = f.locationLng ?: -76.1976,
                    sectorId = 1,
                ),
                organizer = f.organizer,
                comuna = f.comuna,
                totalSpots = f.totalSpots.toIntOrNull() ?: 0,
                assignedSpots = 0,
            )

            val result = if (f.isEditing) {
                eventRepository.updateEvent(event)
            } else {
                eventRepository.createEvent(event)
            }

            _uiState.value = if (result.isSuccess) {
                CreateEventUiState.Success
            } else {
                CreateEventUiState.Error(
                    result.exceptionOrNull()?.message ?: "Error al guardar"
                )
            }
        }
    }

    fun hasUnsavedChanges(): Boolean {
        val f = _form.value
        return f.name.isNotBlank() || f.startDate.isNotBlank() || f.organizer.isNotBlank()
    }

    private fun loadEvent(id: Long) {
        viewModelScope.launch {
            val result = eventRepository.getEventById(id)
            result.getOrNull()?.let { event ->
                _form.value = CreateEventFormState(
                    name = event.name,
                    startDate = event.startDate,
                    endDate = event.endDate,
                    locationAddress = event.location.address,
                    locationLat = event.location.latitude,
                    locationLng = event.location.longitude,
                    organizer = event.organizer,
                    comuna = event.comuna ?: "",
                    totalSpots = event.totalSpots.toString(),
                    isEditing = true,
                    editEventId = event.id,
                )
            }
        }
    }
}
