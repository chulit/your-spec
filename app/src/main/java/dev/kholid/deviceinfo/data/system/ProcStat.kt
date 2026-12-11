package dev.kholid.deviceinfo.data.system

data class CpuTimes(
    val idle: Long,
    val total: Long,
)

fun parseCpuTimes(text: String): CpuTimes? {
    val line = text.lineSequence().firstOrNull { it.startsWith("cpu ") } ?: return null
    val parts = line.trim()
        .split(Regex("\\s+"))
        .drop(1)
        .mapNotNull { it.toLongOrNull() }
    if (parts.size < 4) return null

    val idle = parts[3] + (parts.getOrNull(4) ?: 0L)
    return CpuTimes(idle = idle, total = parts.sum())
}

fun parsePerCoreCpuTimes(text: String): Map<Int, CpuTimes> {
    val result = mutableMapOf<Int, CpuTimes>()
    text.lineSequence().forEach { line ->
        val trimmed = line.trim()
        if (!trimmed.startsWith("cpu") || trimmed.startsWith("cpu ")) return@forEach
        val parts = trimmed.split(Regex("\\s+"))
        val coreId = parts.firstOrNull()?.removePrefix("cpu")?.toIntOrNull() ?: return@forEach
        val values = parts.drop(1).mapNotNull { it.toLongOrNull() }
        if (values.size < 4) return@forEach
        result[coreId] = CpuTimes(
            idle = values[3] + (values.getOrNull(4) ?: 0L),
            total = values.sum(),
        )
    }
    return result
}

fun cpuLoad(previous: CpuTimes, current: CpuTimes): Float? {
    val totalDelta = current.total - previous.total
    val idleDelta = current.idle - previous.idle
    if (totalDelta <= 0L) return null
    return ((totalDelta - idleDelta).toFloat() / totalDelta).coerceIn(0f, 1f)
}
