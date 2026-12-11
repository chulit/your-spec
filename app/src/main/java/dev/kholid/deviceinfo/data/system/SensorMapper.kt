package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.SensorCategory
import dev.kholid.deviceinfo.domain.model.SensorInfo

data class RawSensor(
    val name: String,
    val vendor: String,
    val type: Int,
    val stringType: String?,
    val maxRange: Float,
    val resolution: Float,
    val powerMa: Float,
)

fun mapRawSensor(raw: RawSensor): SensorInfo {
    val category = when (raw.type) {
        1, 4, 9, 10, 15, 16, 17, 18, 19, 20, 29, 30, 35 -> SensorCategory.MOTION
        2, 3, 8, 11, 14 -> SensorCategory.POSITION
        5, 6, 7, 12, 13 -> SensorCategory.ENVIRONMENT
        else -> SensorCategory.OTHER
    }
    val typeName = raw.stringType
        ?.substringAfterLast('.')
        ?.replace('_', ' ')
        ?.lowercase()
        ?.replaceFirstChar { it.uppercase() }
        ?: "Sensor #${raw.type}"
    return SensorInfo(
        name = raw.name.ifBlank { typeName },
        vendor = raw.vendor.ifBlank { "-" },
        type = raw.type,
        typeName = typeName,
        category = category,
        maxRange = raw.maxRange,
        resolution = raw.resolution,
        powerMa = raw.powerMa,
    )
}
