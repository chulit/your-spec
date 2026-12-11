package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.ThermalStatus
import dev.kholid.deviceinfo.domain.model.ThermalZone

const val THERMAL_WARNING_TEMP_C = 45.0f

fun normalizeThermalTempC(raw: Long?): Float? {
    if (raw == null || raw <= -100_000L) return null
    return when {
        kotlin.math.abs(raw) >= 1000L -> raw / 1000f
        kotlin.math.abs(raw) >= 150L -> raw / 10f
        else -> raw.toFloat()
    }
}

fun parseThermalZones(
    zoneDirPaths: List<String>,
    readFile: (String) -> String?,
): List<ThermalZone> = zoneDirPaths.sorted().map { dir ->
    val name = dir.substringAfterLast('/')
    val type = readFile("$dir/type")?.trim()?.takeIf { it.isNotEmpty() }
        ?.let { Metric.available(it) } ?: Metric.missing()
    val rawTemp = readFile("$dir/temp")?.trim()?.toLongOrNull()
    val tempC = normalizeThermalTempC(rawTemp)?.let { Metric.available(it) } ?: Metric.missing()
    ThermalZone(name = name, type = type, temperatureC = tempC)
}

fun isThermalWarningActive(
    status: ThermalStatus?,
    zones: List<ThermalZone>,
): Boolean {
    if (status != null && status.ordinal >= ThermalStatus.MODERATE.ordinal) return true
    return zones.any { (it.temperatureC.value ?: Float.MIN_VALUE) >= THERMAL_WARNING_TEMP_C }
}
