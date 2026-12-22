package com.novavpn.core.common

import kotlinx.coroutines.flow.Flow

/** Emits whether the device currently has a validated internet connection. */
interface ConnectivityObserver {
    val isOnline: Flow<Boolean>
}
