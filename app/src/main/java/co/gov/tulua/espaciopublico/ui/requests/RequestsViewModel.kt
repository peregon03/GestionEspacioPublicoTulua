package co.gov.tulua.espaciopublico.ui.requests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.gov.tulua.espaciopublico.domain.model.Request
import co.gov.tulua.espaciopublico.domain.model.RequestStatus
import co.gov.tulua.espaciopublico.domain.repository.RequestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject

private const val PAGE_SIZE = 20
private const val SEARCH_DEBOUNCE_MS = 400L

sealed interface RequestsUiState {
    data object Loading : RequestsUiState
    data class Success(
        val requests: List<Request>,
        val counts: TabCounts,
    ) : RequestsUiState
    data class Error(val message: String) : RequestsUiState
}

data class TabCounts(
    val pendientes: Int = 0,
    val aprobadas: Int = 0,
    val rechazadas: Int = 0,
)

enum class UrgencyLevel { GREEN, AMBER, RED }

@HiltViewModel
class RequestsViewModel @Inject constructor(
    private val requestRepository: RequestRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RequestsUiState>(RequestsUiState.Loading)
    val uiState: StateFlow<RequestsUiState> = _uiState.asStateFlow()

    val searchQuery = MutableStateFlow("")
    val selectedTab = MutableStateFlow(RequestStatus.PENDIENTE)

    private val _counts = MutableStateFlow(TabCounts())

    @OptIn(FlowPreview::class)
    private val filterTrigger = combine(
        searchQuery.debounce(SEARCH_DEBOUNCE_MS),
        selectedTab,
    ) { query, tab -> Pair(query, tab) }

    init {
        filterTrigger
            .onEach { (query, tab) ->
                fetchRequests(query = query, status = tab)
            }
            .launchIn(viewModelScope)

        // Cargar contadores iniciales
        loadCounts()
    }

    fun refresh() {
        _uiState.value = RequestsUiState.Loading
        loadCounts()
        fetchRequests(
            query = searchQuery.value,
            status = selectedTab.value,
        )
    }

    private fun fetchRequests(query: String, status: RequestStatus) {
        viewModelScope.launch {
            _uiState.value = RequestsUiState.Loading

            val result = requestRepository.getRequests(
                status = status,
                search = query.takeIf { it.isNotBlank() },
                page = 1,
                size = PAGE_SIZE,
            )

            if (result.isFailure) {
                _uiState.value = RequestsUiState.Error(
                    result.exceptionOrNull()?.message ?: "Error al cargar solicitudes"
                )
                return@launch
            }

            val requests = result.getOrThrow()
            _uiState.value = RequestsUiState.Success(
                requests = requests,
                counts = _counts.value,
            )
        }
    }

    private fun loadCounts() {
        viewModelScope.launch {
            val pendientes = requestRepository.getRequests(status = RequestStatus.PENDIENTE)
                .getOrNull()?.size ?: 0
            val aprobadas = requestRepository.getRequests(status = RequestStatus.APROBADA)
                .getOrNull()?.size ?: 0
            val rechazadas = requestRepository.getRequests(status = RequestStatus.RECHAZADA)
                .getOrNull()?.size ?: 0

            _counts.value = TabCounts(
                pendientes = pendientes,
                aprobadas = aprobadas,
                rechazadas = rechazadas,
            )

            // Actualizar el uiState si ya estaba en Success
            val current = _uiState.value
            if (current is RequestsUiState.Success) {
                _uiState.value = current.copy(counts = _counts.value)
            }
        }
    }

    companion object {
        private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

        fun calculateDaysLeft(dueAt: String?): Int? {
            if (dueAt == null) return null
            return try {
                val due = LocalDateTime.parse(dueAt, dateFormatter)
                val now = LocalDateTime.now()
                ChronoUnit.DAYS.between(now, due).toInt()
            } catch (_: Exception) {
                null
            }
        }

        fun urgencyLevel(daysLeft: Int?): UrgencyLevel? {
            if (daysLeft == null) return null
            return when {
                daysLeft <= 2 -> UrgencyLevel.RED
                daysLeft <= 5 -> UrgencyLevel.AMBER
                else -> UrgencyLevel.GREEN
            }
        }
    }
}
