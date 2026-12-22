package com.novavpn.features.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novavpn.core.common.AppError
import com.novavpn.core.common.Loadable
import com.novavpn.core.common.Outcome
import com.novavpn.domain.models.AuthState
import com.novavpn.domain.models.DeviceInfo
import com.novavpn.domain.repositories.AuthRepository
import com.novavpn.domain.repositories.DeviceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val authState: AuthState = AuthState.Unknown,
    val device: Loadable<DeviceInfo> = Loadable.Loading,
    val verificationSent: Boolean = false,
    val verificationError: AppError? = null,
)

private data class VerificationState(
    val sent: Boolean = false,
    val error: AppError? = null,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val deviceRepository: DeviceRepository,
) : ViewModel() {

    private val device = MutableStateFlow<Loadable<DeviceInfo>>(Loadable.Loading)
    private val verification = MutableStateFlow(VerificationState())

    val uiState: StateFlow<ProfileUiState> = combine(
        authRepository.authState,
        device,
        verification,
    ) { authState, deviceState, verificationState ->
        ProfileUiState(
            authState = authState,
            device = deviceState,
            verificationSent = verificationState.sent,
            verificationError = verificationState.error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(),
    )

    init {
        viewModelScope.launch {
            device.value = runCatching { deviceRepository.getThisDevice() }
                .fold(
                    onSuccess = { Loadable.Ready(it) },
                    onFailure = { Loadable.Failed(AppError.UNKNOWN) },
                )
        }
    }

    fun signOut() {
        viewModelScope.launch { authRepository.signOut() }
    }

    fun resendVerificationEmail() {
        viewModelScope.launch {
            verification.value = when (val result = authRepository.sendEmailVerification()) {
                is Outcome.Success -> VerificationState(sent = true)
                is Outcome.Failure -> VerificationState(error = result.error)
            }
        }
    }
}
