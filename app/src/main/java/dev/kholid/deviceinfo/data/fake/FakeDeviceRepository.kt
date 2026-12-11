package dev.kholid.deviceinfo.data.fake

import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import dev.kholid.deviceinfo.domain.model.LiveMetrics
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.ThermalStatus
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

class FakeDeviceRepository(
    private val identity: DeviceIdentity = sampleIdentity(),
    private val liveSnapshots: List<LiveMetrics> = listOf(sampleLiveMetrics()),
    private val liveIntervalMillis: Long = 1_000L,
) : DeviceRepository {

    override fun deviceIdentity(): Flow<DeviceIdentity> = flowOf(identity)

    override fun liveMetrics(): Flow<LiveMetrics> = flow {
        liveSnapshots.forEachIndexed { index, snapshot ->
            if (index > 0) delay(liveIntervalMillis)
            emit(snapshot)
        }
    }

    companion object {
        fun sampleIdentity(): DeviceIdentity = DeviceIdentity(
            manufacturer = Metric.available("Google"),
            model = Metric.available("Pixel 8 Pro"),
            soc = Metric.available("Google Tensor G3"),
            androidVersion = Metric.available("16 · API 36"),
            securityPatch = Metric.available("2026-11-05"),
        )

        fun emptyIdentity(): DeviceIdentity = DeviceIdentity(
            manufacturer = Metric.missing(),
            model = Metric.missing(),
            soc = Metric.missing(),
            androidVersion = Metric.missing(),
            securityPatch = Metric.missing(),
        )

        fun sampleLiveMetrics(): LiveMetrics = LiveMetrics(
            cpuLoad = Metric.available(0.37f),
            memoryUsed = Metric.available(0.61f),
            batteryLevel = Metric.available(0.82f),
            batteryTemperatureC = Metric.available(38.5f),
            storageUsed = Metric.available(0.74f),
            thermalStatus = Metric.available(ThermalStatus.NONE),
        )

        fun emptyLiveMetrics(): LiveMetrics = LiveMetrics(
            cpuLoad = Metric.missing(),
            memoryUsed = Metric.missing(),
            batteryLevel = Metric.missing(),
            batteryTemperatureC = Metric.missing(),
            storageUsed = Metric.missing(),
            thermalStatus = Metric.missing(),
        )
    }
}
