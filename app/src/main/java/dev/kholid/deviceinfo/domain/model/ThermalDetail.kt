package dev.kholid.deviceinfo.domain.model

data class ThermalDetail(
    val status: Metric<ThermalStatus>,
    val headroom: Metric<Float>,
    val zones: List<ThermalZone>,
    val warningActive: Boolean,
)

data class ThermalZone(
    val name: String,
    val type: Metric<String>,
    val temperatureC: Metric<Float>,
)
