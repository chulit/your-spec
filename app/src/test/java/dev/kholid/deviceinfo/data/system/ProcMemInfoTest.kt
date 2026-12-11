package dev.kholid.deviceinfo.data.system

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProcMemInfoTest {
    @Test
    fun parsesStandardProcMemInfoInBytes() {
        val raw = """
            MemTotal:       11738112 kB
            MemFree:          452120 kB
            MemAvailable:    5120000 kB
            Buffers:          120000 kB
            Cached:          3456000 kB
            SwapTotal:       4194304 kB
            SwapFree:        2097152 kB
        """.trimIndent()

        val parsed = parseProcMemInfo(raw)

        assertEquals(11738112L * 1024L, parsed?.totalBytes)
        assertEquals(5120000L * 1024L, parsed?.availableBytes)
        assertEquals(3456000L * 1024L, parsed?.cachedBytes)
        assertEquals(4194304L * 1024L, parsed?.swapTotalBytes)
        assertEquals(2097152L * 1024L, parsed?.swapFreeBytes)
    }

    @Test
    fun returnsNullForBlankInput() {
        assertNull(parseProcMemInfo(""))
        assertNull(parseProcMemInfo("   \n  "))
    }
}
