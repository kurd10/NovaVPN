package com.novavpn.data.device

import android.os.Build
import com.novavpn.core.common.AppError
import com.novavpn.core.common.Outcome
import com.novavpn.domain.models.DeviceInfo
import com.novavpn.domain.repositories.DeviceRepository
import com.novavpn.domain.repositories.PreferencesRepository
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Reports real local device metadata using an app-generated identifier (no
 * hardware identifiers). The one-active-device policy needs the backend, so no
 * active device is claimed and transfer is unavailable.
 */
@Singleton
class LocalDeviceRepository @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) : DeviceRepository {

    private val deviceName: String =
        listOf(Build.MANUFACTURER, Build.MODEL).filter { it.isNotBlank() }.joinToString(" ").trim()

    override suspend fun getThisDevice(): DeviceInfo = DeviceInfo(
        id = preferencesRepository.getOrCreateDeviceId(),
        displayName = deviceName.ifBlank { "Android device" },
        isThisDevice = true,
        lastSeen = Instant.now(),
    )

    /** Backend-owned; nothing is claimed until it exists. */
    override val activeDevice: Flow<DeviceInfo?> = flowOf(null)

    override suspend fun transferSessionToThisDevice(): Outcome<Unit> =
        Outcome.Failure(AppError.BACKEND_UNAVAILABLE, "Device transfer requires the backend service")
}
