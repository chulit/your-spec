package dev.kholid.deviceinfo.data.system

data class GpuSysfsReading(
    val currentFreqHz: Long?,
    val minFreqHz: Long?,
    val maxFreqHz: Long?,
    val utilization: Float?,
)

/** Frequency files (kgsl `gpuclk`, Mali `clock`) report Hertz. */
fun parseFrequencyHz(text: String?): Long? {
    val value = text?.trim()?.toLongOrNull() ?: return null
    if (value <= 0L) return null
    return value
}

/** `gpu_busy_percentage` reports 0..100. */
fun parseBusyPercentage(text: String?): Float? {
    val value = text?.trim()?.toFloatOrNull() ?: return null
    if (value < 0f || value > 100f) return null
    return value / 100f
}

private val freqPaths = listOf(
    "/sys/class/kgsl/kgsl-3d0/gpuclk",
    "/sys/class/misc/mali0/device/clock",
)

/**
 * Reads GPU frequency/utilization from sysfs. Tries Adreno (kgsl) paths first,
 * then Mali. Returns null when nothing readable was found; every field stays
 * individually nullable so a partial read still surfaces what exists.
 */
fun readGpuSysfs(readFile: (String) -> String?): GpuSysfsReading? {
    val current = freqPaths.firstNotNullOfOrNull { parseFrequencyHz(readFile(it)) }
    val min = parseFrequencyHz(readFile("/sys/class/kgsl/kgsl-3d0/min_gpuclk"))
    val max = parseFrequencyHz(readFile("/sys/class/kgsl/kgsl-3d0/max_gpuclk"))
    val utilization = parseBusyPercentage(
        readFile("/sys/class/kgsl/kgsl-3d0/gpu_busy_percentage"),
    )
    if (current == null && min == null && max == null && utilization == null) return null
    return GpuSysfsReading(
        currentFreqHz = current,
        minFreqHz = min,
        maxFreqHz = max,
        utilization = utilization,
    )
}
