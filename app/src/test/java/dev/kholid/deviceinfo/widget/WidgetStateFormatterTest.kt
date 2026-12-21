package dev.kholid.deviceinfo.widget

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import org.junit.Assert.assertEquals
import dev.kholid.deviceinfo.domain.model.BatterySample
import org.junit.Assert.assertNull
import org.junit.Test

class WidgetStateFormatterTest {
    @Test
    fun formatsAvailableAndUnavailableMetricsSafely() {
        val full = formatWidgetSummary(FakeDeviceRepository.sampleLiveMetrics())
        assertEquals("Baterai: 82%", full.batteryText)
        assertEquals("RAM: 61%", full.ramText)
        assertEquals("Storage: 74%", full.storageText)
        assertEquals("Suhu: 38.5 °C", full.tempText)

        val empty = formatWidgetSummary(FakeDeviceRepository.emptyLiveMetrics())
        assertEquals("Baterai: —", empty.batteryText)
        assertEquals("RAM: —", empty.ramText)
        assertEquals("Storage: —", empty.storageText)
        assertEquals("Suhu: —", empty.tempText)
    }

    @Test
    fun formatsUptimeAndBytes() {
        assertEquals("uptime 9 jam 44 menit 15 detik", formatUptime(9 * 3_600_000L + 44 * 60_000L + 15_000L))
        assertEquals("uptime 2 hari 3 jam 4 menit", formatUptime(2 * 86_400_000L + 3 * 3_600_000L + 4 * 60_000L))
        assertEquals("29.00 MB", formatBytes(29L * 1024 * 1024))
        assertEquals("—", formatBytes(-1))
    }

    @Test
    fun estimatesRemainingOnlyWithEnoughHistory() {
        val now = 10 * 3_600_000L
        val samples = listOf(
            BatterySample(now - 2 * 3_600_000L, 90, 30f, 0),
            BatterySample(now, 80, 30f, 0),
        )
        // Turun 5%/jam, sisa 80% -> 16 jam.
        assertEquals("~16 jam 0 menit tersisa", estimateBatteryRemaining(samples, 80))
        assertNull(estimateBatteryRemaining(samples.take(1), 80))
        assertNull(
            estimateBatteryRemaining(
                listOf(BatterySample(now - 60_000L, 90, 30f, 0), BatterySample(now, 89, 30f, 0)),
                89,
            ),
        )
    }
}
