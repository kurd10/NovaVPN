package com.novavpn.domain.models

/** A launchable app shown in the split-tunneling picker. */
data class InstalledApp(
    val packageName: String,
    val label: String,
)
