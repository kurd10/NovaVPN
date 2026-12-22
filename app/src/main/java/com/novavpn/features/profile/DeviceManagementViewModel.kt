package com.novavpn.features.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novavpn.core.common.AppError
import com.novavpn.core.common.Loadable
import com.novavpn.domain.models.DeviceInfo
import com.novavpn.domain.repositories.DeviceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class DeviceManagementViewModel @Inject constructor(
    private val deviceRepository: DeviceRepository,
) : ViewModel() {

    private val device = MutableStateFlow<Loadable<DeviceInfo>>(Loadable.Loading)
    val uiState: StateFlow<Loadable<DeviceInfo>> = device.asStateFlow()

    init {
        viewModelScope.launch {
            device.value = runCatching { deviceRepository.getThisDevice() }
                .fold(
                    onSuccess = { Loadable.Ready(it) },
                    onFailure = { Loadable.Failed(AppError.UNKNOWN) },
                )
        }
    }
}
