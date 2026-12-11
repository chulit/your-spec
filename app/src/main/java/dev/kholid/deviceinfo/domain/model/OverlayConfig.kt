package dev.kholid.deviceinfo.domain.model

import java.util.Locale

enum class OverlayMetric(val label: String) {
    CPU("CPU"),
    GPU("GPU"),
    RAM("RAM"),
    TEMP("Suhu"),
    NETWORK("Jaringan"),
}

data class OverlayState(
    val enabled: Boolean = false,
    val selectedMetrics: Set<OverlayMetric> = setOf(OverlayMetric.CPU, OverlayMetric.RAM, OverlayMetric.TEMP),
    val xOffsetPx: Int = 24,
    val yOffsetPx: Int = 120,
    val screenOn: Boolean = true,
) {
    val shouldSample: Boolean get() = enabled && screenOn
}

fun formatOverlaySummary(
    selected: Set<OverlayMetric>,
    live: LiveMetrics,
): String {
    val parts = buildList {
        if (OverlayMetric.CPU in selected) {
            val v = live.cpuLoad.value?.let { "${(it * 100).toInt()}%" } ?: "-"
            add("CPU $v")
        }
        if (OverlayMetric.GPU in selected) {
            add("GPU -")
        }
        if (OverlayMetric.RAM in selected) {
            val v = live.memoryUsed.value?.let { "${(it * 100).toInt()}%" } ?: "-"
            add("RAM $v")
        }
        if (OverlayMetric.TEMP in selected) {
            val v = live.batteryTemperatureC.value?.let { String.format(Locale.US, "%.1f°C", it) } ?: "-"
            add("T $v")
        }
        if (OverlayMetric.NETWORK in selected) {
            add("NET")
        }
    }
    return parts.joinToString(" · ").ifEmpty { "DeviceInfo" }
}
