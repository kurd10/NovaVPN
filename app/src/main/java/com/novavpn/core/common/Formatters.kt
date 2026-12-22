package com.novavpn.core.common

import java.time.Duration
import java.util.Locale

/** Formats a session duration as HH:MM:SS using fixed Latin digits. */
fun Duration.toClockString(): String {
    val totalSeconds = seconds.coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

private val byteUnits = listOf("B", "KB", "MB", "GB", "TB")

/**
 * Formats a byte count for display. Null means "not supplied by the engine"
 * and is returned as null so callers can show an "unavailable" label instead
 * of inventing a value.
 */
fun formatBytes(bytes: Long?): String? {
    if (bytes == null) return null
    var value = bytes.coerceAtLeast(0).toDouble()
    var unitIndex = 0
    while (value >= 1024 && unitIndex < byteUnits.lastIndex) {
        value /= 1024
        unitIndex++
    }
    val pattern = if (unitIndex == 0) "%.0f %s" else "%.1f %s"
    return String.format(Locale.US, pattern, value, byteUnits[unitIndex])
}

fun formatSpeed(bytesPerSecond: Long?): String? = formatBytes(bytesPerSecond)?.let { "$it/s" }
