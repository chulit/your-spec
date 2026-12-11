package dev.kholid.deviceinfo.data.fake

import dev.kholid.deviceinfo.data.system.buildExportDocument
import dev.kholid.deviceinfo.data.system.parseLogcatLines
import dev.kholid.deviceinfo.domain.model.AlarmInfo
import dev.kholid.deviceinfo.domain.model.AppManifestInfo
import dev.kholid.deviceinfo.domain.model.AppNetworkUsage
import dev.kholid.deviceinfo.domain.model.AppPermissions
import dev.kholid.deviceinfo.domain.model.AppUsage
import dev.kholid.deviceinfo.domain.model.BatteryDetail
import dev.kholid.deviceinfo.domain.model.BatterySample
import dev.kholid.deviceinfo.domain.model.BatteryTimeRange
import dev.kholid.deviceinfo.domain.model.BenchmarkCategory
import dev.kholid.deviceinfo.domain.model.BenchmarkProgress
import dev.kholid.deviceinfo.domain.model.BenchmarkRequest
import dev.kholid.deviceinfo.domain.model.BenchmarkRun
import dev.kholid.deviceinfo.domain.model.BenchmarkTimelinePoint
import dev.kholid.deviceinfo.domain.model.CameraFacing
import dev.kholid.deviceinfo.domain.model.CameraInfo
import dev.kholid.deviceinfo.domain.model.ConnectivityInfo
import dev.kholid.deviceinfo.domain.model.CpuCluster
import dev.kholid.deviceinfo.domain.model.CpuClusterType
import dev.kholid.deviceinfo.domain.model.CpuCore
import dev.kholid.deviceinfo.domain.model.CpuDetail
import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import dev.kholid.deviceinfo.domain.model.DisplayDetail
import dev.kholid.deviceinfo.domain.model.DisplayModeInfo
import dev.kholid.deviceinfo.domain.model.ExportDocument
import dev.kholid.deviceinfo.domain.model.ExportFormat
import dev.kholid.deviceinfo.domain.model.GnssInfo
import dev.kholid.deviceinfo.domain.model.GnssSatellite
import dev.kholid.deviceinfo.domain.model.GpuDetail
import dev.kholid.deviceinfo.domain.model.GrantedPermission
import dev.kholid.deviceinfo.domain.model.LanDevice
import dev.kholid.deviceinfo.domain.model.LanScanResult
import dev.kholid.deviceinfo.domain.model.LiveMetrics
import dev.kholid.deviceinfo.domain.model.LogEntry
import dev.kholid.deviceinfo.domain.model.LogLevel
import dev.kholid.deviceinfo.domain.model.LogcatFilter
import dev.kholid.deviceinfo.domain.model.MemoryDetail
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.NetworkProbeRequest
import dev.kholid.deviceinfo.domain.model.NetworkProbeResult
import dev.kholid.deviceinfo.domain.model.PermissionCategory
import dev.kholid.deviceinfo.domain.model.PrivilegeMode
import dev.kholid.deviceinfo.domain.model.PrivilegeStatus
import dev.kholid.deviceinfo.domain.model.ProcessInfo
import dev.kholid.deviceinfo.domain.model.ProcessMemory
import dev.kholid.deviceinfo.domain.model.SensorCategory
import dev.kholid.deviceinfo.domain.model.SensorInfo
import dev.kholid.deviceinfo.domain.model.SensorReading
import dev.kholid.deviceinfo.domain.model.ServiceInfo
import dev.kholid.deviceinfo.domain.model.StorageDetail
import dev.kholid.deviceinfo.domain.model.StorageVolumeInfo
import dev.kholid.deviceinfo.domain.model.TaskManagerSnapshot
import dev.kholid.deviceinfo.domain.model.ThermalDetail
import dev.kholid.deviceinfo.domain.model.ThermalStatus
import dev.kholid.deviceinfo.domain.model.ThermalZone
import dev.kholid.deviceinfo.domain.model.UsbDeviceInfo
import dev.kholid.deviceinfo.domain.model.UsageTimeRange
import dev.kholid.deviceinfo.domain.model.VulkanDevice
import dev.kholid.deviceinfo.domain.model.WakelockInfo
import dev.kholid.deviceinfo.domain.model.WakelocksSnapshot
import dev.kholid.deviceinfo.domain.model.WifiBand
import dev.kholid.deviceinfo.domain.model.WifiNetwork
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

