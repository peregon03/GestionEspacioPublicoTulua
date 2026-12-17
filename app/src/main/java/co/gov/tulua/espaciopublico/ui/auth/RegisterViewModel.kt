package co.gov.tulua.espaciopublico.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.gov.tulua.espaciopublico.data.local.session.SessionManager
import co.gov.tulua.espaciopublico.domain.model.User
import co.gov.tulua.espaciopublico.domain.model.UserRole
import co.gov.tulua.espaciopublico.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface RegisterUiState {
    data object Idle : RegisterUiState
    data object Loading : RegisterUiState
    data class Success(val user: User) : RegisterUiState
    data class Error(val message: String) : RegisterUiState
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RegisterUiState>(RegisterUiState.Idle)
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    val name = MutableStateFlow("")
    val email = MutableStateFlow("")
    val password = MutableStateFlow("")
    val confirmPassword = MutableStateFlow("")
    val selectedRole = MutableStateFlow(UserRole.COMERCIANTE)
    val passwordVisible = MutableStateFlow(false)

    val isFormValid: StateFlow<Boolean> get() = _isFormValid
    private val _isFormValid = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            combine(name, email, password, confirmPassword) { n, e, p, cp ->
                n.isNotBlank() &&
                    e.contains("@") &&
                    p.length >= 6 &&
                    p == cp
            }.collect { _isFormValid.value = it }
        }
    }

    fun togglePasswordVisibility() {
        passwordVisible.value = !passwordVisible.value
    }

    fun register() {
        if (_uiState.value is RegisterUiState.Loading) return

        val n = name.value.trim()
        val e = email.value.trim()
        val p = password.value
        val cp = confirmPassword.value

        if (n.isBlank()) {
            _uiState.value = RegisterUiState.Error("Ingrese su nombre completo")
            return
        }
        if (!e.contains("@")) {
            _uiState.value = RegisterUiState.Error("Ingrese un correo electronico valido (ej: usuario@correo.com)")
            return
        }
        if (p.length < 6) {
            _uiState.value = RegisterUiState.Error("La contrasena debe tener al menos 6 caracteres")
            return
        }
        if (p != cp) {
            _uiState.value = RegisterUiState.Error("Las contrasenas no coinciden")
            return
        }

        _uiState.value = RegisterUiState.Loading

        viewModelScope.launch {
            authRepository.register(n, e, p, selectedRole.value)
                .onSuccess { response ->
                    sessionManager.saveSession(
                        user = response.user,
                        token = response.token,
                        refreshToken = response.refreshToken,
                    )
                    _uiState.value = RegisterUiState.Success(response.user)
                }
                .onFailure { error ->
                    _uiState.value = RegisterUiState.Error(
                        error.message ?: "No se pudo crear la cuenta. Intente de nuevo"
                    )
                }
        }
    }

    fun clearError() {
        if (_uiState.value is RegisterUiState.Error) {
            _uiState.value = RegisterUiState.Idle
        }
    }
}
