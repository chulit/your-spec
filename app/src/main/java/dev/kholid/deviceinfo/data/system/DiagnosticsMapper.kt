package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import dev.kholid.deviceinfo.domain.model.ExportDocument
import dev.kholid.deviceinfo.domain.model.ExportFormat
import dev.kholid.deviceinfo.domain.model.LiveMetrics
import dev.kholid.deviceinfo.domain.model.LogEntry
import dev.kholid.deviceinfo.domain.model.LogLevel
import dev.kholid.deviceinfo.domain.model.LogcatFilter

private val LOGCAT_THREADTIME_REGEX = Regex(
    """^(\d{2}-\d{2}\s+\d{2}:\d{2}:\d{2}\.\d{3})\s+(\d+)\s+\d+\s+([VDIWEF])\s+([^:]+):\s*(.*)$""",
)

fun parseLogcatLines(raw: String, filter: LogcatFilter): List<LogEntry> {
    val query = filter.tagQuery.trim()
    return raw.lineSequence()
        .mapNotNull { line ->
            val match = LOGCAT_THREADTIME_REGEX.matchEntire(line.trim()) ?: return@mapNotNull null
            val level = LogLevel.entries.firstOrNull { it.code == match.groupValues[3] } ?: LogLevel.INFO
            LogEntry(
                timestamp = match.groupValues[1],
                pid = match.groupValues[2].toIntOrNull() ?: 0,
                level = level,
                tag = match.groupValues[4].trim(),
                message = match.groupValues[5],
            )
        }
        .filter { it.level.ordinal >= filter.minLevel.ordinal }
        .filter { query.isEmpty() || it.tag.contains(query, ignoreCase = true) }
        .take(filter.maxLines)
        .toList()
}

private fun escapeJson(value: String): String = buildString(value.length) {
    value.forEach { ch ->
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(ch)
        }
    }
}

private fun escapeCsv(value: String): String {
    val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n')
    val escaped = value.replace("\"", "\"\"")
    return if (needsQuotes) "\"$escaped\"" else escaped
}

fun buildExportDocument(
    format: ExportFormat,
    identity: DeviceIdentity,
    metrics: LiveMetrics,
): ExportDocument {
    val pairs = listOf(
        "model" to (identity.model.value ?: "unavailable"),
        "manufacturer" to (identity.manufacturer.value ?: "unavailable"),
        "soc" to (identity.soc.value ?: "unavailable"),
        "android_version" to (identity.androidVersion.value ?: "unavailable"),
        "security_patch" to (identity.securityPatch.value ?: "unavailable"),
        "cpu_load" to (metrics.cpuLoad.value?.toString() ?: "unavailable"),
        "memory_used" to (metrics.memoryUsed.value?.toString() ?: "unavailable"),
        "battery_level" to (metrics.batteryLevel.value?.toString() ?: "unavailable"),
        "battery_temp_c" to (metrics.batteryTemperatureC.value?.toString() ?: "unavailable"),
        "storage_used" to (metrics.storageUsed.value?.toString() ?: "unavailable"),
        "thermal_status" to (metrics.thermalStatus.value?.name ?: "unavailable"),
    )

    val content = when (format) {
        ExportFormat.JSON -> buildString {
            appendLine("{")
            pairs.forEachIndexed { idx, (k, v) ->
                val comma = if (idx < pairs.lastIndex) "," else ""
                appendLine("  \"${escapeJson(k)}\": \"${escapeJson(v)}\"$comma")
            }
            append("}")
        }
        ExportFormat.CSV -> buildString {
            appendLine("key,value")
            pairs.forEach { (k, v) ->
                appendLine("${escapeCsv(k)},${escapeCsv(v)}")
            }
        }.trimEnd()
    }
    return ExportDocument(
        fileName = "deviceinfo_snapshot.${format.extension}",
        mimeType = format.mimeType,
        content = content,
    )
}
