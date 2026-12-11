package dev.kholid.deviceinfo.data.system

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProcCpuInfoTest {

    private val fixture = """
        processor	: 0
        BogoMIPS	: 38.40
        Features	: fp asimd evtstrm aes pmull sha1
        CPU implementer	: 0x41
        CPU architecture: 8

        processor	: 1
        BogoMIPS	: 38.40
        Features	: fp asimd evtstrm aes pmull sha1
        CPU implementer	: 0x41
        CPU architecture: 8

        Hardware	: Google Tensor G3
    """.trimIndent()

    @Test
    fun `parses core count, hardware and features`() {
        val info = parseProcCpuInfo(fixture)

        assertEquals(2, info.coreCount)
        assertEquals("Google Tensor G3", info.hardware)
        assertEquals("8", info.architecture)
        assertEquals("38.40", info.bogomips)
        assertEquals(listOf("fp", "asimd", "evtstrm", "aes", "pmull", "sha1"), info.features)
    }

    @Test
    fun `returns nulls for empty text`() {
        val info = parseProcCpuInfo("")

        assertNull(info.coreCount)
        assertNull(info.hardware)
        assertNull(info.bogomips)
        assertEquals(emptyList<String>(), info.features)
    }
}
