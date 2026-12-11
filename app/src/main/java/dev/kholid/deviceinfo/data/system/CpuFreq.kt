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

fun parseFrequencyKHz(text: String?): Long? {
    val value = text?.trim()?.toLongOrNull() ?: return null
    if (value <= 0L) return null
    return if (value < 100_000L) value * 1_000L else value
}
