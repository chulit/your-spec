package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.GnssSatellite
import dev.kholid.deviceinfo.domain.model.WifiBand
import org.junit.Assert.assertEquals
import org.junit.Test

class WifiAndGnssMapperTest {
    @Test
    fun mapsWifiFrequencyToBandAndChannel() {
        assertEquals(WifiBand.BAND_2_4_GHZ, frequencyToBand(2437))
        assertEquals(6, frequencyToChannel(2437))

        assertEquals(WifiBand.BAND_5_GHZ, frequencyToBand(5180))
        assertEquals(36, frequencyToChannel(5180))

        assertEquals(WifiBand.BAND_6_GHZ, frequencyToBand(5955))
        assertEquals(1, frequencyToChannel(5955))
    }

    @Test
    fun mapsGnssSatellitesAndTtff() {
        val info = mapRawGnss(
            satellites = listOf(
                GnssSatellite(1, "GPS", 34.5f, true),
                GnssSatellite(2, "Galileo", 28.0f, true),
                GnssSatellite(3, "GLONASS", 15.0f, false),
            ),
            accuracyMeters = 4.2f,
            ttffMs = 2400,
        )

        assertEquals(3, info.satellitesVisible)
        assertEquals(2, info.satellitesUsed)
        assertEquals(4.2f, info.accuracyMeters.value)
        assertEquals(2.4f, info.ttffSeconds.value)
    }
}
