package com.novavpn.core.common

import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormattersTest {

    @Test
    fun `duration formats as clock string`() {
        assertEquals("00:00:00", Duration.ofSeconds(0).toClockString())
        assertEquals("01:01:01", Duration.ofSeconds(3661).toClockString())
        assertEquals("25:00:00", Duration.ofHours(25).toClockString())
    }

    @Test
    fun `negative duration is clamped to zero`() {
        assertEquals("00:00:00", Duration.ofSeconds(-5).toClockString())
    }

    @Test
    fun `bytes format with binary units`() {
        assertEquals("512 B", formatBytes(512))
        assertEquals("1.0 KB", formatBytes(1024))
        assertEquals("1.5 MB", formatBytes(1024L * 1024 + 512 * 1024))
    }

    @Test
    fun `null statistics stay null instead of being invented`() {
        assertNull(formatBytes(null))
        assertNull(formatSpeed(null))
    }

    @Test
    fun `speed appends per second suffix`() {
        assertEquals("2.0 KB/s", formatSpeed(2048))
    }
}
