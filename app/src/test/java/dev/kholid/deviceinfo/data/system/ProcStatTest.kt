package dev.kholid.deviceinfo.data.system

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProcStatTest {

    @Test
    fun `parses first cpu line into idle and total times`() {
        val text = """
            cpu  100 20 30 500 40 0 10 0 0 0
            cpu0 10 2 3 50 4 0 1 0 0 0
            intr 1234
        """.trimIndent()

        val times = parseCpuTimes(text)

        assertEquals(CpuTimes(idle = 540, total = 700), times)
    }

    @Test
    fun `returns null when cpu line is missing or malformed`() {
        assertNull(parseCpuTimes("intr 1234"))
        assertNull(parseCpuTimes("cpu 1 2 3"))
    }

    @Test
    fun `computes busy load from deltas`() {
        val load = cpuLoad(
            previous = CpuTimes(idle = 500, total = 1_000),
            current = CpuTimes(idle = 900, total = 2_000),
        )

        assertEquals(0.6f, load)
    }

    @Test
    fun `returns null when no time elapsed`() {
        val load = cpuLoad(
            previous = CpuTimes(idle = 500, total = 1_000),
            current = CpuTimes(idle = 500, total = 1_000),
        )

        assertNull(load)
    }
}
