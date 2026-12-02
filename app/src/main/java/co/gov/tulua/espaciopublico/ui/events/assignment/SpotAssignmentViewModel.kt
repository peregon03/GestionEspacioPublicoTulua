package co.gov.tulua.espaciopublico.ui.events.assignment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.gov.tulua.espaciopublico.domain.model.Event
import co.gov.tulua.espaciopublico.domain.model.SpotAssignment
import co.gov.tulua.espaciopublico.domain.repository.EventRepository
import co.gov.tulua.espaciopublico.domain.repository.ModuleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SpotStatus { FREE, OCCUPIED, BLOCKED }

data class SpotCell(
    val assignment: SpotAssignment?,
    val label: String,
    val status: SpotStatus,
)

sealed interface SpotAssignmentUiState {
    data object Loading : SpotAssignmentUiState
    data class Success(
        val event: Event,
        val spots: List<SpotCell>,
        val occupiedCount: Int,
        val totalCount: Int,
    ) : SpotAssignmentUiState
    data class Error(val message: String) : SpotAssignmentUiState
}

data class MerchantSearchResult(
    val id: Long,
    val name: String,
    val idNumber: String,
)

@HiltViewModel
class SpotAssignmentViewModel @Inject constructor(
    private val eventRepository: EventRepository,
    private val moduleRepository: ModuleRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val eventId: Long = savedStateHandle.get<Long>("eventId") ?: 0L

    private val _uiState = MutableStateFlow<SpotAssignmentUiState>(SpotAssignmentUiState.Loading)
    val uiState: StateFlow<SpotAssignmentUiState> = _uiState.asStateFlow()

    private val _searchResults = MutableStateFlow<List<MerchantSearchResult>>(emptyList())
    val searchResults: StateFlow<List<MerchantSearchResult>> = _searchResults.asStateFlow()

    init {
        loadData()
    }

    fun refresh() {
        _uiState.value = SpotAssignmentUiState.Loading
        loadData()
    }

    fun searchMerchants(query: String) {
        viewModelScope.launch {
            val result = moduleRepository.getModules(search = query, page = 1, size = 10)
            val modules = result.getOrNull() ?: emptyList()
            _searchResults.value = modules.map { m ->
                MerchantSearchResult(
                    id = m.id,
                    name = m.vendor.fullName,
                    idNumber = m.vendor.idNumber,
                )
            }
        }
    }

    fun assignSpot(spotLabel: String, merchantId: Long, merchantName: String) {
        viewModelScope.launch {
            val assignment = SpotAssignment(
                id = 0L,
                eventId = eventId,
                spotLabel = spotLabel,
                vendorId = merchantId,
                vendorName = merchantName,
            )
            val result = eventRepository.assignSpot(eventId, assignment)
            if (result.isSuccess) {
                loadData()
            }
        }
    }

    fun unassignSpot(assignmentId: Long) {
        viewModelScope.launch {
            val result = eventRepository.removeAssignment(eventId, assignmentId)
            if (result.isSuccess) {
                loadData()
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            val eventResult = eventRepository.getEventById(eventId)
            if (eventResult.isFailure) {
                _uiState.value = SpotAssignmentUiState.Error("No se pudo cargar el evento")
                return@launch
            }
            val event = eventResult.getOrThrow()

            val spotsResult = eventRepository.getSpots(eventId)
            val assignments = spotsResult.getOrNull() ?: emptyList()

            // Generar grilla de spots basada en totalSpots
            val spotCells = (1..event.totalSpots).map { index ->
                val zone = ('A' + (index - 1) / 10)
                val number = (index - 1) % 10 + 1
                val label = "$zone-${"%02d".format(number)}"
                val assignment = assignments.find { it.spotLabel == label }

                SpotCell(
                    assignment = assignment,
                    label = label,
                    status = when {
                        assignment?.vendorId != null -> SpotStatus.OCCUPIED
                        assignment != null -> SpotStatus.BLOCKED
                        else -> SpotStatus.FREE
                    },
                )
            }

            val occupiedCount = spotCells.count { it.status == SpotStatus.OCCUPIED }

            _uiState.value = SpotAssignmentUiState.Success(
                event = event,
                spots = spotCells,
                occupiedCount = occupiedCount,
                totalCount = event.totalSpots,
            )
        }
    }
}
