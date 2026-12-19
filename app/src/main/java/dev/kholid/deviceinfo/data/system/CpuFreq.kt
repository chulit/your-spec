package dev.kholid.deviceinfo.data.system

data class CpuPolicyReading(
    val coreIds: List<Int>,
    val governor: String?,
    val minFreqKHz: Long?,
    val maxFreqKHz: Long?,
    val currentFreqKHz: Long?,
)

fun parseRelatedCpus(text: String?): List<Int> = text.orEmpty()
    .split(Regex("[\\s,]+"))
    .filter { it.isNotBlank() }
    .flatMap { token ->
        val range = Regex("^(\\d+)-(\\d+)$").find(token)
        if (range != null) {
            val start = range.groupValues[1].toInt()
            val end = range.groupValues[2].toInt()
            (start..end).toList()
        } else {
            listOfNotNull(token.toIntOrNull())
        }
    }
    .distinct()
    .sorted()

/**
 * Estimasi beban 0..1 dari posisi frekuensi saat ini di antara min dan max
 * tiap policy, ditimbang jumlah core. Dipakai hanya bila /proc/stat tidak
 * terbaca (ditolak SELinux di Android modern); bukan beban CPU sebenarnya.
 */
fun estimateLoadFromFreq(policies: List<CpuPolicyReading>): Float? {
    var weighted = 0.0
    var weight = 0
    policies.forEach { policy ->
        val current = policy.currentFreqKHz ?: return@forEach
        val min = policy.minFreqKHz ?: return@forEach
        val max = policy.maxFreqKHz ?: return@forEach
        if (max <= min) return@forEach
        val ratio = ((current - min).toDouble() / (max - min)).coerceIn(0.0, 1.0)
        val cores = policy.coreIds.size.coerceAtLeast(1)
        weighted += ratio * cores
        weight += cores
    }
    if (weight == 0) return null
    return (weighted / weight).toFloat().coerceIn(0f, 1f)
}

fun parseFrequencyKHz(text: String?): Long? {
    val value = text?.trim()?.toLongOrNull() ?: return null
    if (value <= 0L) return null
    return if (value < 100_000L) value * 1_000L else value
}
