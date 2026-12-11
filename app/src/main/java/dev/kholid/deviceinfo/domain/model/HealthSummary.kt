package dev.kholid.deviceinfo.domain.model

import kotlin.math.roundToInt

enum class HealthArea {
    BATTERY,
    THERMAL,
    STORAGE,
    MEMORY,
}

data class HealthComponent(
    val area: HealthArea,
    val score: Metric<Int>,
)

data class HealthSummary(
    val overall: Metric<Int>,
    val components: List<HealthComponent>,
) {
    companion object {
        fun from(metrics: LiveMetrics): HealthSummary {
            val components = listOf(
                HealthComponent(HealthArea.BATTERY, metrics.batteryLevel.percentScore()),
                HealthComponent(HealthArea.THERMAL, metrics.thermalStatus.map { it.healthScore() }),
                HealthComponent(HealthArea.STORAGE, metrics.storageUsed.freePercentScore()),
                HealthComponent(HealthArea.MEMORY, metrics.memoryUsed.freePercentScore()),
            )
            val available = components.mapNotNull { it.score.value }
            val overall = if (available.isEmpty()) {
                Metric.missing()
            } else {
                Metric.available(available.average().roundToInt().coerceIn(0, 100))
            }
            return HealthSummary(overall = overall, components = components)
        }

        private fun ThermalStatus.healthScore(): Int = when (this) {
            ThermalStatus.NONE -> 100
            ThermalStatus.LIGHT -> 75
            ThermalStatus.MODERATE -> 50
            ThermalStatus.SEVERE -> 25
            ThermalStatus.CRITICAL -> 10
            ThermalStatus.EMERGENCY -> 5
            ThermalStatus.SHUTDOWN -> 0
        }

        private fun Metric<Float>.percentScore(): Metric<Int> =
            map { (it * 100).roundToInt().coerceIn(0, 100) }

        private fun Metric<Float>.freePercentScore(): Metric<Int> =
            map { ((1f - it) * 100).roundToInt().coerceIn(0, 100) }
    }
}
