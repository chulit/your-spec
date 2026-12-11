package dev.kholid.deviceinfo.domain.model

enum class WifiBand(val label: String) {
    BAND_2_4_GHZ("2.4 GHz"),
    BAND_5_GHZ("5 GHz"),
    BAND_6_GHZ("6 GHz"),
    UNKNOWN("Tidak diketahui"),
}

data class WifiNetwork(
    val ssid: String,
    val bssid: String,
    val frequencyMhz: Int,
    val channel: Int,
    val band: WifiBand,
    val rssiDbm: Int,
    val security: String,
)

data class GnssSatellite(
    val svid: Int,
    val constellation: String,
    val cn0DbHz: Float,
    val usedInFix: Boolean,
)

data class GnssInfo(
    val satellitesVisible: Int,
    val satellitesUsed: Int,
    val accuracyMeters: Metric<Float>,
    val ttffSeconds: Metric<Float>,
    val satellites: List<GnssSatellite>,
)
