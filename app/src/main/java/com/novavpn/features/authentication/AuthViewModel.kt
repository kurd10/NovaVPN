package com.novavpn.features.authentication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novavpn.core.common.AppError
import com.novavpn.core.common.Outcome
import com.novavpn.domain.repositories.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode { SIGN_IN, REGISTER }

data class AuthUiState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val email: String = "",
    val password: String = "",
    val displayName: String = "",
    val isLoading: Boolean = false,
    val error: AppError? = null,
    /** Set only after the repository (including the Firestore profile write) succeeds. */
    val isAuthenticated: Boolean = false,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }
    fun onDisplayNameChange(value: String) = _uiState.update { it.copy(displayName = value, error = null) }

    fun switchMode() {
        _uiState.update {
            it.copy(
                mode = if (it.mode == AuthMode.SIGN_IN) AuthMode.REGISTER else AuthMode.SIGN_IN,
                password = "",
                error = null,
            )
        }
    }

    fun submit() {
        val state = _uiState.value
        if (state.isLoading) return
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result: Outcome<*> = if (state.mode == AuthMode.SIGN_IN) {
                authRepository.signInWithEmail(state.email, state.password)
            } else {
                authRepository.registerWithEmail(state.displayName, state.email, state.password)
            }
            _uiState.update {
                when (result) {
                    is Outcome.Success -> it.copy(isLoading = false, password = "", error = null, isAuthenticated = true)
                    is Outcome.Failure -> it.copy(isLoading = false, error = result.error)
                }
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = authRepository.signInWithGoogle(idToken)) {
                is Outcome.Success -> _uiState.update { it.copy(isLoading = false, error = null, isAuthenticated = true) }
                is Outcome.Failure -> _uiState.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }

    fun onGoogleSignInFailed() {
        _uiState.update { it.copy(error = AppError.AUTH_GOOGLE_SIGN_IN_FAILED) }
    }
}
