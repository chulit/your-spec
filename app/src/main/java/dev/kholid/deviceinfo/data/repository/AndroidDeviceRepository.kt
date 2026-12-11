package dev.kholid.deviceinfo.data.repository

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.StatFs
import android.os.SystemClock
import dev.kholid.deviceinfo.data.SystemPropertyReader
import dev.kholid.deviceinfo.data.system.CpuTimes
import dev.kholid.deviceinfo.data.system.cpuLoad
import dev.kholid.deviceinfo.data.system.parseCpuTimes
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import dev.kholid.deviceinfo.domain.model.LiveMetrics
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.ThermalStatus
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import java.io.File
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive

class AndroidDeviceRepository(
    private val context: Context,
    private val props: SystemPropertyReader = SystemPropertyReader(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val sampleIntervalMillis: Long = 1_000L,
    private val elapsedRealtime: () -> Long = SystemClock::elapsedRealtime,
    private val cpuTimesReader: () -> CpuTimes? = {
        runCatching { parseCpuTimes(File("/proc/stat").readText()) }.getOrNull()
    },
    private val storageUsage: () -> Pair<Long, Long>? = {
        runCatching {
            val stats = StatFs(context.filesDir.absolutePath)
            stats.totalBytes to stats.availableBytes
        }.getOrNull()
    },
) : DeviceRepository {

    override fun deviceIdentity(): Flow<DeviceIdentity> = flow {
        emit(loadIdentity())
    }.flowOn(ioDispatcher)

    override fun liveMetrics(): Flow<LiveMetrics> = flow {
        var previous = cpuTimesReader()
        var nextSampleAt = elapsedRealtime()
        while (currentCoroutineContext().isActive) {
            nextSampleAt += sampleIntervalMillis
            delay((nextSampleAt - elapsedRealtime()).coerceAtLeast(0L))
            val current = cpuTimesReader()
            emit(snapshot(previous, current))
            previous = current
        }
    }.flowOn(ioDispatcher)

    private fun loadIdentity(): DeviceIdentity {
        val release = Build.VERSION.RELEASE.orEmpty().trim()
        return DeviceIdentity(
            manufacturer = Build.MANUFACTURER.toMetric(),
            model = Build.MODEL.toMetric(),
            soc = socName().toMetric(),
            androidVersion = if (release.isEmpty()) {
                Metric.missing()
            } else {
                Metric.available("$release · API ${Build.VERSION.SDK_INT}")
            },
            securityPatch = Build.VERSION.SECURITY_PATCH.toMetric(),
        )
    }

    private fun String?.toMetric(): Metric<String> =
        this?.trim()?.takeIf { it.isNotEmpty() }?.let { Metric.available(it) } ?: Metric.missing()

    private fun socName(): String? {
        val vendor = props.get("ro.soc.manufacturer")
        val model = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Build.SOC_MODEL.takeIf { it.isNotBlank() }
        } else {
            null
        }
        return when {
            vendor != null && model != null -> "$vendor $model"
            model != null -> model
            vendor != null -> vendor
            else -> props.get("ro.board.platform") ?: Build.HARDWARE.takeIf { it.isNotBlank() }
        }
    }

    private fun snapshot(previous: CpuTimes?, current: CpuTimes?): LiveMetrics {
        val battery = readBattery()
        return LiveMetrics(
            cpuLoad = if (previous != null && current != null) {
                cpuLoad(previous, current)?.let { Metric.available(it) } ?: Metric.missing()
            } else {
                Metric.missing()
            },
            memoryUsed = readMetric(::memoryUsedFraction),
            batteryLevel = battery.level,
            batteryTemperatureC = battery.temperatureC,
            storageUsed = readMetric(::storageUsedFraction),
            thermalStatus = readMetric(::thermalStatus),
        )
    }

    private fun memoryUsedFraction(): Float? {
        val manager = context.getSystemService(ActivityManager::class.java) ?: return null
        val info = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(info)
        if (info.totalMem <= 0L) return null
        return ((info.totalMem - info.availMem).toFloat() / info.totalMem).coerceIn(0f, 1f)
    }

    private fun storageUsedFraction(): Float? {
        val (total, available) = storageUsage() ?: return null
        if (total <= 0L) return null
        return ((total - available).toFloat() / total).coerceIn(0f, 1f)
    }

    private fun thermalStatus(): ThermalStatus? {
        val manager = context.getSystemService(PowerManager::class.java) ?: return null
        return when (manager.currentThermalStatus) {
            PowerManager.THERMAL_STATUS_NONE -> ThermalStatus.NONE
            PowerManager.THERMAL_STATUS_LIGHT -> ThermalStatus.LIGHT
            PowerManager.THERMAL_STATUS_MODERATE -> ThermalStatus.MODERATE
            PowerManager.THERMAL_STATUS_SEVERE -> ThermalStatus.SEVERE
            PowerManager.THERMAL_STATUS_CRITICAL -> ThermalStatus.CRITICAL
            PowerManager.THERMAL_STATUS_EMERGENCY -> ThermalStatus.EMERGENCY
            PowerManager.THERMAL_STATUS_SHUTDOWN -> ThermalStatus.SHUTDOWN
            else -> null
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private fun readBattery(): BatteryReading {
        val intent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()

        val levelFromIntent = intent?.let {
            val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level >= 0 && scale > 0) level.toFloat() / scale else null
        }
        val levelFromManager = context.getSystemService(BatteryManager::class.java)
            ?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            ?.takeIf { it in 0..100 }
            ?.div(100f)
        val level = (levelFromIntent ?: levelFromManager)
            ?.coerceIn(0f, 1f)
            ?.let { Metric.available(it) }
            ?: Metric.missing()

        val temperatureTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
        val temperature = if (temperatureTenths != null && temperatureTenths > 0) {
            Metric.available(temperatureTenths / 10f)
        } else {
            Metric.missing()
        }

        return BatteryReading(level = level, temperatureC = temperature)
    }

    private inline fun <T> readMetric(crossinline block: () -> T?): Metric<T> = try {
        block()?.let { Metric.available(it) } ?: Metric.missing()
    } catch (error: Exception) {
        Metric.missing(DataStatus.Error(error.message ?: error.javaClass.simpleName))
    }

    private data class BatteryReading(
        val level: Metric<Float>,
        val temperatureC: Metric<Float>,
    )
}
