package dev.kholid.deviceinfo.data.system

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GpuSysfsTest {

    @Test
    fun `parses frequency in hertz`() {
        assertEquals(800_000_000L, parseFrequencyHz("800000000"))
        assertEquals(800_000_000L, parseFrequencyHz(" 800000000\n"))
        assertNull(parseFrequencyHz("0"))
        assertNull(parseFrequencyHz("-1"))
        assertNull(parseFrequencyHz(null))
        assertNull(parseFrequencyHz("n/a"))
    }

    @Test
    fun `parses busy percentage as fraction`() {
        assertEquals(0.42f, parseBusyPercentage("42"))
        assertEquals(1f, parseBusyPercentage("100"))
        assertEquals(0f, parseBusyPercentage("0"))
        assertNull(parseBusyPercentage("101"))
        assertNull(parseBusyPercentage("-1"))
        assertNull(parseBusyPercentage(null))
        assertNull(parseBusyPercentage("n/a"))
    }

    @Test
    fun `reads adreno sysfs files`() {
        val files = mapOf(
            "/sys/class/kgsl/kgsl-3d0/gpuclk" to "800000000",
            "/sys/class/kgsl/kgsl-3d0/min_gpuclk" to "300000000",
            "/sys/class/kgsl/kgsl-3d0/max_gpuclk" to "1000000000",
            "/sys/class/kgsl/kgsl-3d0/gpu_busy_percentage" to "42",
        )

        val reading = readGpuSysfs { files[it] }

        assertEquals(
            GpuSysfsReading(
                currentFreqHz = 800_000_000L,
                minFreqHz = 300_000_000L,
                maxFreqHz = 1_000_000_000L,
                utilization = 0.42f,
            ),
            reading,
        )
    }

    @Test
    fun `falls back to mali clock when kgsl is absent`() {
        val files = mapOf(
            "/sys/class/misc/mali0/device/clock" to "700000000",
        )

        val reading = readGpuSysfs { files[it] }

        assertEquals(
            GpuSysfsReading(
                currentFreqHz = 700_000_000L,
                minFreqHz = null,
                maxFreqHz = null,
                utilization = null,
            ),
            reading,
        )
    }

    @Test
    fun `returns null when no gpu sysfs file exists`() {
        assertNull(readGpuSysfs { null })
        assertNull(readGpuSysfs { "n/a" })
    }
}
