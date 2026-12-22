package com.novavpn.domain.repositories

import com.novavpn.domain.models.InstalledApp

/** Lists launchable apps for split-tunneling selection. No hardware or user data is read. */
interface InstalledAppsRepository {
    suspend fun getLaunchableApps(): List<InstalledApp>
}
