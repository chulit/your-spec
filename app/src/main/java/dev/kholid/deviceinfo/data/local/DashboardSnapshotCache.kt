package dev.kholid.deviceinfo.data.local

import android.content.Context
import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import dev.kholid.deviceinfo.domain.model.LiveMetrics
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.ThermalStatus

/** Snapshot dashboard terakhir, ditampilkan seketika saat app dibuka. */
data class DashboardSnapshot(
    val identity: DeviceIdentity,
    val live: LiveMetrics,
)

interface DashboardSnapshotCache {
    fun load(): DashboardSnapshot?
    fun save(snapshot: DashboardSnapshot)
}

class SharedPrefsDashboardSnapshotCache(context: Context) : DashboardSnapshotCache {
    private val prefs = context.applicationContext
        .getSharedPreferences("dashboard_snapshot", Context.MODE_PRIVATE)

    override fun load(): DashboardSnapshot? {
        val model = prefs.getString("model", null) ?: return null
        fun str(key: String): Metric<String> =
            prefs.getString(key, null)?.let { Metric.available(it) } ?: Metric.missing()
        fun flt(key: String): Metric<Float> =
            if (prefs.contains(key)) Metric.available(prefs.getFloat(key, 0f)) else Metric.missing()
        val thermal = prefs.getString("thermal", null)
            ?.let { runCatching { ThermalStatus.valueOf(it) }.getOrNull() }
        return DashboardSnapshot(
            identity = DeviceIdentity(
                manufacturer = str("manufacturer"),
                model = Metric.available(model),
                soc = str("soc"),
                androidVersion = str("android"),
                securityPatch = str("patch"),
            ),
            live = LiveMetrics(
                cpuLoad = flt("cpu"),
                memoryUsed = flt("ram"),
                batteryLevel = flt("battery"),
                batteryTemperatureC = flt("temp"),
                storageUsed = flt("storage"),
                thermalStatus = thermal?.let { Metric.available(it) } ?: Metric.missing(),
                cpuLoadEstimated = prefs.getBoolean("cpu_estimated", false),
            ),
        )
    }

    override fun save(snapshot: DashboardSnapshot) {
        val editor = prefs.edit()
        fun putStr(key: String, metric: Metric<String>) {
            val value = metric.value
            if (value == null) editor.remove(key) else editor.putString(key, value)
        }
        fun putFlt(key: String, metric: Metric<Float>) {
            val value = metric.value
            if (value == null) editor.remove(key) else editor.putFloat(key, value)
        }
        putStr("manufacturer", snapshot.identity.manufacturer)
        putStr("model", snapshot.identity.model)
        putStr("soc", snapshot.identity.soc)
        putStr("android", snapshot.identity.androidVersion)
        putStr("patch", snapshot.identity.securityPatch)
        putFlt("cpu", snapshot.live.cpuLoad)
        putFlt("ram", snapshot.live.memoryUsed)
        putFlt("battery", snapshot.live.batteryLevel)
        putFlt("temp", snapshot.live.batteryTemperatureC)
        putFlt("storage", snapshot.live.storageUsed)
        val thermal = snapshot.live.thermalStatus.value
        if (thermal == null) editor.remove("thermal") else editor.putString("thermal", thermal.name)
        editor.putBoolean("cpu_estimated", snapshot.live.cpuLoadEstimated)
        editor.apply()
    }
}

/** Kerangka dashboard sebelum data pertama datang: semua nilai "—". */
fun emptyDashboardSnapshot(): DashboardSnapshot = DashboardSnapshot(
    identity = DeviceIdentity(
        manufacturer = Metric.missing(),
        model = Metric.missing(),
        soc = Metric.missing(),
        androidVersion = Metric.missing(),
        securityPatch = Metric.missing(),
    ),
    live = LiveMetrics(
        cpuLoad = Metric.missing(),
        memoryUsed = Metric.missing(),
        batteryLevel = Metric.missing(),
        batteryTemperatureC = Metric.missing(),
        storageUsed = Metric.missing(),
        thermalStatus = Metric.missing(),
    ),
)
