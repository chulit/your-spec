package dev.kholid.deviceinfo.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.net.TrafficStats
import android.os.Build
import android.os.SystemClock
import android.widget.RemoteViews
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.LiveMetrics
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

/**
 * Widget dashboard: jam + tanggal (TextClock), model + SoC + uptime,
 * bar RAM & Storage, baris Baterai/Suhu/Data sejak boot.
 * Pengembangan widget ringkasan existing (provider sama, widget
 * terpasang tidak putus).
 */
class DeviceSummaryWidgetProvider : AppWidgetProvider() {
    override fun onEnabled(context: Context) {
        WidgetSync.schedule(context)
    }

    override fun onDisabled(context: Context) {
        WidgetSync.cancelIfNone(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val battery = readBattery(context)
        val ram = readRamFraction(context)
        val storage = readStorageFraction(context)
        val rx = TrafficStats.getTotalRxBytes()
        val tx = TrafficStats.getTotalTxBytes()
        val dataText = if (rx == TrafficStats.UNSUPPORTED.toLong() ||
            tx == TrafficStats.UNSUPPORTED.toLong()
        ) {
            "—"
        } else {
            formatBytes(rx + tx)
        }
        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_device_summary).apply {
                setTextViewText(R.id.widget_model, Build.MODEL)
                setTextViewText(
                    R.id.widget_soc_uptime,
                    listOfNotNull(socLabel(), formatUptime(SystemClock.elapsedRealtime()))
                        .joinToString("\n"),
                )
                setTextViewText(
                    R.id.widget_ram_percent,
                    ram?.let { "${(it * 100).toInt()}%" } ?: "—",
                )
                setProgressBar(R.id.widget_ram_progress, 100, ram?.let { (it * 100).toInt() } ?: 0, false)
                setTextViewText(
                    R.id.widget_storage_percent,
                    storage?.let { "${(it * 100).toInt()}%" } ?: "—",
                )
                setProgressBar(
                    R.id.widget_storage_progress,
                    100,
                    storage?.let { (it * 100).toInt() } ?: 0,
                    false,
                )
                setTextViewText(
                    R.id.widget_battery_value,
                    battery.levelPercent?.let { "$it%" } ?: "—",
                )
                setTextViewText(R.id.widget_temp_value, tempText(battery.temperatureC))
                setTextViewText(R.id.widget_data_value, dataText)
                setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent(context))
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}
