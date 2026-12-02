package co.gov.tulua.espaciopublico.ui.events.assignment

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.gov.tulua.espaciopublico.core.designsystem.TuluaTheme
import co.gov.tulua.espaciopublico.core.designsystem.components.ErrorState
import co.gov.tulua.espaciopublico.core.designsystem.components.SkeletonBox

private val SpotGreen = Color(0xFF4CAF50)
private val SpotRed = Color(0xFFF44336)
private val SpotGray = Color(0xFF9E9E9E)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SpotAssignmentScreen(
    viewModel: SpotAssignmentViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

    var selectedSpot by remember { mutableStateOf<SpotCell?>(null) }
    var showAssignSheet by remember { mutableStateOf(false) }
    var showUnassignDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // Dialog de desasignar
    if (showUnassignDialog && selectedSpot != null) {
        AlertDialog(
            onDismissRequest = { showUnassignDialog = false },
            title = { Text("Desasignar puesto") },
            text = {
                Text("¿Deseas desasignar a ${selectedSpot?.assignment?.vendorName} del puesto ${selectedSpot?.label}?")
            },
            confirmButton = {
                TextButton(onClick = {
                    selectedSpot?.assignment?.id?.let { viewModel.unassignSpot(it) }
                    showUnassignDialog = false
                    selectedSpot = null
                }) {
                    Text("Desasignar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnassignDialog = false }) { Text("Cancelar") }
            },
        )
    }

    // Bottom sheet para asignar
    if (showAssignSheet && selectedSpot != null) {
        ModalBottomSheet(
            onDismissRequest = {
                showAssignSheet = false
                selectedSpot = null
                searchQuery = ""
            },
            sheetState = rememberModalBottomSheetState(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Asignar puesto ${selectedSpot?.label}",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        viewModel.searchMerchants(it)
                    },
                    label = { Text("Buscar comerciante") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.height(240.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(searchResults) { merchant ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.assignSpot(
                                        spotLabel = selectedSpot!!.label,
                                        merchantId = merchant.id,
                                        merchantName = merchant.name,
                                    )
                                    showAssignSheet = false
                                    selectedSpot = null
                                    searchQuery = ""
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            ),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = merchant.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text(
                                    text = "CC: ${merchant.idNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Asignacion de puestos", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        when (val state = uiState) {
            is SpotAssignmentUiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SkeletonBox(height = 80.dp)
                    SkeletonBox(height = 300.dp)
                }
            }
            is SpotAssignmentUiState.Error -> {
                ErrorState(
                    message = state.message,
                    onRetry = viewModel::refresh,
                    modifier = Modifier.padding(innerPadding),
                )
            }
            is SpotAssignmentUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Info del evento
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = state.event.name,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "${state.event.startDate} - ${state.event.endDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Text(
                                    text = state.event.location.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                                )
                            }
                        }
                    }

                    // Contador
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Puestos: ${state.occupiedCount}/${state.totalCount} ocupados",
                                style = MaterialTheme.typography.labelMedium,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LegendItem(color = SpotGreen, label = "Libre")
                                LegendItem(color = SpotRed, label = "Ocupado")
                                LegendItem(color = SpotGray, label = "Bloqueado")
                            }
                        }
                    }

                    // Grilla de spots
                    item {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            state.spots.forEach { spot ->
                                SpotBox(
                                    spot = spot,
                                    onClick = {
                                        selectedSpot = spot
                                        when (spot.status) {
                                            SpotStatus.FREE -> showAssignSheet = true
                                            SpotStatus.OCCUPIED -> showUnassignDialog = true
                                            SpotStatus.BLOCKED -> { /* no-op */ }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotBox(
    spot: SpotCell,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = when (spot.status) {
        SpotStatus.FREE -> SpotGreen
        SpotStatus.OCCUPIED -> SpotRed
        SpotStatus.BLOCKED -> SpotGray
    }

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor.copy(alpha = 0.2f))
            .border(1.dp, bgColor, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = spot.label,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            color = bgColor,
        )
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SpotBoxPreview() {
    TuluaTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SpotBox(SpotCell(null, "A-01", SpotStatus.FREE), onClick = {})
            SpotBox(SpotCell(null, "A-02", SpotStatus.OCCUPIED), onClick = {})
            SpotBox(SpotCell(null, "A-03", SpotStatus.BLOCKED), onClick = {})
        }
    }
}
