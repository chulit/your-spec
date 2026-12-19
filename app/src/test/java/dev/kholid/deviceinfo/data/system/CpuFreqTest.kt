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
    fun `estimates load from frequency position weighted by cores`() {
        val policies = listOf(
            CpuPolicyReading(
                coreIds = listOf(0, 1, 2, 3),
                governor = null,
                minFreqKHz = 500_000L,
                maxFreqKHz = 2_500_000L,
                currentFreqKHz = 500_000L,
            ),
            CpuPolicyReading(
                coreIds = listOf(4, 5, 6, 7),
                governor = null,
                minFreqKHz = 1_000_000L,
                maxFreqKHz = 3_000_000L,
                currentFreqKHz = 3_000_000L,
            ),
        )
        assertEquals(0.5f, estimateLoadFromFreq(policies)!!, 0.001f)
        assertNull(estimateLoadFromFreq(emptyList()))
        assertNull(
            estimateLoadFromFreq(
                listOf(policies.first().copy(currentFreqKHz = null)),
            ),
        )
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
