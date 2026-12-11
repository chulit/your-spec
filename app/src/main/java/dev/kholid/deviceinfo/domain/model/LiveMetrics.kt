package dev.kholid.deviceinfo.domain.model

enum class ThermalStatus {
    NONE,
    LIGHT,
    MODERATE,
    SEVERE,
    CRITICAL,
    EMERGENCY,
    SHUTDOWN,
}

data class LiveMetrics(
    val cpuLoad: Metric<Float>,
    val memoryUsed: Metric<Float>,
    val batteryLevel: Metric<Float>,
    val batteryTemperatureC: Metric<Float>,
    val storageUsed: Metric<Float>,
    val thermalStatus: Metric<ThermalStatus>,
) {
    val isEmpty: Boolean
        get() = listOf<Metric<*>>(
            cpuLoad,
            memoryUsed,
            batteryLevel,
            batteryTemperatureC,
            storageUsed,
            thermalStatus,
        ).all { it.value == null }
}
