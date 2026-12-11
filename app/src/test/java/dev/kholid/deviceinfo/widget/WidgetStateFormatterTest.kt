package dev.kholid.deviceinfo.widget

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import org.junit.Assert.assertEquals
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
}
