package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.GnssInfo
import dev.kholid.deviceinfo.domain.model.GnssSatellite
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.WifiBand

fun frequencyToBand(freqMhz: Int): WifiBand = when (freqMhz) {
    in 2400..2500 -> WifiBand.BAND_2_4_GHZ
    in 5000..5900 -> WifiBand.BAND_5_GHZ
    in 5925..7125 -> WifiBand.BAND_6_GHZ
    else -> WifiBand.UNKNOWN
}

fun frequencyToChannel(freqMhz: Int): Int = when {
    freqMhz == 2484 -> 14
    freqMhz in 2412..2472 -> (freqMhz - 2407) / 5
    freqMhz in 5160..5885 -> (freqMhz - 5000) / 5
    freqMhz in 5955..7115 -> (freqMhz - 5950) / 5
    else -> 0
}

fun constellationName(type: Int): String = when (type) {
    1 -> "GPS"
    2 -> "SBAS"
    3 -> "GLONASS"
    4 -> "QZSS"
    5 -> "BeiDou"
    6 -> "Galileo"
    7 -> "IRNSS"
    else -> "Lainnya"
}

fun mapRawGnss(
    satellites: List<GnssSatellite>,
    accuracyMeters: Float?,
    ttffMs: Int?,
): GnssInfo = GnssInfo(
    satellitesVisible = satellites.size,
    satellitesUsed = satellites.count { it.usedInFix },
    accuracyMeters = accuracyMeters?.takeIf { it > 0f }?.let { Metric.available(it) } ?: Metric.missing(),
    ttffSeconds = ttffMs?.takeIf { it > 0 }?.let { Metric.available(it / 1000f) } ?: Metric.missing(),
    satellites = satellites,
)
