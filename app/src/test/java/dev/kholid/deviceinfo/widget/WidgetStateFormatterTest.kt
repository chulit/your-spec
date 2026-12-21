package dev.kholid.deviceinfo.widget

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetStateFormatterTest {
    @Test
    fun formatsAvailableAndUnavailableMetricsSafely() {
        val full = formatWidgetSummary(FakeDeviceRepository.sampleLiveMetrics())
        assertEquals("82%", full.batteryValue)
        assertEquals("61%", full.ramValue)
        assertEquals("74%", full.storageValue)
        assertEquals("37%", full.cpuValue)
        assertTrue(full.cpuAvailable)
        assertEquals("38.5 °C", full.tempValue)

        val empty = formatWidgetSummary(FakeDeviceRepository.emptyLiveMetrics())
        assertEquals("—", empty.batteryValue)
        assertEquals("—", empty.ramValue)
        assertEquals("—", empty.storageValue)
        assertEquals("—", empty.cpuValue)
        assertFalse(empty.cpuAvailable)
        assertEquals("—", empty.tempValue)
        assertEquals("░".repeat(20), empty.batteryBar)
        assertEquals("░".repeat(20), empty.cpuBar)
    }

    @Test
    fun blockBarFillsFromFractionWithTruncation() {
        // Sama seperti BlockBar di aplikasi: terisi = potong(fraksi * 20).
        assertEquals("▓".repeat(16) + "░".repeat(4), widgetBlockBar(0.82f))
        assertEquals("▓".repeat(12) + "░".repeat(8), widgetBlockBar(0.61f))
        assertEquals("▓".repeat(14) + "░".repeat(6), widgetBlockBar(0.74f))
        assertEquals("▓".repeat(7) + "░".repeat(13), widgetBlockBar(0.37f))
        assertEquals("░".repeat(20), widgetBlockBar(0f))
        assertEquals("▓".repeat(20), widgetBlockBar(1f))
        assertEquals("░".repeat(20), widgetBlockBar(null))
        // Di luar rentang dijepit, tidak meledak.
        assertEquals("▓".repeat(20), widgetBlockBar(1.5f))
        assertEquals("░".repeat(20), widgetBlockBar(-0.5f))
    }

    @Test
    fun summaryBarsMatchMetricFractions() {
        val full = formatWidgetSummary(FakeDeviceRepository.sampleLiveMetrics())
        assertEquals(widgetBlockBar(0.82f), full.batteryBar)
        assertEquals(widgetBlockBar(0.61f), full.ramBar)
        assertEquals(widgetBlockBar(0.74f), full.storageBar)
        assertEquals(widgetBlockBar(0.37f), full.cpuBar)
    }
}
