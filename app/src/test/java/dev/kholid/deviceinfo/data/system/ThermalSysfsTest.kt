package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.ThermalStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThermalSysfsTest {
    @Test
    fun parsesThermalZonesAndMarksMissingAsUnavailable() {
        val files = mapOf(
            "/sys/class/thermal/thermal_zone0/type" to "cpu-0-0",
            "/sys/class/thermal/thermal_zone0/temp" to "42300",
            "/sys/class/thermal/thermal_zone1/type" to "gpu-0",
        )

        val zones = parseThermalZones(
            listOf("/sys/class/thermal/thermal_zone0", "/sys/class/thermal/thermal_zone1"),
            files::get,
        )

        assertEquals(2, zones.size)
        assertEquals("cpu-0-0", zones[0].type.value)
        assertEquals(42.3f, zones[0].temperatureC.value)
        assertEquals("gpu-0", zones[1].type.value)
        assertEquals(DataStatus.Unavailable, zones[1].temperatureC.status)
    }

    @Test
    fun triggersWarningOnModerateStatusOrHighZoneTemp() {
        val coolZones = parseThermalZones(
            listOf("/sys/class/thermal/thermal_zone0"),
            mapOf("/sys/class/thermal/thermal_zone0/temp" to "36000")::get,
        )
        assertFalse(isThermalWarningActive(ThermalStatus.NONE, coolZones))
        assertFalse(isThermalWarningActive(ThermalStatus.LIGHT, coolZones))
        assertTrue(isThermalWarningActive(ThermalStatus.MODERATE, coolZones))

        val hotZones = parseThermalZones(
            listOf("/sys/class/thermal/thermal_zone0"),
            mapOf("/sys/class/thermal/thermal_zone0/temp" to "48500")::get,
        )
        assertTrue(isThermalWarningActive(ThermalStatus.NONE, hotZones))
    }
}
