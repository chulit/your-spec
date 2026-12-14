package dev.kholid.deviceinfo.domain.model

enum class BenchmarkCategory(val label: String) {
    CPU("CPU"),
    MEMORY("MEMORY"),
    DISK("DISK"),

    // Workload-nya loop trigonometri float di CPU, bukan render GPU;
    // label UI harus jujur soal itu (audit 2026-12-14).
    GPU("Komputasi float (CPU)"),
}

data class BenchmarkRequest(
    val categories: Set<BenchmarkCategory> = setOf(BenchmarkCategory.CPU, BenchmarkCategory.MEMORY),
    val repeatCount: Int = 1,
    val cooldownSeconds: Int = 0,
    val stressDurationSeconds: Int = 0,
)

data class BenchmarkTimelinePoint(
    val elapsedMs: Long,
    val temperatureC: Float?,
    val batteryLevel: Int?,
    val cpuLoad: Float?,
)

data class BenchmarkProgress(
    val phase: BenchmarkCategory,
    val progress: Float,
    val subProgress: Float,
    val interimScores: Map<BenchmarkCategory, Int>,
    val completed: Boolean = false,
    val cancelled: Boolean = false,
    val error: String? = null,
    val timeline: List<BenchmarkTimelinePoint> = emptyList(),
)

data class BenchmarkRun(
    val id: Long = 0L,
    val timestampMs: Long,
    val totalScore: Int,
    val categoryScores: Map<BenchmarkCategory, Int>,
    val durationMs: Long,
    val maxTempC: Float? = null,
    val timeline: List<BenchmarkTimelinePoint> = emptyList(),
)
