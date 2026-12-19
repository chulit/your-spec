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
    /** True bila cpuLoad estimasi dari frekuensi, bukan /proc/stat asli. */
    val cpuLoadEstimated: Boolean = false,
) {
    val isEmpty: Boolean
        get() = listOf<Metric<*>>(
            cpuLoad,
            memoryUsed,
            batteryLevel,
            batteryTemperatureC,
            storageUsed,
            thermalStatus,
        ).allUnavailable()
}
