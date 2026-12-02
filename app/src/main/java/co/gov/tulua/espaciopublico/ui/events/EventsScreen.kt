package co.gov.tulua.espaciopublico.ui.events

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.gov.tulua.espaciopublico.R
import co.gov.tulua.espaciopublico.core.designsystem.TuluaTheme
import co.gov.tulua.espaciopublico.core.designsystem.components.EmptyState
import co.gov.tulua.espaciopublico.core.designsystem.components.ErrorState
import co.gov.tulua.espaciopublico.core.designsystem.components.FilterChipRow
import co.gov.tulua.espaciopublico.core.designsystem.components.SkeletonBox
import co.gov.tulua.espaciopublico.core.designsystem.components.StatusBadge
import co.gov.tulua.espaciopublico.core.designsystem.components.StatusType
import co.gov.tulua.espaciopublico.core.designsystem.components.TuluaTopBar
import co.gov.tulua.espaciopublico.domain.model.Event
import co.gov.tulua.espaciopublico.domain.model.EventStatus
import co.gov.tulua.espaciopublico.ui.events.components.EventDetailCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
    viewModel: EventsViewModel = hiltViewModel(),
    onEventClick: (Long) -> Unit = {},
    onCreateEvent: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()

    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberStandardBottomSheetState(
            initialValue = SheetValue.PartiallyExpanded,
        ),
    )

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        topBar = {
            TuluaTopBar(title = stringResource(R.string.screen_eventos))
        },
        sheetPeekHeight = 320.dp,
        sheetContent = {
            EventsSheetContent(
                uiState = uiState,
                selectedFilter = selectedFilter,
                onFilterChange = { viewModel.selectedFilter.value = it },
                onEventClick = onEventClick,
                onRetry = viewModel::refresh,
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        // Placeholder para el calendario (Juan Vargas lo implementara)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Calendario",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Proximamente",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EventsSheetContent(
    uiState: EventsUiState,
    selectedFilter: EventStatus?,
    onFilterChange: (EventStatus?) -> Unit,
    onEventClick: (Long) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Chips de filtro
        FilterChipRow(
            options = listOf("Todos", "En curso", "Programadas", "Finalizadas"),
            selectedIndex = selectedFilter.toChipIndex(),
            onSelect = { index -> onFilterChange(index.toEventStatus()) },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )

        // Contenido
        when (uiState) {
            is EventsUiState.Loading -> EventsSkeleton()
            is EventsUiState.Error -> ErrorState(
                message = uiState.message,
                onRetry = onRetry,
            )
            is EventsUiState.Success -> {
                if (uiState.events.isEmpty()) {
                    EmptyState(
                        title = "Sin eventos",
                        subtitle = "No hay eventos en esta categoria",
                    )
                } else {
                    EventsList(
                        events = uiState.events,
                        onEventClick = onEventClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun EventsList(
    events: List<Event>,
    onEventClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            items = events,
            key = { it.id },
        ) { event ->
            val spotsProgress = if (event.totalSpots > 0) {
                event.assignedSpots.toFloat() / event.totalSpots
            } else 0f

            EventDetailCard(
                name = event.name,
                dates = "${event.startDate} - ${event.endDate}",
                location = event.location.address,
                spotsLabel = "${event.assignedSpots}/${event.totalSpots}",
                spotsProgress = spotsProgress,
                statusBadge = {
                    StatusBadge(
                        status = event.status.toStatusType(),
                        label = event.status.toLabel(),
                    )
                },
                onDetailClick = { onEventClick(event.id) },
                onClick = { onEventClick(event.id) },
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun EventsSkeleton(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(count = 4) {
            SkeletonBox(height = 100.dp)
        }
    }
}

// ─── Helpers ────────────────────────────────────────────────────────────────────

private fun EventStatus?.toChipIndex(): Int = when (this) {
    null -> 0
    EventStatus.EN_CURSO -> 1
    EventStatus.PROGRAMADA -> 2
    EventStatus.FINALIZADA -> 3
}

private fun Int.toEventStatus(): EventStatus? = when (this) {
    1 -> EventStatus.EN_CURSO
    2 -> EventStatus.PROGRAMADA
    3 -> EventStatus.FINALIZADA
    else -> null
}

private fun EventStatus.toStatusType(): StatusType = when (this) {
    EventStatus.EN_CURSO -> StatusType.ACTIVE
    EventStatus.PROGRAMADA -> StatusType.WARNING
    EventStatus.FINALIZADA -> StatusType.INACTIVE
}

private fun EventStatus.toLabel(): String = when (this) {
    EventStatus.EN_CURSO -> "En curso"
    EventStatus.PROGRAMADA -> "Programada"
    EventStatus.FINALIZADA -> "Finalizada"
}

@Preview(showBackground = true)
@Composable
private fun EventsScreenPreview() {
    TuluaTheme {
        EventsSkeleton()
    }
}
