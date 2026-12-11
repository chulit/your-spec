package dev.kholid.deviceinfo.data.system

data class ProcMemInfoReading(
    val totalBytes: Long?,
    val availableBytes: Long?,
    val cachedBytes: Long?,
    val swapTotalBytes: Long?,
    val swapFreeBytes: Long?,
)

fun parseProcMemInfo(raw: String): ProcMemInfoReading? {
    if (raw.isBlank()) return null
    val map = mutableMapOf<String, Long>()
    raw.lineSequence().forEach { line ->
        val colon = line.indexOf(':')
        if (colon <= 0) return@forEach
        val key = line.substring(0, colon).trim()
        val valueToken = line.substring(colon + 1).trim().split(Regex("\\s+")).firstOrNull()
        val kb = valueToken?.toLongOrNull() ?: return@forEach
        map[key] = kb * 1024L
    }
    if (map.isEmpty()) return null
    return ProcMemInfoReading(
        totalBytes = map["MemTotal"],
        availableBytes = map["MemAvailable"] ?: map["MemFree"],
        cachedBytes = map["Cached"],
        swapTotalBytes = map["SwapTotal"],
        swapFreeBytes = map["SwapFree"],
    )
}
