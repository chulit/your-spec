package dev.kholid.deviceinfo.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.os.BatteryManager
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.data.local.SqliteBatterySampleStore
import dev.kholid.deviceinfo.domain.model.BatterySample
import java.util.Locale

/** Widget baterai: model, estimasi/status, persen raksasa. */
class BatteryWidgetProvider : AppWidgetProvider() {
    override fun onEnabled(context: Context) {
        WidgetSync.schedule(context)
    }

    override fun onDisabled(context: Context) {
        WidgetSync.cancelIfNone(context)
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val battery = readBattery(context)
        val estimate = if (battery.status == BatteryManager.BATTERY_STATUS_DISCHARGING &&
            battery.levelPercent != null
        ) {
            val samples = runCatching {
                SqliteBatterySampleStore(context)
                    .querySinceSync(System.currentTimeMillis() - 24 * 3_600_000L)
            }.getOrDefault(emptyList())
            estimateBatteryRemaining(samples, battery.levelPercent)
        } else {
            null
        }
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_battery).apply {
                setTextViewText(R.id.widget_battery_model, Build.MODEL)
                setTextViewText(
                    R.id.widget_battery_estimate,
                    estimate ?: batteryStatusText(battery.status),
                )
                setTextViewText(
                    R.id.widget_battery_percent,
                    battery.levelPercent?.let { "$it%" } ?: "—",
                )
                setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent(context))
            }
            manager.updateAppWidget(id, views)
        }
    }
}

/** Widget bar storage memanjang, resizable horizontal. */
class StorageBarWidgetProvider : AppWidgetProvider() {
    override fun onEnabled(context: Context) {
        WidgetSync.schedule(context)
    }

    override fun onDisabled(context: Context) {
        WidgetSync.cancelIfNone(context)
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val fraction = readStorageFraction(context)
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_storage_bar).apply {
                setTextViewText(
                    R.id.widget_storage_percent,
                    fraction?.let { "${(it * 100).toInt()}%" } ?: "—",
                )
                setProgressBar(
                    R.id.widget_storage_progress,
                    100,
                    fraction?.let { (it * 100).toInt() } ?: 0,
                    false,
                )
                setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent(context))
            }
            manager.updateAppWidget(id, views)
        }
    }
}

/** Widget histori baterai: grafik garis Bitmap dari sampel tersimpan. */
class BatteryHistoryWidgetProvider : AppWidgetProvider() {
    override fun onEnabled(context: Context) {
        WidgetSync.schedule(context)
    }

    override fun onDisabled(context: Context) {
        WidgetSync.cancelIfNone(context)
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val samples = runCatching {
            SqliteBatterySampleStore(context)
                .querySinceSync(System.currentTimeMillis() - 24 * 3_600_000L)
        }.getOrDefault(emptyList())
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_battery_history).apply {
                if (samples.size >= 2) {
                    setViewVisibility(R.id.widget_history_chart, View.VISIBLE)
                    setViewVisibility(R.id.widget_history_empty, View.GONE)
                    setImageViewBitmap(R.id.widget_history_chart, drawHistoryChart(samples))
                } else {
                    setViewVisibility(R.id.widget_history_chart, View.GONE)
                    setViewVisibility(R.id.widget_history_empty, View.VISIBLE)
                }
                val last = samples.lastOrNull()
                setTextViewText(
                    R.id.widget_history_now,
                    last?.let { "${it.levelPercent}%" } ?: "—",
                )
                setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent(context))
            }
            manager.updateAppWidget(id, views)
        }
    }
}

internal fun drawHistoryChart(samples: List<BatterySample>): Bitmap {
    val width = 640
    val height = 320
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(0xFF050807.toInt())
    val grid = Paint().apply {
        color = 0xFF14532D.toInt()
        strokeWidth = 1f
    }
    for (i in 1..3) {
        val y = height * i / 4f
        canvas.drawLine(0f, y, width.toFloat(), y, grid)
    }
    if (samples.size < 2) return bitmap
    val sorted = samples.sortedBy { it.timestampMs }
    val t0 = sorted.first().timestampMs
    val t1 = sorted.last().timestampMs
    val span = (t1 - t0).coerceAtLeast(1L).toFloat()
    val pad = 12f
    fun x(ts: Long) = pad + (ts - t0) / span * (width - 2 * pad)
    fun y(level: Int) = pad + (100 - level.coerceIn(0, 100)) / 100f * (height - 2 * pad)
    val fill = Path().apply {
        moveTo(x(sorted.first().timestampMs), height.toFloat())
        sorted.forEach { lineTo(x(it.timestampMs), y(it.levelPercent)) }
        lineTo(x(sorted.last().timestampMs), height.toFloat())
        close()
    }
    canvas.drawPath(
        fill,
        Paint().apply {
            color = 0x334ADE80
            style = Paint.Style.FILL
            isAntiAlias = true
        },
    )
    val line = Path().apply {
        moveTo(x(sorted.first().timestampMs), y(sorted.first().levelPercent))
        sorted.drop(1).forEach { lineTo(x(it.timestampMs), y(it.levelPercent)) }
    }
    canvas.drawPath(
        line,
        Paint().apply {
            color = 0xFF4ADE80.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 4f
            isAntiAlias = true
        },
    )
    return bitmap
}

internal fun tempText(tempC: Float?): String =
    tempC?.let { String.format(Locale.US, "%.0f°C", it) } ?: "—"
