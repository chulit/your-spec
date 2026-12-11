package dev.kholid.deviceinfo.domain.model

enum class LogLevel(val code: String) {
    VERBOSE("V"),
    DEBUG("D"),
    INFO("I"),
    WARN("W"),
    ERROR("E"),
    FATAL("F"),
}

data class LogcatFilter(
    val minLevel: LogLevel = LogLevel.INFO,
    val tagQuery: String = "",
    val maxLines: Int = 200,
)

data class LogEntry(
    val timestamp: String,
    val pid: Int,
    val level: LogLevel,
    val tag: String,
    val message: String,
)

data class AppManifestInfo(
    val packageName: String,
    val appName: String,
    val versionName: String?,
    val activities: List<String>,
    val services: List<String>,
    val receivers: List<String>,
    val permissions: List<String>,
)

enum class ExportFormat(val extension: String, val mimeType: String) {
    JSON("json", "application/json"),
    CSV("csv", "text/csv"),
}

data class ExportDocument(
    val fileName: String,
    val mimeType: String,
    val content: String,
)
