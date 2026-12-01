package co.gov.tulua.espaciopublico.ui.requests

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import co.gov.tulua.espaciopublico.core.designsystem.components.RequestCard
import co.gov.tulua.espaciopublico.core.designsystem.components.SearchField
import co.gov.tulua.espaciopublico.core.designsystem.components.SkeletonBox
import co.gov.tulua.espaciopublico.core.designsystem.components.StatusBadge
import co.gov.tulua.espaciopublico.core.designsystem.components.StatusType
import co.gov.tulua.espaciopublico.core.designsystem.components.TuluaTopBar
import co.gov.tulua.espaciopublico.core.designsystem.components.UrgencyBadge
import co.gov.tulua.espaciopublico.domain.model.RequestStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestsScreen(
    viewModel: RequestsViewModel = hiltViewModel(),
    onRequestClick: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()

    val isRefreshing = uiState is RequestsUiState.Loading
    val counts = (uiState as? RequestsUiState.Success)?.counts ?: TabCounts()

    val tabs = listOf(
        RequestStatus.PENDIENTE to "Pendientes (${counts.pendientes})",
        RequestStatus.APROBADA to "Aprobadas (${counts.aprobadas})",
        RequestStatus.RECHAZADA to "Rechazadas (${counts.rechazadas})",
    )
    val selectedIndex = tabs.indexOfFirst { it.first == selectedTab }.coerceAtLeast(0)

    Scaffold(
        topBar = {
            TuluaTopBar(title = stringResource(R.string.screen_tramites))
        },
        modifier = modifier,
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Búsqueda
                SearchField(
                    query = searchQuery,
                    onQueryChange = { viewModel.searchQuery.value = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )

                // Tabs
                TabRow(
                    selectedTabIndex = selectedIndex,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                ) {
                    tabs.forEachIndexed { index, (status, label) ->
                        Tab(
                            selected = index == selectedIndex,
                            onClick = { viewModel.selectedTab.value = status },
                            text = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Contenido
                when (val state = uiState) {
                    is RequestsUiState.Loading -> RequestsSkeleton()
                    is RequestsUiState.Error -> ErrorState(
                        message = state.message,
                        onRetry = viewModel::refresh,
                    )
                    is RequestsUiState.Success -> {
                        if (state.requests.isEmpty()) {
                            EmptyState(
                                title = stringResource(R.string.empty_state_title),
                                subtitle = "No hay solicitudes en esta categoría",
                            )
                        } else {
                            RequestsList(
                                requests = state.requests,
                                onRequestClick = onRequestClick,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RequestsList(
    requests: List<co.gov.tulua.espaciopublico.domain.model.Request>,
    onRequestClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            items = requests,
            key = { it.id },
        ) { request ->
            val daysLeft = RequestsViewModel.calculateDaysLeft(request.dueAt)

            RequestCard(
                code = request.code,
                title = request.title,
                applicant = "${request.applicant} · ${request.applicantId}",
                statusBadge = {
                    StatusBadge(
                        status = request.status.toStatusType(),
                        label = request.status.toLabel(),
                    )
                },
                urgencyBadge = daysLeft?.let {
                    {
                        if (it <= 5) UrgencyBadge(daysLeft = it)
                    }
                },
                onClick = { onRequestClick(request.id) },
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun RequestsSkeleton(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(count = 6) {
            SkeletonBox(height = 80.dp)
        }
    }
}

private fun RequestStatus.toStatusType(): StatusType = when (this) {
    RequestStatus.PENDIENTE -> StatusType.WARNING
    RequestStatus.APROBADA -> StatusType.ACTIVE
    RequestStatus.RECHAZADA -> StatusType.INACTIVE
}

private fun RequestStatus.toLabel(): String = when (this) {
    RequestStatus.PENDIENTE -> "Pendiente"
    RequestStatus.APROBADA -> "Aprobada"
    RequestStatus.RECHAZADA -> "Rechazada"
}

@Preview(showBackground = true)
@Composable
private fun RequestsScreenPreview() {
    TuluaTheme {
        Scaffold(
            topBar = {
                TuluaTopBar(title = "Trámites")
            },
        ) { innerPadding ->
            Column(modifier = Modifier.padding(innerPadding)) {
                RequestsSkeleton()
            }
        }
    }
}
