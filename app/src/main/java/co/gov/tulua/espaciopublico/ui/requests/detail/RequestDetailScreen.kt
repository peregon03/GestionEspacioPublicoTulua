package co.gov.tulua.espaciopublico.ui.requests.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.gov.tulua.espaciopublico.core.designsystem.TuluaTheme
import co.gov.tulua.espaciopublico.core.designsystem.components.ErrorState
import co.gov.tulua.espaciopublico.core.designsystem.components.SkeletonBox
import co.gov.tulua.espaciopublico.core.designsystem.components.StatusBadge
import co.gov.tulua.espaciopublico.core.designsystem.components.StatusType
import co.gov.tulua.espaciopublico.domain.model.Request
import co.gov.tulua.espaciopublico.domain.model.RequestStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestDetailScreen(
    viewModel: RequestDetailViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val actionState by viewModel.actionState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showApproveDialog by remember { mutableStateOf(false) }
    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectReason by remember { mutableStateOf("") }

    LaunchedEffect(actionState) {
        when (actionState) {
            is RequestActionState.Done -> {
                snackbarHostState.showSnackbar("Accion realizada exitosamente")
                viewModel.resetActionState()
            }
            is RequestActionState.Failed -> {
                snackbarHostState.showSnackbar((actionState as RequestActionState.Failed).message)
                viewModel.resetActionState()
            }
            else -> Unit
        }
    }

    // Dialog aprobar
    if (showApproveDialog) {
        AlertDialog(
            onDismissRequest = { showApproveDialog = false },
            title = { Text("Aprobar solicitud") },
            text = { Text("¿Estas seguro de aprobar esta solicitud?") },
            confirmButton = {
                TextButton(onClick = {
                    showApproveDialog = false
                    viewModel.approve()
                }) { Text("Aprobar") }
            },
            dismissButton = {
                TextButton(onClick = { showApproveDialog = false }) { Text("Cancelar") }
            },
        )
    }

    // Dialog rechazar
    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("Rechazar solicitud") },
            text = {
                Column {
                    Text("Ingresa el motivo del rechazo (minimo 10 caracteres):")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it },
                        label = { Text("Motivo") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRejectDialog = false
                        viewModel.reject(rejectReason)
                        rejectReason = ""
                    },
                    enabled = rejectReason.length >= 10,
                ) { Text("Rechazar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showRejectDialog = false
                    rejectReason = ""
                }) { Text("Cancelar") }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle solicitud", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier,
    ) { innerPadding ->
        when (val state = uiState) {
            is RequestDetailUiState.Loading -> {
                Column(
                    modifier = Modifier.padding(innerPadding).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    repeat(4) { SkeletonBox(height = 60.dp) }
                }
            }
            is RequestDetailUiState.Error -> {
                ErrorState(
                    message = state.message,
                    onRetry = {},
                    modifier = Modifier.padding(innerPadding),
                )
            }
            is RequestDetailUiState.Success -> {
                RequestDetailContent(
                    request = state.request,
                    isProcessing = actionState is RequestActionState.Processing,
                    onApprove = { showApproveDialog = true },
                    onReject = { showRejectDialog = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun RequestDetailContent(
    request: Request,
    isProcessing: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .padding(12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Encabezado
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(request.code, style = MaterialTheme.typography.labelMedium)
            StatusBadge(
                status = request.status.toDetailStatusType(),
                label = request.status.toDetailLabel(),
            )
        }

        Text(request.title, style = MaterialTheme.typography.titleMedium)

        // Datos del solicitante
        DetailSection(title = "Solicitante") {
            DetailRow("Nombre", request.applicant)
            DetailRow("Cedula", request.applicantId)
        }

        // Datos de la solicitud
        DetailSection(title = "Informacion") {
            DetailRow("Tipo", request.type.name.replace("_", " "))
            DetailRow("Fecha solicitud", request.createdAt.take(10))
            request.dueAt?.let { DetailRow("Fecha limite", it.take(10)) }
            request.location?.let { DetailRow("Ubicacion", it.address) }
        }

        // Adjuntos
        if (request.attachments.isNotEmpty()) {
            DetailSection(title = "Adjuntos") {
                request.attachments.forEach { attachment ->
                    Text(
                        text = attachment,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Motivo de rechazo
        if (request.status == RequestStatus.RECHAZADA && !request.rejectionReason.isNullOrBlank()) {
            DetailSection(title = "Motivo de rechazo") {
                Text(
                    text = request.rejectionReason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Botones de accion (solo para pendientes)
        if (request.status == RequestStatus.PENDIENTE) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onReject,
                    enabled = !isProcessing,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text("Rechazar")
                }
                Button(
                    onClick = onApprove,
                    enabled = !isProcessing,
                    modifier = Modifier.weight(1f),
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(end = 8.dp),
                            strokeWidth = 2.dp,
                        )
                    }
                    Text("Aprobar")
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun DetailSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        ),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

private fun RequestStatus.toDetailStatusType(): StatusType = when (this) {
    RequestStatus.PENDIENTE -> StatusType.WARNING
    RequestStatus.APROBADA -> StatusType.ACTIVE
    RequestStatus.RECHAZADA -> StatusType.INACTIVE
}

private fun RequestStatus.toDetailLabel(): String = when (this) {
    RequestStatus.PENDIENTE -> "Pendiente"
    RequestStatus.APROBADA -> "Aprobada"
    RequestStatus.RECHAZADA -> "Rechazada"
}

@Preview(showBackground = true)
@Composable
private fun RequestDetailScreenPreview() {
    TuluaTheme {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DetailSection(title = "Solicitante") {
                DetailRow("Nombre", "Maria Elena Gomez")
                DetailRow("Cedula", "31.987.654")
            }
        }
    }
}
