package com.novavpn.domain.repositories

import com.novavpn.core.common.Outcome
import com.novavpn.domain.models.DeviceInfo
import kotlinx.coroutines.flow.Flow

/**
 * Device-session boundary. The one-active-device policy must be enforced by the
 * backend in production; the current implementation only describes this device.
 */
interface DeviceRepository {
    suspend fun getThisDevice(): DeviceInfo
    val activeDevice: Flow<DeviceInfo?>
    suspend fun transferSessionToThisDevice(): Outcome<Unit>
}
