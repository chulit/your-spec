package dev.kholid.deviceinfo.data.local

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList

data class ErrorLogEntry(
    val timestampMs: Long,
    val tag: String,
    val message: String,
    val detail: String,
)

object AppErrorLog {
    private const val MAX_ENTRIES = 50
    private val entries = CopyOnWriteArrayList<ErrorLogEntry>()

    fun record(tag: String, message: String, error: Throwable? = null, extra: String = "") {
        val detail = buildString {
            if (extra.isNotBlank()) appendLine(extra)
            if (error != null) append(error.stackTraceToString())
        }.trim()
        entries.add(ErrorLogEntry(System.currentTimeMillis(), tag, message, detail))
        while (entries.size > MAX_ENTRIES) {
            entries.removeAt(0)
        }
    }

    fun formatAll(appVersion: String): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        if (entries.isEmpty()) return "YourSpec $appVersion — tidak ada error tercatat."
        return buildString {
            appendLine("YourSpec $appVersion Error Log")
            appendLine("================================")
            entries.reversed().forEach { e ->
                appendLine("[${fmt.format(Date(e.timestampMs))}] ${e.tag}: ${e.message}")
                if (e.detail.isNotBlank()) {
                    appendLine(e.detail)
                }
                appendLine("--------------------------------")
            }
        }
    }
}
