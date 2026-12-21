package dev.kholid.deviceinfo.widget

import android.app.ActivityManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.StatFs
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.widget.RemoteViews
import dev.kholid.deviceinfo.MainActivity
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.LiveMetrics
import dev.kholid.deviceinfo.domain.model.Metric
import java.util.Locale

data class WidgetDisplayModel(
    val batteryText: String,
    val ramText: String,
    val storageText: String,
    val tempText: String,
)

fun formatWidgetSummary(metrics: LiveMetrics): WidgetDisplayModel {
    val bat = metrics.batteryLevel.value?.let { "${(it * 100).toInt()}%" } ?: "—"
    val ram = metrics.memoryUsed.value?.let { "${(it * 100).toInt()}%" } ?: "—"
    val storage = metrics.storageUsed.value?.let { "${(it * 100).toInt()}%" } ?: "—"
    val temp = metrics.batteryTemperatureC.value?.let { String.format(Locale.US, "%.1f °C", it) } ?: "—"
    return WidgetDisplayModel(
        batteryText = "Baterai: $bat",
        ramText = "RAM: $ram",
        storageText = "Storage: $storage",
        tempText = "Suhu: $temp",
    )
}

// Baris widget gaya Terminal Pro: label hijau redup, nilai terang.
// Teks model berbentuk "Label: nilai"; tanpa pemisah, seluruhnya terang.
private fun terminalLine(text: String): CharSequence {
    val separator = text.indexOf(": ")
    if (separator < 0) return text
    return SpannableString(text).apply {
        setSpan(
            ForegroundColorSpan(0xFF86C79A.toInt()),
            0,
            separator + 1,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
        setSpan(
            ForegroundColorSpan(0xFFE7F9EC.toInt()),
            separator + 2,
            text.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
    }
}

class DeviceSummaryWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val model = formatWidgetSummary(readCurrentMetrics(context))
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_device_summary).apply {
                setTextViewText(R.id.widget_battery, terminalLine(model.batteryText))
                setTextViewText(R.id.widget_ram, terminalLine(model.ramText))
                setTextViewText(R.id.widget_storage, terminalLine(model.storageText))
                setTextViewText(R.id.widget_temp, terminalLine(model.tempText))
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    private fun readCurrentMetrics(context: Context): LiveMetrics {
        val batIntent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val level = batIntent?.let {
            val l = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val s = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (l >= 0 && s > 0) l.toFloat() / s else null
        }
        val tempC = batIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
            ?.takeIf { it > 0 }?.div(10f)

        val am = context.getSystemService(ActivityManager::class.java)
        val memInfo = ActivityManager.MemoryInfo()
        val ramFrac = if (am != null && runCatching { am.getMemoryInfo(memInfo) }.isSuccess && memInfo.totalMem > 0) {
            ((memInfo.totalMem - memInfo.availMem).toFloat() / memInfo.totalMem).coerceIn(0f, 1f)
        } else {
            null
        }

        val storageFrac = runCatching {
            val stats = StatFs(context.filesDir.absolutePath)
            if (stats.totalBytes > 0) {
                ((stats.totalBytes - stats.availableBytes).toFloat() / stats.totalBytes).coerceIn(0f, 1f)
            } else {
                null
            }
        }.getOrNull()

        return LiveMetrics(
            cpuLoad = Metric.missing(),
            memoryUsed = ramFrac?.let { Metric.available(it) } ?: Metric.missing(),
            batteryLevel = level?.let { Metric.available(it) } ?: Metric.missing(),
            batteryTemperatureC = tempC?.let { Metric.available(it) } ?: Metric.missing(),
            storageUsed = storageFrac?.let { Metric.available(it) } ?: Metric.missing(),
            thermalStatus = Metric.missing(),
        )
    }
}
