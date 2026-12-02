package co.gov.tulua.espaciopublico.ui.reports

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.gov.tulua.espaciopublico.core.designsystem.TuluaTheme
import co.gov.tulua.espaciopublico.core.designsystem.components.ErrorState
import co.gov.tulua.espaciopublico.core.designsystem.components.FilterChipRow
import co.gov.tulua.espaciopublico.core.designsystem.components.SkeletonBox
import co.gov.tulua.espaciopublico.core.designsystem.components.TuluaTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: ReportsViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var menuExpanded by remember { mutableStateOf(false) }
    var sectorExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TuluaTopBar(
                title = "Reportes",
                actions = {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Exportar CSV", style = MaterialTheme.typography.bodyMedium) },
                            onClick = {
                                menuExpanded = false
                                val rows = viewModel.getExportRows()
                                if (rows.isNotEmpty()) {
                                    val uri = exportReportToCsv(context, rows, filters)
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/csv"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Compartir reporte"))
                                }
                            },
                        )
                    }
                },
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Chips de atajo de fecha
            item {
                FilterChipRow(
                    options = listOf("Mes", "Trimestre", "Ano", "Personalizado"),
                    selectedIndex = filters.shortcut.ordinal,
                    onSelect = { index ->
                        viewModel.applyShortcut(DateShortcut.entries[index])
                    },
                )
            }

            // Rango de fechas
            item {
                Text(
                    text = "Periodo: ${filters.startDate} - ${filters.endDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Selector de sector
            item {
                ExposedDropdownMenuBox(
                    expanded = sectorExpanded,
                    onExpandedChange = { sectorExpanded = !sectorExpanded },
                ) {
                    OutlinedTextField(
                        value = filters.sector ?: "Todos",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Sector") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sectorExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                    )
                    ExposedDropdownMenu(
                        expanded = sectorExpanded,
                        onDismissRequest = { sectorExpanded = false },
                    ) {
                        viewModel.sectors.forEach { sector ->
                            DropdownMenuItem(
                                text = { Text(sector, style = MaterialTheme.typography.bodyMedium) },
                                onClick = {
                                    viewModel.updateSector(sector)
                                    sectorExpanded = false
                                },
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(4.dp)) }

            // Contenido
            when (val state = uiState) {
                is ReportsUiState.Loading -> {
                    items(4) { SkeletonBox(height = 160.dp) }
                }
                is ReportsUiState.Error -> {
                    item { ErrorState(message = state.message, onRetry = {}) }
                }
                is ReportsUiState.Success -> {
                    // Placeholder gráficos — Juan Manuel los reemplazará
                    item {
                        ReportChartPlaceholder(
                            title = "Modulos por sector",
                            subtitle = "Grafico de barras",
                        )
                    }
                    item {
                        ReportChartPlaceholder(
                            title = "Formales vs Informales en el tiempo",
                            subtitle = "Grafico de lineas",
                        )
                    }
                    item {
                        ReportChartPlaceholder(
                            title = "Ocupacion de eventos",
                            subtitle = "Grafico de dona",
                        )
                    }
                    item {
                        ReportChartPlaceholder(
                            title = "Solicitudes por estado",
                            subtitle = "Grafico de dona",
                        )
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
fun ReportChartPlaceholder(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReportsScreenPreview() {
    TuluaTheme {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ReportChartPlaceholder(title = "Modulos por sector", subtitle = "Grafico de barras")
            ReportChartPlaceholder(title = "Ocupacion de eventos", subtitle = "Grafico de dona")
        }
    }
}
