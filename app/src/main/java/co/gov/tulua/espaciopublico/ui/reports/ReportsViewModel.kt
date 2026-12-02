package co.gov.tulua.espaciopublico.ui.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import javax.inject.Inject

sealed interface ReportsUiState {
    data object Loading : ReportsUiState
    data class Success(
        val rows: List<ReportRow>,
        val filters: ReportFilterState,
    ) : ReportsUiState
    data class Error(val message: String) : ReportsUiState
}

@HiltViewModel
class ReportsViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow<ReportsUiState>(ReportsUiState.Loading)
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()

    private val _filters = MutableStateFlow(ReportFilterState())
    val filters: StateFlow<ReportFilterState> = _filters.asStateFlow()

    val sectors = listOf("Todos", "Sector 1", "Sector 2", "Sector 3", "Sector 4", "Sector 5")

    init {
        _filters
            .onEach { loadReportData(it) }
            .launchIn(viewModelScope)
    }

    fun applyShortcut(shortcut: DateShortcut) {
        val now = LocalDate.now()
        val start = when (shortcut) {
            DateShortcut.MONTH -> now.minusDays(30)
            DateShortcut.QUARTER -> now.minusDays(90)
            DateShortcut.YEAR -> now.minusDays(365)
            DateShortcut.CUSTOM -> _filters.value.startDate
        }
        _filters.update {
            it.copy(
                shortcut = shortcut,
                startDate = start,
                endDate = if (shortcut != DateShortcut.CUSTOM) now else it.endDate,
            )
        }
    }

    fun updateStartDate(date: LocalDate) {
        _filters.update { it.copy(startDate = date, shortcut = DateShortcut.CUSTOM) }
    }

    fun updateEndDate(date: LocalDate) {
        _filters.update { it.copy(endDate = date, shortcut = DateShortcut.CUSTOM) }
    }

    fun updateSector(sector: String?) {
        _filters.update { it.copy(sector = if (sector == "Todos") null else sector) }
    }

    fun getExportRows(): List<ReportRow> {
        return (_uiState.value as? ReportsUiState.Success)?.rows ?: emptyList()
    }

    private fun loadReportData(filters: ReportFilterState) {
        // Datos mock — serán reemplazados por datos reales del repositorio
        val mockRows = listOf(
            ReportRow("Sector 1", 45, 30, 15, 0.78f, 3),
            ReportRow("Sector 2", 32, 20, 12, 0.65f, 5),
            ReportRow("Sector 3", 28, 18, 10, 0.55f, 2),
            ReportRow("Sector 4", 15, 8, 7, 0.42f, 1),
            ReportRow("Sector 5", 52, 35, 17, 0.92f, 8),
        ).let { rows ->
            if (filters.sector != null) {
                rows.filter { it.sector == filters.sector }
            } else rows
        }

        _uiState.value = ReportsUiState.Success(
            rows = mockRows,
            filters = filters,
        )
    }
}
