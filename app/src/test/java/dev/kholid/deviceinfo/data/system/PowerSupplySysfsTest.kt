package dev.kholid.deviceinfo.data.system

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PowerSupplySysfsTest {
    @Test
    fun parsesMicroAmpHoursAndCycleCount() {
        val files = mapOf(
            "/sys/class/power_supply/battery/charge_full_design" to "5000000",
            "/sys/class/power_supply/battery/charge_full" to "4650000",
            "/sys/class/power_supply/battery/cycle_count" to "142",
            "/sys/class/power_supply/battery/current_now" to "-450000",
            "/sys/class/power_supply/battery/voltage_now" to "4120000",
            "/sys/class/power_supply/battery/temp" to "345",
        )

        val reading = parsePowerSupplySysfs(files::get)

        assertEquals(5000, reading.designCapacityMah)
        assertEquals(4650, reading.measuredCapacityMah)
        assertEquals(142, reading.cycleCount)
        assertEquals(-450000, reading.currentUa)
        assertEquals(4120, reading.voltageMv)
        assertEquals(34.5f, reading.temperatureC)
    }

    @Test
    fun returnsNullFieldsWhenSysfsUnavailable() {
        val reading = parsePowerSupplySysfs { null }

        assertNull(reading.designCapacityMah)
        assertNull(reading.measuredCapacityMah)
        assertNull(reading.cycleCount)
        assertNull(reading.currentUa)
        assertNull(reading.voltageMv)
        assertNull(reading.temperatureC)
    }

    @Test
    fun estimatesFullCapacityFromChargeCounter() {
        // 2.500.000 µAh sisa pada 50% -> kapasitas penuh 5000 mAh.
        assertEquals(5000, estimateFullCapacityMah(2_500_000, 50))
        assertEquals(5000, estimateFullCapacityMah(5_000_000, 100))
        assertNull(estimateFullCapacityMah(0, 50))
        assertNull(estimateFullCapacityMah(2_500_000, 0))
        assertNull(estimateFullCapacityMah(-1, 50))
    }
}
