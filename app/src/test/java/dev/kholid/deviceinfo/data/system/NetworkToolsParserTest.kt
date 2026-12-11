package dev.kholid.deviceinfo.data.system

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NetworkToolsParserTest {
    @Test
    fun parsesArpTableAndResolvesOuiVendor() {
        val raw = """
            IP address       HW type     Flags       HW address            Mask     Device
            192.168.1.1      0x1         0x2         50:c7:bf:11:22:33     *        wlan0
            192.168.1.5      0x1         0x0         00:00:00:00:00:00     *        wlan0
        """.trimIndent()

        val entries = parseProcNetArp(raw)
        assertEquals(1, entries.size)
        assertEquals("192.168.1.1", entries[0].first)
        assertEquals("TP-Link", lookupOuiVendor(entries[0].second))
    }

    @Test
    fun sanitizesHostAndParsesPingLatency() {
        assertEquals("1.1.1.1", sanitizeHost(" 1.1.1.1 "))
        assertNull(sanitizeHost("1.1.1.1; rm -rf /"))
        assertEquals(14L, parsePingLatencyMs("64 bytes from 1.1.1.1: icmp_seq=1 ttl=57 time=14.6 ms"))
    }
}
