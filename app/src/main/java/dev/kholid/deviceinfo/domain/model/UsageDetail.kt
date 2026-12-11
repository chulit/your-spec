package dev.kholid.deviceinfo.domain.model

enum class UsageTimeRange(val days: Int) {
    TODAY(1),
    SEVEN_DAYS(7),
    THIRTY_DAYS(30),
}

data class AppUsage(
    val packageName: String,
    val appName: String,
    val foregroundTimeMs: Long,
)

data class AppNetworkUsage(
    val packageName: String,
    val appName: String,
    val rxBytes: Long,
    val txBytes: Long,
) {
    val totalBytes: Long get() = rxBytes + txBytes
}
