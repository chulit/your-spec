package dev.kholid.deviceinfo.domain.model

data class BatteryDetail(
    val levelPercent: Metric<Int>,
    val temperatureC: Metric<Float>,
    val voltageMv: Metric<Int>,
    val currentUa: Metric<Int>,
    val status: Metric<String>,
    val health: Metric<String>,
    val technology: Metric<String>,
    val designCapacityMah: Metric<Int>,
    val measuredCapacityMah: Metric<Int>,
    val cycleCount: Metric<Int>,
)

data class BatterySample(
    val timestampMs: Long,
    val levelPercent: Int,
    val temperatureC: Float,
    val currentUa: Int,
)

enum class BatteryTimeRange(val durationMs: Long) {
    ONE_HOUR(60L * 60L * 1000L),
    TWENTY_FOUR_HOURS(24L * 60L * 60L * 1000L),
    SEVEN_DAYS(7L * 24L * 60L * 60L * 1000L),
}
