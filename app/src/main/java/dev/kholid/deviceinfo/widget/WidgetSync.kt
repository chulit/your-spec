package dev.kholid.deviceinfo.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import dev.kholid.deviceinfo.data.local.SqliteBatterySampleStore
import dev.kholid.deviceinfo.domain.model.BatterySample
import dev.kholid.deviceinfo.domain.model.BatteryTimeRange
import android.os.BatteryManager
import java.util.concurrent.TimeUnit

/**
 * Kesegaran widget. updatePeriodMillis 30 menit saja membuat widget basi
 * (baterai 36% di widget saat status bar 100), jadi update dipicu dari:
 * - WorkManager periodik 15 menit (minimum platform) selama ada widget,
 * - aplikasi dibuka (MainActivity.onResume),
 * - charger dicolok/dicabut (ACTION_POWER_CONNECTED/DISCONNECTED termasuk
 *   pengecualian larangan implicit broadcast, sah di manifest).
 */
object WidgetSync {
    private const val WORK_NAME = "widget-update"

    private val providers: List<() -> AppWidgetProvider> = listOf(
        { DeviceSummaryWidgetProvider() },
        { BatteryWidgetProvider() },
        { StorageBarWidgetProvider() },
        { BatteryHistoryWidgetProvider() },
    )

    private val providerClasses = listOf(
        DeviceSummaryWidgetProvider::class.java,
        BatteryWidgetProvider::class.java,
        StorageBarWidgetProvider::class.java,
        BatteryHistoryWidgetProvider::class.java,
    )

    fun hasAnyWidget(context: Context): Boolean {
        val manager = AppWidgetManager.getInstance(context)
        return providerClasses.any { clazz ->
            manager.getAppWidgetIds(ComponentName(context, clazz)).isNotEmpty()
        }
    }

    /** Segarkan semua widget terpasang sekarang juga. */
    fun updateAll(context: Context) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext)
        providers.zip(providerClasses).forEach { (factory, clazz) ->
            val ids = manager.getAppWidgetIds(ComponentName(appContext, clazz))
            if (ids.isNotEmpty()) {
                runCatching { factory().onUpdate(appContext, manager, ids) }
            }
        }
    }

    /** Jadwalkan update periodik; idempotent (KEEP). */
    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context.applicationContext)
            .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    /** Batalkan jadwal hanya bila tidak ada widget jenis apa pun tersisa. */
    fun cancelIfNone(context: Context) {
        if (!hasAnyWidget(context)) {
            WorkManager.getInstance(context.applicationContext).cancelUniqueWork(WORK_NAME)
        }
    }

    /** Dipanggil saat widget pertama jenis apa pun dipasang / app dibuka. */
    fun ensureScheduled(context: Context) {
        if (hasAnyWidget(context)) schedule(context)
    }
}

class WidgetUpdateWorker(
    context: Context,
    params: WorkerParameters,
) : Worker(context, params) {
    override fun doWork(): Result {
        // Sampling histori baterai berkala supaya grafik 24H/7D terisi
        // walau app tertutup (sebelumnya hanya saat layar baterai terbuka).
        runCatching {
            val battery = readBattery(applicationContext)
            val level = battery.levelPercent
            val temp = battery.temperatureC
            if (level != null && temp != null) {
                val bm = applicationContext.getSystemService(BatteryManager::class.java)
                val current = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
                    ?.takeIf { it != Int.MIN_VALUE } ?: 0
                val now = System.currentTimeMillis()
                val store = SqliteBatterySampleStore(applicationContext)
                store.insertSync(
                    BatterySample(
                        timestampMs = now,
                        levelPercent = level,
                        temperatureC = temp,
                        currentUa = current,
                    ),
                )
                store.deleteOlderThanSync(now - BatteryTimeRange.SEVEN_DAYS.durationMs)
            }
        }
        if (WidgetSync.hasAnyWidget(applicationContext)) {
            WidgetSync.updateAll(applicationContext)
        }
        return Result.success()
    }
}

/** Colok/cabut charger langsung menyegarkan widget (persen + status). */
class WidgetPowerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_POWER_CONNECTED ||
            intent.action == Intent.ACTION_POWER_DISCONNECTED
        ) {
            WidgetSync.updateAll(context)
            WidgetSync.ensureScheduled(context)
        }
    }
}
