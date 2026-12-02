package co.gov.tulua.espaciopublico.ui.events.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.gov.tulua.espaciopublico.core.designsystem.TuluaTheme
import co.gov.tulua.espaciopublico.core.map.LatLng
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val comunas = listOf(
    "Comuna 1", "Comuna 2", "Comuna 3", "Comuna 4", "Comuna 5",
    "Comuna 6", "Comuna 7", "Comuna 8", "Comuna 9",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEventScreen(
    viewModel: CreateEventViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isFormValid by viewModel.isFormValid.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showExitDialog by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        when (uiState) {
            is CreateEventUiState.Success -> onNavigateBack()
            is CreateEventUiState.Error -> {
                snackbarHostState.showSnackbar((uiState as CreateEventUiState.Error).message)
            }
            else -> Unit
        }
    }

    // Dialog de confirmación al salir
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Descartar cambios") },
            text = { Text("Tienes cambios sin guardar. ¿Deseas salir?") },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    onNavigateBack()
                }) { Text("Salir") }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) { Text("Cancelar") }
            },
        )
    }

    // DatePicker dialogs
    if (showStartDatePicker) {
        TuluaDatePickerDialog(
            onDismiss = { showStartDatePicker = false },
            onConfirm = { date ->
                viewModel.updateStartDate(date)
                showStartDatePicker = false
            },
        )
    }

    if (showEndDatePicker) {
        TuluaDatePickerDialog(
            onDismiss = { showEndDatePicker = false },
            onConfirm = { date ->
                viewModel.updateEndDate(date)
                showEndDatePicker = false
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (form.isEditing) "Editar evento" else "Nuevo evento",
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (viewModel.hasUnsavedChanges()) {
                            showExitDialog = true
                        } else {
                            onNavigateBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Nombre
            OutlinedTextField(
                value = form.name,
                onValueChange = viewModel::updateName,
                label = { Text("Nombre del evento") },
                singleLine = true,
                isError = form.name.isBlank() && form.name.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            )

            // Fechas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = form.startDate,
                    onValueChange = {},
                    label = { Text("Fecha inicio") },
                    readOnly = true,
                    modifier = Modifier
                        .weight(1f),
                    trailingIcon = {
                        IconButton(onClick = { showStartDatePicker = true }) {
                            Text("...", style = MaterialTheme.typography.bodyMedium)
                        }
                    },
                )
                OutlinedTextField(
                    value = form.endDate,
                    onValueChange = {},
                    label = { Text("Fecha fin") },
                    readOnly = true,
                    modifier = Modifier
                        .weight(1f),
                    trailingIcon = {
                        IconButton(onClick = { showEndDatePicker = true }) {
                            Text("...", style = MaterialTheme.typography.bodyMedium)
                        }
                    },
                )
            }

            // Validación de fechas
            if (form.startDate.isNotBlank() && form.endDate.isNotBlank() && form.endDate < form.startDate) {
                Text(
                    text = "La fecha fin debe ser igual o posterior a la fecha inicio",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            // Ubicación (mapa)
            LocationPickerMap(
                selectedLocation = if (form.locationLat != null && form.locationLng != null) {
                    LatLng(form.locationLat!!, form.locationLng!!)
                } else null,
                onLocationSelected = { latLng ->
                    viewModel.updateLocation(latLng.latitude, latLng.longitude)
                },
                modifier = Modifier.fillMaxWidth(),
            )

            // Organizador
            OutlinedTextField(
                value = form.organizer,
                onValueChange = viewModel::updateOrganizer,
                label = { Text("Organizador") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            // Comuna
            ComunaDropdown(
                selected = form.comuna,
                onSelect = viewModel::updateComuna,
                modifier = Modifier.fillMaxWidth(),
            )

            // Total de puestos
            OutlinedTextField(
                value = form.totalSpots,
                onValueChange = viewModel::updateTotalSpots,
                label = { Text("Total de puestos") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(8.dp))

            // Botones
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        if (viewModel.hasUnsavedChanges()) {
                            showExitDialog = true
                        } else {
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick = viewModel::save,
                    enabled = isFormValid && uiState !is CreateEventUiState.Saving,
                    modifier = Modifier.weight(1f),
                ) {
                    if (uiState is CreateEventUiState.Saving) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(end = 8.dp),
                            strokeWidth = 2.dp,
                        )
                    }
                    Text(if (form.isEditing) "Actualizar" else "Guardar")
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComunaDropdown(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = selected.ifBlank { "" },
            onValueChange = {},
            readOnly = true,
            label = { Text("Comuna/Sector") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            comunas.forEach { comuna ->
                DropdownMenuItem(
                    text = { Text(comuna, style = MaterialTheme.typography.bodyMedium) },
                    onClick = {
                        onSelect(comuna)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TuluaDatePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val datePickerState = rememberDatePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                        onConfirm(date.format(DateTimeFormatter.ISO_LOCAL_DATE))
                    }
                },
            ) { Text("Aceptar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    ) {
        DatePicker(state = datePickerState)
    }
}

@Preview(showBackground = true)
@Composable
private fun CreateEventScreenPreview() {
    TuluaTheme {
        // Preview simplificado sin ViewModel
        Scaffold { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    label = { Text("Nombre del evento") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Vista previa del formulario de evento")
            }
        }
    }
}
