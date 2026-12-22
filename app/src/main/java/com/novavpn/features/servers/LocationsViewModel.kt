package com.novavpn.features.servers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novavpn.core.common.ConnectivityObserver
import com.novavpn.core.common.Loadable
import com.novavpn.core.common.Outcome
import com.novavpn.domain.models.Entitlement
import com.novavpn.domain.models.EntitlementSource
import com.novavpn.domain.models.PlanTier
import com.novavpn.domain.models.ServerCatalog
import com.novavpn.domain.models.ServerLocation
import com.novavpn.domain.repositories.BillingRepository
import com.novavpn.domain.repositories.VpnProvider
import com.novavpn.domain.usecases.AutoSelectServerUseCase
import com.novavpn.domain.usecases.FilterServersUseCase
import com.novavpn.domain.usecases.isEligibleFor
import com.novavpn.vpn.manager.VpnConnectionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LocationsUiState(
    val catalogState: Loadable<ServerCatalog> = Loadable.Loading,
    val servers: List<ServerLocation> = emptyList(),
    val query: String = "",
    val selectedServerId: String? = null,
    val tier: PlanTier = PlanTier.FREE,
    val isProviderConfigured: Boolean = false,
    val isOnline: Boolean = true,
    val hasEligibleAvailableServer: Boolean = false,
)

@HiltViewModel
class LocationsViewModel @Inject constructor(
    private val provider: VpnProvider,
    private val connectionManager: VpnConnectionManager,
    billingRepository: BillingRepository,
    private val filterServers: FilterServersUseCase,
    private val autoSelectServer: AutoSelectServerUseCase,
    connectivityObserver: ConnectivityObserver,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val catalog = MutableStateFlow<Loadable<ServerCatalog>>(Loadable.Loading)

    private val isOnline = connectivityObserver.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    private val entitlement = billingRepository.entitlement
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            Entitlement(PlanTier.FREE, EntitlementSource.NONE, expiresAt = null, isVerified = true),
        )

    val uiState: StateFlow<LocationsUiState> = combine(
        catalog,
        query,
        connectionManager.selectedServer,
        entitlement,
        isOnline,
    ) { catalogState, currentQuery, selected, currentEntitlement, online ->
        val allServers = (catalogState as? Loadable.Ready)?.value?.servers.orEmpty()
        val filtered = filterServers(allServers, currentQuery)
        LocationsUiState(
            catalogState = catalogState,
            servers = filtered,
            query = currentQuery,
            selectedServerId = selected?.id,
            tier = currentEntitlement.tier,
            isProviderConfigured = provider.isConfigured,
            isOnline = online,
            hasEligibleAvailableServer = allServers.any { it.isAvailable && it.isEligibleFor(currentEntitlement.tier) },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LocationsUiState(),
    )

    init {
        loadCatalog()
    }

    fun loadCatalog() {
        viewModelScope.launch {
            catalog.value = Loadable.Loading
            catalog.value = when (val result = provider.fetchServerCatalog()) {
                is Outcome.Success ->
                    if (result.value.servers.isEmpty()) Loadable.Empty else Loadable.Ready(result.value)
                is Outcome.Failure -> Loadable.Failed(result.error)
            }
        }
    }

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun selectServer(server: ServerLocation) {
        connectionManager.selectServer(server)
    }

    fun autoSelectServer() {
        val servers = (catalog.value as? Loadable.Ready)?.value?.servers.orEmpty()
        autoSelectServer(servers, entitlement.value.tier)?.let(connectionManager::selectServer)
    }
}
