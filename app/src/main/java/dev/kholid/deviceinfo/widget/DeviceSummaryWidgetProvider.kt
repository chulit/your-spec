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
import android.view.View
import android.widget.RemoteViews
import dev.kholid.deviceinfo.MainActivity
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.data.system.CpuPolicyReading
import dev.kholid.deviceinfo.data.system.estimateLoadFromFreq
import dev.kholid.deviceinfo.data.system.parseFrequencyKHz
import dev.kholid.deviceinfo.data.system.parseRelatedCpus
import dev.kholid.deviceinfo.domain.model.LiveMetrics
import dev.kholid.deviceinfo.domain.model.Metric
import java.io.File
import java.util.Locale

data class WidgetDisplayModel(
    val batteryValue: String,
    val batteryBar: String,
    val ramValue: String,
    val ramBar: String,
    val storageValue: String,
    val storageBar: String,
    val cpuValue: String,
    val cpuBar: String,
    val cpuAvailable: Boolean,
    val tempValue: String,
)

/**
 * Bar blok terminal ▓░ dari fraksi 0..1, sama seperti BlockBar di aplikasi:
 * jumlah terisi dipotong (truncation), bukan dibulatkan. Nilai kosong
 * menghasilkan bar kosong penuh.
 */
fun widgetBlockBar(fraction: Float?, blocks: Int = 20): String {
    val filled = ((fraction ?: 0f).coerceIn(0f, 1f) * blocks).toInt().coerceIn(0, blocks)
    return "▓".repeat(filled) + "░".repeat(blocks - filled)
}

private fun percentText(fraction: Float?): String =
    fraction?.let { "${(it.coerceIn(0f, 1f) * 100).toInt()}%" } ?: "—"

fun formatWidgetSummary(metrics: LiveMetrics): WidgetDisplayModel {
    val battery = metrics.batteryLevel.value
    val ram = metrics.memoryUsed.value
    val storage = metrics.storageUsed.value
    val cpu = metrics.cpuLoad.value
    return WidgetDisplayModel(
        batteryValue = percentText(battery),
        batteryBar = widgetBlockBar(battery),
        ramValue = percentText(ram),
        ramBar = widgetBlockBar(ram),
        storageValue = percentText(storage),
        storageBar = widgetBlockBar(storage),
        cpuValue = percentText(cpu),
        cpuBar = widgetBlockBar(cpu),
        cpuAvailable = cpu != null,
        tempValue = metrics.batteryTemperatureC.value
            ?.let { String.format(Locale.US, "%.1f °C", it) } ?: "—",
    )
}

// Bar blok gaya Terminal Pro: bagian terisi hijau fosfor, sisanya hijau tua.
private fun terminalBar(bar: String): CharSequence {
    val emptyStart = bar.indexOf('░').takeIf { it >= 0 } ?: bar.length
    return SpannableString(bar).apply {
        if (emptyStart > 0) {
            setSpan(
                ForegroundColorSpan(0xFF4ADE80.toInt()),
                0,
                emptyStart,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
            )
        }
        if (emptyStart < bar.length) {
            setSpan(
                ForegroundColorSpan(0xFF14532D.toInt()),
                emptyStart,
                bar.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
            )
        }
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
                setTextViewText(R.id.widget_battery_value, model.batteryValue)
                setTextViewText(R.id.widget_battery_bar, terminalBar(model.batteryBar))
                setTextViewText(R.id.widget_ram_value, model.ramValue)
                setTextViewText(R.id.widget_ram_bar, terminalBar(model.ramBar))
                setTextViewText(R.id.widget_storage_value, model.storageValue)
                setTextViewText(R.id.widget_storage_bar, terminalBar(model.storageBar))
                // CPU hanya tampil bila estimasi frekuensinya terbaca;
                // section lain ber-weight jadi ruangnya tetap terisi.
                setViewVisibility(
                    R.id.widget_cpu_section,
                    if (model.cpuAvailable) View.VISIBLE else View.GONE,
                )
                setTextViewText(R.id.widget_cpu_value, model.cpuValue)
                setTextViewText(R.id.widget_cpu_bar, terminalBar(model.cpuBar))
                setTextViewText(R.id.widget_temp_value, model.tempValue)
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

        // Beban CPU asli butuh dua sampel /proc/stat yang ditolak SELinux;
        // jalur murah yang sudah dipakai dashboard adalah estimasi posisi
        // frekuensi policy. Label widget "CPU~" menandainya estimasi.
        val cpuEstimate = estimateLoadFromFreq(readPolicies())

        return LiveMetrics(
            cpuLoad = cpuEstimate?.let { Metric.available(it) } ?: Metric.missing(),
            cpuLoadEstimated = cpuEstimate != null,
            memoryUsed = ramFrac?.let { Metric.available(it) } ?: Metric.missing(),
            batteryLevel = level?.let { Metric.available(it) } ?: Metric.missing(),
            batteryTemperatureC = tempC?.let { Metric.available(it) } ?: Metric.missing(),
            storageUsed = storageFrac?.let { Metric.available(it) } ?: Metric.missing(),
            thermalStatus = Metric.missing(),
        )
    }

    // Pembacaan policy cpufreq ringan, meniru jalur repository: listing
    // direktori bisa ditolak walau file di dalamnya terbaca langsung.
    private fun readPolicies(): List<CpuPolicyReading> = runCatching {
        val cpufreq = File("/sys/devices/system/cpu/cpufreq")
        val listed = cpufreq
            .listFiles { file -> file.isDirectory && file.name.startsWith("policy") }
            .orEmpty()
            .sortedBy { it.name }
        val dirs = listed.ifEmpty {
            (0..15).map { File(cpufreq, "policy$it") }
                .filter { readText(File(it, "related_cpus")) != null }
        }
        dirs.map { dir ->
            CpuPolicyReading(
                coreIds = parseRelatedCpus(readText(File(dir, "related_cpus"))),
                governor = null,
                minFreqKHz = parseFrequencyKHz(
                    readText(File(dir, "cpuinfo_min_freq"))
                        ?: readText(File(dir, "scaling_min_freq")),
                ),
                maxFreqKHz = parseFrequencyKHz(
                    readText(File(dir, "cpuinfo_max_freq"))
                        ?: readText(File(dir, "scaling_max_freq")),
                ),
                currentFreqKHz = parseFrequencyKHz(
                    readText(File(dir, "scaling_cur_freq"))
                        ?: readText(File(dir, "cpuinfo_cur_freq")),
                ),
            )
        }.filter { it.coreIds.isNotEmpty() }
    }.getOrDefault(emptyList())

    private fun readText(file: File): String? = runCatching {
        file.takeIf { it.isFile && it.canRead() }?.readText()?.trim()
    }.getOrNull()?.takeIf { it.isNotEmpty() }
}
