package dev.kholid.deviceinfo.widget

import android.app.ActivityManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.StatFs
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import dev.kholid.deviceinfo.MainActivity
import dev.kholid.deviceinfo.domain.model.BatterySample
import java.util.Locale

internal const val WIDGET_DIM = 0xFF86C79A.toInt()
internal const val WIDGET_BRIGHT = 0xFFE7F9EC.toInt()

internal fun openAppPendingIntent(context: Context): PendingIntent =
    PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

/** Baris terminal: label hijau redup, nilai terang. */
internal fun terminalLine(text: String): CharSequence {
    val separator = text.indexOf(": ")
    if (separator < 0) return text
    return SpannableString(text).apply {
        setSpan(ForegroundColorSpan(WIDGET_DIM), 0, separator + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        setSpan(ForegroundColorSpan(WIDGET_BRIGHT), separator + 2, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
}

internal data class BatteryReading(
    val levelPercent: Int?,
    val temperatureC: Float?,
    val status: Int,
)

internal fun readBattery(context: Context): BatteryReading {
    val intent = runCatching {
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }.getOrNull()
    val level = intent?.let {
        val l = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val s = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (l >= 0 && s > 0) (l * 100 / s) else null
    }
    val tempC = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
        ?.takeIf { it > 0 }?.div(10f)
    val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        ?: BatteryManager.BATTERY_STATUS_UNKNOWN
    return BatteryReading(level, tempC, status)
}

internal fun readRamFraction(context: Context): Float? {
    val am = context.getSystemService(ActivityManager::class.java) ?: return null
    val info = ActivityManager.MemoryInfo()
    if (runCatching { am.getMemoryInfo(info) }.isFailure || info.totalMem <= 0) return null
    return ((info.totalMem - info.availMem).toFloat() / info.totalMem).coerceIn(0f, 1f)
}

internal fun readStorageFraction(context: Context): Float? = runCatching {
    val stats = StatFs(context.filesDir.absolutePath)
    if (stats.totalBytes > 0) {
        ((stats.totalBytes - stats.availableBytes).toFloat() / stats.totalBytes).coerceIn(0f, 1f)
    } else {
        null
    }
}.getOrNull()

internal fun socLabel(): String? {
    val model = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Build.SOC_MODEL.takeIf { it.isNotBlank() }
    } else {
        null
    }
    val manufacturer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Build.SOC_MANUFACTURER.takeIf { it.isNotBlank() }
    } else {
        null
    }
    return when {
        manufacturer != null && model != null -> "$manufacturer $model"
        model != null -> model
        else -> Build.HARDWARE.takeIf { it.isNotBlank() }
    }
}

fun formatUptime(elapsedMs: Long): String {
    val totalSeconds = (elapsedMs / 1000).coerceAtLeast(0)
    val days = totalSeconds / 86_400
    val hours = (totalSeconds % 86_400) / 3_600
    val minutes = (totalSeconds % 3_600) / 60
    val seconds = totalSeconds % 60
    return when {
        days > 0 -> "uptime ${days} hari ${hours} jam ${minutes} menit"
        hours > 0 -> "uptime ${hours} jam ${minutes} menit ${seconds} detik"
        else -> "uptime ${minutes} menit ${seconds} detik"
    }
}

fun formatBytes(bytes: Long): String {
    if (bytes < 0) return "—"
    val kb = 1024.0
    return when {
        bytes < kb -> "$bytes B"
        bytes < kb * kb -> String.format(Locale.US, "%.1f KB", bytes / kb)
        bytes < kb * kb * kb -> String.format(Locale.US, "%.2f MB", bytes / (kb * kb))
        else -> String.format(Locale.US, "%.2f GB", bytes / (kb * kb * kb))
    }
}

/**
 * Estimasi sisa waktu baterai dari histori tersimpan. Jujur: hanya bila
 * ada rentang >= 30 menit dengan penurunan >= 2% saat tidak mengisi.
 * Mengembalikan teks siap tampil atau null bila data tidak cukup.
 */
fun estimateBatteryRemaining(samples: List<BatterySample>, levelPercent: Int): String? {
    if (samples.size < 2) return null
    val sorted = samples.sortedBy { it.timestampMs }
    val last = sorted.last()
    // Ambil sampel tertua dalam 6 jam terakhir yang levelnya lebih tinggi.
    val windowStart = last.timestampMs - 6 * 3_600_000L
    val first = sorted.firstOrNull { it.timestampMs >= windowStart } ?: return null
    val spanMs = last.timestampMs - first.timestampMs
    val drop = first.levelPercent - last.levelPercent
    if (spanMs < 30 * 60_000L || drop < 2) return null
    val ratePerHour = drop.toDouble() / (spanMs / 3_600_000.0)
    if (ratePerHour <= 0) return null
    val remainingHours = levelPercent / ratePerHour
    val totalMinutes = (remainingHours * 60).toLong()
    val days = totalMinutes / (24 * 60)
    val hours = (totalMinutes % (24 * 60)) / 60
    val minutes = totalMinutes % 60
    return when {
        days > 0 -> "~$days hari $hours jam tersisa"
        hours > 0 -> "~$hours jam $minutes menit tersisa"
        else -> "~$minutes menit tersisa"
    }
}

fun batteryStatusText(status: Int): String = when (status) {
    BatteryManager.BATTERY_STATUS_CHARGING -> "Mengisi daya"
    BatteryManager.BATTERY_STATUS_FULL -> "Penuh"
    BatteryManager.BATTERY_STATUS_DISCHARGING -> "Menggunakan baterai"
    BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Tidak mengisi"
    else -> "Status tidak diketahui"
}
