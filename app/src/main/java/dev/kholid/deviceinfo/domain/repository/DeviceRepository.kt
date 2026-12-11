package dev.kholid.deviceinfo.domain.repository

import dev.kholid.deviceinfo.domain.model.AppManifestInfo
import dev.kholid.deviceinfo.domain.model.AppNetworkUsage
import dev.kholid.deviceinfo.domain.model.AppPermissions
import dev.kholid.deviceinfo.domain.model.AppUsage
import dev.kholid.deviceinfo.domain.model.BatteryDetail
import dev.kholid.deviceinfo.domain.model.BatterySample
import dev.kholid.deviceinfo.domain.model.BatteryTimeRange
import dev.kholid.deviceinfo.domain.model.BenchmarkProgress
import dev.kholid.deviceinfo.domain.model.BenchmarkRequest
import dev.kholid.deviceinfo.domain.model.BenchmarkRun
import dev.kholid.deviceinfo.domain.model.CameraInfo
import dev.kholid.deviceinfo.domain.model.ConnectivityInfo
import dev.kholid.deviceinfo.domain.model.CpuDetail
import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import dev.kholid.deviceinfo.domain.model.DisplayDetail
import dev.kholid.deviceinfo.domain.model.ExportDocument
import dev.kholid.deviceinfo.domain.model.ExportFormat
import dev.kholid.deviceinfo.domain.model.GnssInfo
import dev.kholid.deviceinfo.domain.model.GpuDetail
import dev.kholid.deviceinfo.domain.model.LanScanResult
import dev.kholid.deviceinfo.domain.model.LiveMetrics
import dev.kholid.deviceinfo.domain.model.LogEntry
import dev.kholid.deviceinfo.domain.model.LogcatFilter
import dev.kholid.deviceinfo.domain.model.MemoryDetail
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.NetworkProbeRequest
import dev.kholid.deviceinfo.domain.model.NetworkProbeResult
import dev.kholid.deviceinfo.domain.model.PrivilegeStatus
import dev.kholid.deviceinfo.domain.model.SensorInfo
import dev.kholid.deviceinfo.domain.model.SensorReading
import dev.kholid.deviceinfo.domain.model.StorageDetail
import dev.kholid.deviceinfo.domain.model.TaskManagerSnapshot
import dev.kholid.deviceinfo.domain.model.ThermalDetail
import dev.kholid.deviceinfo.domain.model.UsbDeviceInfo
import dev.kholid.deviceinfo.domain.model.UsageTimeRange
import dev.kholid.deviceinfo.domain.model.WakelocksSnapshot
import dev.kholid.deviceinfo.domain.model.WifiNetwork
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {
    fun deviceIdentity(): Flow<DeviceIdentity>

    fun liveMetrics(): Flow<LiveMetrics>

    fun cpuDetail(): Flow<CpuDetail>

    fun gpuDetail(): Flow<GpuDetail>

    fun memoryDetail(): Flow<MemoryDetail>

    fun storageDetail(): Flow<StorageDetail>

    fun displayDetail(): Flow<DisplayDetail>

    fun batteryDetail(): Flow<BatteryDetail>

    fun batteryHistory(range: BatteryTimeRange): Flow<List<BatterySample>>

    fun thermalDetail(): Flow<ThermalDetail>

    fun sensors(): Flow<List<SensorInfo>>

    fun sensorReadings(type: Int): Flow<SensorReading>

    fun cameras(): Flow<List<CameraInfo>>

    fun connectivity(): Flow<ConnectivityInfo>

    fun usbDevices(): Flow<List<UsbDeviceInfo>>

    fun permissionsAudit(): Flow<List<AppPermissions>>

    fun screenTime(range: UsageTimeRange): Flow<Metric<List<AppUsage>>>

    fun networkUsage(range: UsageTimeRange): Flow<Metric<List<AppNetworkUsage>>>

    fun privilegeStatus(): Flow<PrivilegeStatus>

    fun processes(): Flow<TaskManagerSnapshot>

    fun wakelocks(): Flow<WakelocksSnapshot>

    fun scanLan(): Flow<LanScanResult>

    suspend fun networkProbe(request: NetworkProbeRequest): NetworkProbeResult

    fun nearbyWifi(): Flow<Metric<List<WifiNetwork>>>

    fun gnssStatus(): Flow<Metric<GnssInfo>>

    suspend fun readLogcat(filter: LogcatFilter): List<LogEntry>

    fun inspectManifests(): Flow<List<AppManifestInfo>>

    suspend fun exportSnapshot(format: ExportFormat): ExportDocument

    fun runBenchmark(request: BenchmarkRequest): Flow<BenchmarkProgress>

    fun benchmarkHistory(): Flow<List<BenchmarkRun>>
}
