package dev.kholid.deviceinfo.domain.model

data class MemoryDetail(
    val totalBytes: Metric<Long>,
    val availableBytes: Metric<Long>,
    val usedBytes: Metric<Long>,
    val cachedBytes: Metric<Long>,
    val swapTotalBytes: Metric<Long>,
    val swapFreeBytes: Metric<Long>,
    val lowMemory: Metric<Boolean>,
    val topProcesses: List<ProcessMemory>,
)

data class ProcessMemory(
    val pid: Int,
    val name: String,
    val rssBytes: Long,
)