class FakeDeviceRepository(
    private val identity: DeviceIdentity = sampleIdentity(),
    private val liveSnapshots: List<LiveMetrics> = listOf(sampleLiveMetrics()),
    private val liveIntervalMillis: Long = 1_000L,
    private val cpuDetail: CpuDetail = sampleCpuDetail(),
    private val gpuDetail: GpuDetail = sampleGpuDetail(),
    private val memoryDetail: MemoryDetail = sampleMemoryDetail(),
    private val storageDetail: StorageDetail = sampleStorageDetail(),
    private val displayDetail: DisplayDetail = sampleDisplayDetail(),
    private val batteryDetail: BatteryDetail = sampleBatteryDetail(),
    private val batterySamples: List<BatterySample> = sampleBatteryHistory(),
    private val thermalDetail: ThermalDetail = sampleThermalDetail(),
    private val sensorList: List<SensorInfo> = sampleSensors(),
    private val cameraList: List<CameraInfo> = sampleCameras(),
    private val connectivityInfo: ConnectivityInfo = sampleConnectivity(),
    private val usbDeviceList: List<UsbDeviceInfo> = sampleUsbDevices(),
    private val appPermissionsList: List<AppPermissions> = sampleAppPermissions(),
    private val appUsageList: Metric<List<AppUsage>> = Metric.available(sampleAppUsage()),
    private val appNetworkUsageList: Metric<List<AppNetworkUsage>> = Metric.available(sampleNetworkUsage()),
    private val privilegeState: PrivilegeStatus = PrivilegeStatus(PrivilegeMode.NONE, false, false),
    private val taskManagerSnapshot: TaskManagerSnapshot = sampleTaskManager(),
    private val wakelocksSnapshot: WakelocksSnapshot = sampleWakelocks(),
    private val lanScanResult: LanScanResult = sampleLanScan(),
    private val probeResult: NetworkProbeResult = NetworkProbeResult(true, "64 bytes from 1.1.1.1: time=12 ms", 12L),
    private val nearbyWifiList: Metric<List<WifiNetwork>> = Metric.available(sampleNearbyWifi()),
    private val gnssInfo: Metric<GnssInfo> = Metric.available(sampleGnss()),
    private val logEntries: List<LogEntry> = sampleLogs(),
    private val manifestList: List<AppManifestInfo> = sampleManifests(),
    private val benchmarkStepDelayMs: Long = 10L,
    private val benchmarkRuns: MutableStateFlow<List<BenchmarkRun>> = MutableStateFlow(sampleBenchmarkRuns()),
) : DeviceRepository {

    override fun deviceIdentity(): Flow<DeviceIdentity> = flowOf(identity)

    override fun cpuDetail(): Flow<CpuDetail> = flowOf(cpuDetail)

    override fun gpuDetail(): Flow<GpuDetail> = flowOf(gpuDetail)

    override fun memoryDetail(): Flow<MemoryDetail> = flowOf(memoryDetail)

    override fun storageDetail(): Flow<StorageDetail> = flowOf(storageDetail)

    override fun displayDetail(): Flow<DisplayDetail> = flowOf(displayDetail)

    override fun batteryDetail(): Flow<BatteryDetail> = flowOf(batteryDetail)

    override fun batteryHistory(range: BatteryTimeRange): Flow<List<BatterySample>> {
        val now = batterySamples.maxOfOrNull { it.timestampMs } ?: 0L
        val since = now - range.durationMs
        return flowOf(batterySamples.filter { it.timestampMs >= since })
    }

    override fun thermalDetail(): Flow<ThermalDetail> = flowOf(thermalDetail)

    override fun sensors(): Flow<List<SensorInfo>> = flowOf(sensorList)

    override fun sensorReadings(type: Int): Flow<SensorReading> = flow {
        emit(SensorReading(type = type, values = listOf(0.12f, -0.04f, 9.81f), timestampNs = 1_000_000L))
    }

    override fun cameras(): Flow<List<CameraInfo>> = flowOf(cameraList)

    override fun connectivity(): Flow<ConnectivityInfo> = flowOf(connectivityInfo)

    override fun usbDevices(): Flow<List<UsbDeviceInfo>> = flowOf(usbDeviceList)

    override fun permissionsAudit(): Flow<List<AppPermissions>> = flowOf(appPermissionsList)

    override fun screenTime(range: UsageTimeRange): Flow<Metric<List<AppUsage>>> =
        flowOf(appUsageList.map { list -> list.map { it.copy(foregroundTimeMs = it.foregroundTimeMs * range.days) } })

    override fun networkUsage(range: UsageTimeRange): Flow<Metric<List<AppNetworkUsage>>> =
        flowOf(
            appNetworkUsageList.map { list ->
                list.map { it.copy(rxBytes = it.rxBytes * range.days, txBytes = it.txBytes * range.days) }
            },
        )

    override fun privilegeStatus(): Flow<PrivilegeStatus> = flowOf(privilegeState)

    override fun processes(): Flow<TaskManagerSnapshot> = flowOf(taskManagerSnapshot)

    override fun wakelocks(): Flow<WakelocksSnapshot> = flowOf(wakelocksSnapshot)

    override fun scanLan(): Flow<LanScanResult> = flowOf(lanScanResult)

    override suspend fun networkProbe(request: NetworkProbeRequest): NetworkProbeResult = probeResult

    override fun nearbyWifi(): Flow<Metric<List<WifiNetwork>>> = flowOf(nearbyWifiList)

    override fun gnssStatus(): Flow<Metric<GnssInfo>> = flowOf(gnssInfo)

    override suspend fun readLogcat(filter: LogcatFilter): List<LogEntry> {
        val query = filter.tagQuery.trim()
        return logEntries
            .filter { it.level.ordinal >= filter.minLevel.ordinal }
            .filter { query.isEmpty() || it.tag.contains(query, ignoreCase = true) }
            .take(filter.maxLines)
    }

    override fun inspectManifests(): Flow<List<AppManifestInfo>> = flowOf(manifestList)

    override suspend fun exportSnapshot(format: ExportFormat): ExportDocument =
        buildExportDocument(format, identity, liveSnapshots.firstOrNull() ?: sampleLiveMetrics())

    override fun runBenchmark(request: BenchmarkRequest): Flow<BenchmarkProgress> = flow {
        val phases = request.categories.toList().ifEmpty { listOf(BenchmarkCategory.CPU) }
        val scores = mutableMapOf<BenchmarkCategory, Int>()
        val timeline = mutableListOf<BenchmarkTimelinePoint>()
        phases.forEachIndexed { idx, phase ->
            delay(benchmarkStepDelayMs)
            val score = when (phase) {
                BenchmarkCategory.CPU -> 1850
                BenchmarkCategory.MEMORY -> 1420
                BenchmarkCategory.DISK -> 1650
                BenchmarkCategory.GPU -> 2400
            }
            scores[phase] = score
            timeline.add(BenchmarkTimelinePoint((idx + 1) * 500L, 36.0f + idx, 82, 0.5f + idx * 0.1f))
            emit(
                BenchmarkProgress(
                    phase = phase,
                    progress = (idx + 1).toFloat() / phases.size,
                    subProgress = 1f,
                    interimScores = scores.toMap(),
                    completed = idx == phases.lastIndex,
                    timeline = timeline.toList(),
                ),
            )
        }
        val run = BenchmarkRun(
            id = (benchmarkRuns.value.maxOfOrNull { it.id } ?: 0L) + 1L,
            timestampMs = 1_700_000_100_000L,
            totalScore = scores.values.sum(),
            categoryScores = scores.toMap(),
            durationMs = phases.size * 500L,
            maxTempC = timeline.mapNotNull { it.temperatureC }.maxOrNull(),
            timeline = timeline.toList(),
        )
        benchmarkRuns.value = listOf(run) + benchmarkRuns.value
    }

    override fun benchmarkHistory(): Flow<List<BenchmarkRun>> = benchmarkRuns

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

        fun sampleCpuDetail(): CpuDetail {
            val little = listOf(0, 1, 2, 3)
            val big = listOf(4, 5, 6)
            val prime = listOf(7)
            val cores = listOf(
                CpuCore(0, CpuClusterType.LITTLE, Metric.available(1_800_000L), Metric.available(300_000L), Metric.available(1_800_000L), Metric.available(0.18f)),
                CpuCore(1, CpuClusterType.LITTLE, Metric.available(1_800_000L), Metric.available(300_000L), Metric.available(1_800_000L), Metric.available(0.24f)),
                CpuCore(2, CpuClusterType.LITTLE, Metric.available(1_400_000L), Metric.available(300_000L), Metric.available(1_800_000L), Metric.available(0.12f)),
                CpuCore(3, CpuClusterType.LITTLE, Metric.available(1_800_000L), Metric.available(300_000L), Metric.available(1_800_000L), Metric.available(0.31f)),
                CpuCore(4, CpuClusterType.BIG, Metric.available(2_400_000L), Metric.available(500_000L), Metric.available(2_600_000L), Metric.available(0.45f)),
                CpuCore(5, CpuClusterType.BIG, Metric.available(2_600_000L), Metric.available(500_000L), Metric.available(2_600_000L), Metric.available(0.52f)),
                CpuCore(6, CpuClusterType.BIG, Metric.available(2_400_000L), Metric.available(500_000L), Metric.available(2_600_000L), Metric.available(0.4f)),
                CpuCore(7, CpuClusterType.PRIME, Metric.available(2_900_000L), Metric.available(700_000L), Metric.available(3_000_000L), Metric.available(0.66f)),
            )
            val clusters = listOf(
                CpuCluster(CpuClusterType.LITTLE, little, Metric.available("schedutil"), Metric.available(300_000L), Metric.available(1_800_000L), Metric.available(1_800_000L)),
                CpuCluster(CpuClusterType.BIG, big, Metric.available("schedutil"), Metric.available(500_000L), Metric.available(2_600_000L), Metric.available(2_600_000L)),
                CpuCluster(CpuClusterType.PRIME, prime, Metric.available("schedutil"), Metric.available(700_000L), Metric.available(3_000_000L), Metric.available(2_900_000L)),
            )
            return CpuDetail(
                cores = cores,
                clusters = clusters,
                hardware = Metric.available("Google Tensor G3"),
                architecture = Metric.available("8"),
                abi = Metric.available("arm64-v8a"),
                bogomips = Metric.available("38.40"),
                features = Metric.available(
                    listOf("fp", "asimd", "evtstrm", "aes", "pmull", "sha1", "sha2", "crc32", "atomics"),
                ),
            )
        }

        fun emptyCpuDetail(): CpuDetail = CpuDetail(
            cores = emptyList(),
            clusters = emptyList(),
            hardware = Metric.missing(),
            architecture = Metric.missing(),
            abi = Metric.missing(),
            bogomips = Metric.missing(),
            features = Metric.missing(),
        )

        fun sampleLiveMetrics(): LiveMetrics = LiveMetrics(
            cpuLoad = Metric.available(0.37f),
            memoryUsed = Metric.available(0.61f),
            batteryLevel = Metric.available(0.82f),
            batteryTemperatureC = Metric.available(38.5f),
            storageUsed = Metric.available(0.74f),
            thermalStatus = Metric.available(ThermalStatus.NONE),
        )

        fun sampleGpuDetail(): GpuDetail = GpuDetail(
            vendor = Metric.available("ARM"),
            renderer = Metric.available("Mali-G715 MC10"),
            glVersion = Metric.available("OpenGL ES 3.2"),
            shadingLanguageVersion = Metric.available("OpenGL ES GLSL ES 3.20"),
            extensions = Metric.available(
                listOf(
                    "GL_EXT_texture_compression_astc_hdr",
                    "GL_KHR_debug",
                    "GL_OES_EGL_image_external",
                ),
            ),
            vulkanSupported = true,
            vulkanApiVersion = Metric.available("1.3"),
            vulkanDevices = Metric.available(listOf(VulkanDevice("Mali-G715 MC10", "1.3"))),
            currentFreqHz = Metric.available(800_000_000L),
            minFreqHz = Metric.available(300_000_000L),
            maxFreqHz = Metric.available(1_000_000_000L),
            utilization = Metric.available(0.42f),
        )

        fun emptyGpuDetail(): GpuDetail = GpuDetail(
            vendor = Metric.missing(),
            renderer = Metric.missing(),
            glVersion = Metric.missing(),
            shadingLanguageVersion = Metric.missing(),
            extensions = Metric.missing(),
            vulkanSupported = false,
            vulkanApiVersion = Metric.missing(),
            vulkanDevices = Metric.missing(),
            currentFreqHz = Metric.missing(),
            minFreqHz = Metric.missing(),
            maxFreqHz = Metric.missing(),
            utilization = Metric.missing(),
        )

        fun emptyLiveMetrics(): LiveMetrics = LiveMetrics(
            cpuLoad = Metric.missing(),
            memoryUsed = Metric.missing(),
            batteryLevel = Metric.missing(),
            batteryTemperatureC = Metric.missing(),
            storageUsed = Metric.missing(),
            thermalStatus = Metric.missing(),
        )

        fun sampleMemoryDetail(): MemoryDetail = MemoryDetail(
            totalBytes = Metric.available(12L * 1024 * 1024 * 1024),
            availableBytes = Metric.available(4_800_000_000L),
            usedBytes = Metric.available(7_200_000_000L),
            cachedBytes = Metric.available(3_100_000_000L),
            swapTotalBytes = Metric.available(4L * 1024 * 1024 * 1024),
            swapFreeBytes = Metric.available(2L * 1024 * 1024 * 1024),
            lowMemory = Metric.available(false),
            topProcesses = listOf(
                ProcessMemory(101, "dev.kholid.deviceinfo", 180_000_000L),
                ProcessMemory(102, "com.android.systemui", 145_000_000L),
            ),
        )

        fun sampleStorageDetail(): StorageDetail = StorageDetail(
            volumes = listOf(
                StorageVolumeInfo(
                    name = "Penyimpanan internal",
                    path = Metric.available("/storage/emulated/0"),
                    fsType = Metric.available("fuse"),
                    totalBytes = Metric.available(128_000_000_000L),
                    usedBytes = Metric.available(80_000_000_000L),
                    availableBytes = Metric.available(48_000_000_000L),
                    removable = false,
                    primary = true,
                ),
            ),
        )

        fun sampleDisplayDetail(): DisplayDetail = DisplayDetail(
            widthPx = Metric.available(1080),
            heightPx = Metric.available(2400),
            densityDpi = Metric.available(420),
            densityScale = Metric.available(2.625f),
            sizeInches = Metric.available(6.67f),
            activeRefreshRateHz = Metric.available(120f),
            supportedModes = listOf(
                DisplayModeInfo(1080, 2400, 60f, active = false),
                DisplayModeInfo(1080, 2400, 120f, active = true),
            ),
            hdrSupported = true,
            hdrTypes = listOf("HDR10", "HLG"),
            hasCutout = true,
            cutoutSummary = Metric.available("1 area (atas tengah)"),
        )

        fun sampleBatteryDetail(): BatteryDetail = BatteryDetail(
            levelPercent = Metric.available(82),
            temperatureC = Metric.available(34.5f),
            voltageMv = Metric.available(4120),
            currentUa = Metric.available(-380_000),
            status = Metric.available("Mengisi daya"),
            health = Metric.available("Baik"),
            technology = Metric.available("Li-ion"),
            designCapacityMah = Metric.available(5000),
            measuredCapacityMah = Metric.available(4720),
            cycleCount = Metric.available(120),
        )

        fun sampleBatteryHistory(): List<BatterySample> {
            val now = 1_700_000_000_000L
            return listOf(
                BatterySample(now - 3L * 24 * 3600_000L, 45, 31.0f, -250_000),
                BatterySample(now - 12L * 3600_000L, 68, 33.2f, -310_000),
                BatterySample(now - 30L * 60_000L, 78, 34.0f, -360_000),
                BatterySample(now, 82, 34.5f, -380_000),
            )
        }

        fun sampleThermalDetail(): ThermalDetail = ThermalDetail(
            status = Metric.available(ThermalStatus.NONE),
            headroom = Metric.available(0.85f),
            zones = listOf(
                ThermalZone("thermal_zone0", Metric.available("cpu-0-0"), Metric.available(38.2f)),
                ThermalZone("thermal_zone1", Metric.available("gpu-0"), Metric.available(37.5f)),
            ),
            warningActive = false,
        )

        fun sampleSensors(): List<SensorInfo> = listOf(
            SensorInfo("Accelerometer", "Bosch", 1, "Accelerometer", SensorCategory.MOTION, 78f, 0.01f, 0.2f),
            SensorInfo("Magnetometer", "AKM", 2, "Magnetic field", SensorCategory.POSITION, 4912f, 0.15f, 1.1f),
            SensorInfo("Light", "AMS", 5, "Light", SensorCategory.ENVIRONMENT, 40000f, 1f, 0.1f),
        )

        fun sampleCameras(): List<CameraInfo> = listOf(
            CameraInfo(
                id = "0",
                facing = CameraFacing.BACK,
                megapixel = Metric.available(50.1f),
                resolutionPx = Metric.available("8160 × 6144"),
                aperture = Metric.available(1.68f),
                focalLengthMm = Metric.available(6.9f),
                maxZoom = Metric.available(8.0f),
                hasFlash = Metric.available(true),
                hasOis = Metric.available(true),
                afModes = Metric.available(listOf("Auto", "Continuous Picture")),
            ),
            CameraInfo(
                id = "1",
                facing = CameraFacing.FRONT,
                megapixel = Metric.available(10.5f),
                resolutionPx = Metric.available("3840 × 2736"),
                aperture = Metric.available(2.2f),
                focalLengthMm = Metric.available(2.7f),
                maxZoom = Metric.available(2.0f),
                hasFlash = Metric.available(false),
                hasOis = Metric.available(false),
                afModes = Metric.available(listOf("Auto")),
            ),
        )

        fun sampleConnectivity(): ConnectivityInfo = ConnectivityInfo(
            wifiConnected = Metric.available(true),
            wifiSsid = Metric.available("HomeWiFi"),
            wifiIp = Metric.available("192.168.1.42"),
            wifiStandard = Metric.available("Wi-Fi 6"),
            wifiFrequencyMhz = Metric.available(5180),
            bluetoothSupported = true,
            bluetoothEnabled = Metric.available(true),
            bluetoothName = Metric.available("Pixel 8"),
            nfcSupported = true,
            nfcEnabled = Metric.available(true),
            irSupported = false,
            biometricStatus = Metric.available("Tersedia"),
            simOperator = Metric.available("Telkomsel"),
            simCountry = Metric.available("ID"),
            esimSupported = Metric.available(true),
        )

        fun sampleUsbDevices(): List<UsbDeviceInfo> = listOf(
            UsbDeviceInfo(
                deviceName = "/dev/bus/usb/001/002",
                productName = Metric.available("USB-C Audio"),
                manufacturer = Metric.available("Generic"),
                vendorId = 0x1234,
                productId = 0x5678,
                deviceClass = "Audio",
            ),
        )

        fun sampleAppPermissions(): List<AppPermissions> = listOf(
            AppPermissions(
                packageName = "dev.kholid.deviceinfo",
                appName = "DeviceInfo",
                isSystemApp = false,
                permissions = listOf(
                    GrantedPermission("android.permission.ACCESS_WIFI_STATE", PermissionCategory.NETWORK, true),
                    GrantedPermission("android.permission.ACCESS_FINE_LOCATION", PermissionCategory.LOCATION, false),
                ),
            ),
            AppPermissions(
                packageName = "com.android.systemui",
                appName = "System UI",
                isSystemApp = true,
                permissions = listOf(
                    GrantedPermission("android.permission.CAMERA", PermissionCategory.CAMERA_MIC, true),
                ),
            ),
        )

        fun sampleAppUsage(): List<AppUsage> = listOf(
            AppUsage("dev.kholid.deviceinfo", "DeviceInfo", 45 * 60_000L),
            AppUsage("com.android.chrome", "Chrome", 30 * 60_000L),
        )

        fun sampleNetworkUsage(): List<AppNetworkUsage> = listOf(
            AppNetworkUsage("com.android.chrome", "Chrome", 120_000_000L, 18_000_000L),
            AppNetworkUsage("dev.kholid.deviceinfo", "DeviceInfo", 0L, 0L),
        )

        fun sampleTaskManager(): TaskManagerSnapshot = TaskManagerSnapshot(
            processes = listOf(
                ProcessInfo(101, "dev.kholid.deviceinfo", 180_000_000L, "Foreground"),
                ProcessInfo(102, "com.android.systemui", 145_000_000L, "Persistent"),
            ),
            services = Metric.available(
                listOf(ServiceInfo("dev.kholid.deviceinfo", ".MonitorService")),
            ),
            limitedWithoutPrivilege = false,
        )

        fun sampleWakelocks(): WakelocksSnapshot = WakelocksSnapshot(
            wakelocks = Metric.available(
                listOf(WakelockInfo("AudioMix", "PARTIAL_WAKE_LOCK", "uid=1041")),
            ),
            alarms = Metric.available(
                listOf(AlarmInfo("com.google.android.gms", "RTC_WAKEUP")),
            ),
        )

        fun sampleLanScan(): LanScanResult = LanScanResult(
            scanning = false,
            devices = listOf(
                LanDevice("192.168.1.1", "50:C7:BF:11:22:33", "router.local", "TP-Link"),
                LanDevice("192.168.1.42", "00:1A:11:AA:BB:CC", "pixel.local", "Google"),
            ),
        )

        fun sampleNearbyWifi(): List<WifiNetwork> = listOf(
            WifiNetwork("HomeWiFi_5G", "aa:bb:cc:dd:ee:ff", 5180, 36, WifiBand.BAND_5_GHZ, -52, "WPA3"),
            WifiNetwork("Guest_2G", "11:22:33:44:55:66", 2437, 6, WifiBand.BAND_2_4_GHZ, -68, "WPA2"),
        )

        fun sampleGnss(): GnssInfo = GnssInfo(
            satellitesVisible = 14,
            satellitesUsed = 9,
            accuracyMeters = Metric.available(3.5f),
            ttffSeconds = Metric.available(1.8f),
            satellites = listOf(
                GnssSatellite(1, "GPS", 36.0f, true),
                GnssSatellite(12, "Galileo", 32.5f, true),
            ),
        )

        fun sampleLogs(): List<LogEntry> = listOf(
            LogEntry("12-11 10:00:00.100", 1000, LogLevel.INFO, "DeviceInfo", "Dashboard started"),
            LogEntry("12-11 10:00:01.200", 1000, LogLevel.WARN, "Thermal", "Temp 41.0 C"),
        )

        fun sampleManifests(): List<AppManifestInfo> = listOf(
            AppManifestInfo(
                packageName = "dev.kholid.deviceinfo",
                appName = "DeviceInfo",
                versionName = "0.1.0",
                activities = listOf(".MainActivity"),
                services = listOf(".MonitorService"),
                receivers = listOf(".WidgetReceiver"),
                permissions = listOf("android.permission.ACCESS_WIFI_STATE"),
            ),
        )

        fun sampleBenchmarkRuns(): List<BenchmarkRun> = listOf(
            BenchmarkRun(
                id = 1L,
                timestampMs = 1_700_000_000_000L,
                totalScore = 6950,
                categoryScores = mapOf(
                    BenchmarkCategory.CPU to 1750,
                    BenchmarkCategory.MEMORY to 1350,
                    BenchmarkCategory.DISK to 1600,
                    BenchmarkCategory.GPU to 2250,
                ),
                durationMs = 8_500L,
                maxTempC = 39.2f,
            ),
        )
    }
}
