package dev.kholid.deviceinfo.data.system

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CpuFreqTest {

    @Test
    fun `parses related cpu list`() {
        assertEquals(listOf(0, 1, 2, 3), parseRelatedCpus("0 1 2 3\n"))
        assertEquals(listOf(4, 5, 6), parseRelatedCpus("4-6"))
    }

    @Test
    fun `normalizes frequencies to kHz`() {
        assertEquals(1_800_000L, parseFrequencyKHz("1800000"))
        assertEquals(1_800_000L, parseFrequencyKHz("1800"))
        assertNull(parseFrequencyKHz("0"))
        assertNull(parseFrequencyKHz(null))
        assertNull(parseFrequencyKHz("n/a"))
    }
}
