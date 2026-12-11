package dev.kholid.deviceinfo.domain.model

enum class SensorCategory {
    MOTION,
    POSITION,
    ENVIRONMENT,
    OTHER,
}

data class SensorInfo(
    val name: String,
    val vendor: String,
    val type: Int,
    val typeName: String,
    val category: SensorCategory,
    val maxRange: Float,
    val resolution: Float,
    val powerMa: Float,
)

data class SensorReading(
    val type: Int,
    val values: List<Float>,
    val timestampNs: Long,
)
