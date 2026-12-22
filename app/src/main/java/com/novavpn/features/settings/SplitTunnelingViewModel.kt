package com.novavpn.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novavpn.core.common.AppError
import com.novavpn.core.common.Loadable
import com.novavpn.domain.models.InstalledApp
import com.novavpn.domain.models.SplitTunnelingMode
import com.novavpn.domain.models.selectedPackages
import com.novavpn.domain.repositories.InstalledAppsRepository
import com.novavpn.domain.repositories.PreferencesRepository
import com.novavpn.domain.usecases.ToggleSplitTunnelingAppUseCase
import com.novavpn.domain.usecases.UpdateSplitTunnelingModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SplitTunnelingUiState(
    val mode: SplitTunnelingMode = SplitTunnelingMode.OFF,
    val selectedPackages: Set<String> = emptySet(),
    val appsState: Loadable<List<InstalledApp>> = Loadable.Loading,
    val filteredApps: List<InstalledApp> = emptyList(),
    val query: String = "",
    val includedCount: Int = 0,
    val excludedCount: Int = 0,
)

@HiltViewModel
class SplitTunnelingViewModel @Inject constructor(
    preferencesRepository: PreferencesRepository,
    private val installedAppsRepository: InstalledAppsRepository,
    private val updateMode: UpdateSplitTunnelingModeUseCase,
    private val toggleApp: ToggleSplitTunnelingAppUseCase,
) : ViewModel() {

    private val apps = MutableStateFlow<Loadable<List<InstalledApp>>>(Loadable.Loading)
    private val query = MutableStateFlow("")

    val uiState: StateFlow<SplitTunnelingUiState> = combine(
        preferencesRepository.userPreferences,
        apps,
        query,
    ) { preferences, appsState, currentQuery ->
        val allApps = (appsState as? Loadable.Ready)?.value.orEmpty()
        SplitTunnelingUiState(
            mode = preferences.splitTunneling.mode,
            selectedPackages = preferences.splitTunneling.selectedPackages(),
            appsState = appsState,
            filteredApps = if (currentQuery.isBlank()) {
                allApps
            } else {
                allApps.filter {
                    it.label.contains(currentQuery, ignoreCase = true) ||
                        it.packageName.contains(currentQuery, ignoreCase = true)
                }
            },
            query = currentQuery,
            includedCount = preferences.splitTunneling.includedPackages.size,
            excludedCount = preferences.splitTunneling.excludedPackages.size,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SplitTunnelingUiState(),
    )

    init {
        loadApps()
    }

    fun loadApps() {
        viewModelScope.launch {
            apps.value = Loadable.Loading
            apps.value = runCatching { installedAppsRepository.getLaunchableApps() }
                .fold(
                    onSuccess = {
                        if (it.isEmpty()) Loadable.Empty else Loadable.Ready(it)
                    },
                    onFailure = { Loadable.Failed(AppError.UNKNOWN) },
                )
        }
    }

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onModeChange(mode: SplitTunnelingMode) {
        viewModelScope.launch { updateMode(mode) }
    }

    fun onToggleApp(packageName: String) {
        viewModelScope.launch { toggleApp(packageName) }
    }
}
