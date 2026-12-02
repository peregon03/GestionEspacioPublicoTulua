package co.gov.tulua.espaciopublico.ui.requests.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.gov.tulua.espaciopublico.domain.model.Request
import co.gov.tulua.espaciopublico.domain.repository.RequestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface RequestDetailUiState {
    data object Loading : RequestDetailUiState
    data class Success(val request: Request) : RequestDetailUiState
    data class Error(val message: String) : RequestDetailUiState
}

sealed interface RequestActionState {
    data object Idle : RequestActionState
    data object Processing : RequestActionState
    data object Done : RequestActionState
    data class Failed(val message: String) : RequestActionState
}

@HiltViewModel
class RequestDetailViewModel @Inject constructor(
    private val requestRepository: RequestRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val requestId: Long = savedStateHandle.get<Long>("requestId") ?: 0L

    private val _uiState = MutableStateFlow<RequestDetailUiState>(RequestDetailUiState.Loading)
    val uiState: StateFlow<RequestDetailUiState> = _uiState.asStateFlow()

    private val _actionState = MutableStateFlow<RequestActionState>(RequestActionState.Idle)
    val actionState: StateFlow<RequestActionState> = _actionState.asStateFlow()

    init {
        loadRequest()
    }

    fun approve() {
        viewModelScope.launch {
            _actionState.value = RequestActionState.Processing
            val result = requestRepository.approveRequest(requestId)
            if (result.isSuccess) {
                _actionState.value = RequestActionState.Done
                loadRequest()
            } else {
                _actionState.value = RequestActionState.Failed(
                    result.exceptionOrNull()?.message ?: "Error al aprobar"
                )
            }
        }
    }

    fun reject(reason: String) {
        viewModelScope.launch {
            _actionState.value = RequestActionState.Processing
            val result = requestRepository.rejectRequest(requestId, reason)
            if (result.isSuccess) {
                _actionState.value = RequestActionState.Done
                loadRequest()
            } else {
                _actionState.value = RequestActionState.Failed(
                    result.exceptionOrNull()?.message ?: "Error al rechazar"
                )
            }
        }
    }

    fun resetActionState() {
        _actionState.value = RequestActionState.Idle
    }

    private fun loadRequest() {
        viewModelScope.launch {
            _uiState.value = RequestDetailUiState.Loading
            val result = requestRepository.getRequestById(requestId)
            _uiState.value = if (result.isSuccess) {
                RequestDetailUiState.Success(result.getOrThrow())
            } else {
                RequestDetailUiState.Error(
                    result.exceptionOrNull()?.message ?: "Error al cargar solicitud"
                )
            }
        }
    }
}
