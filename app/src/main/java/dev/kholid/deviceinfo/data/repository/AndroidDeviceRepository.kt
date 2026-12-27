package dev.kholid.deviceinfo.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.usage.NetworkStats
import android.app.usage.NetworkStatsManager
import android.app.usage.UsageStatsManager
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.hardware.ConsumerIrManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.HardwarePropertiesManager
import android.hardware.biometrics.BiometricManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.display.DisplayManager
import android.hardware.usb.UsbManager
import android.location.GnssStatus
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.nfc.NfcAdapter
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.Process
import android.os.StatFs
import android.os.SystemClock
import android.os.storage.StorageManager
import android.telephony.TelephonyManager
import android.telephony.euicc.EuiccManager
import android.util.DisplayMetrics
import android.view.Display
import androidx.core.content.ContextCompat
import dev.kholid.deviceinfo.core.shell.ProcessShellExecutor
import dev.kholid.deviceinfo.core.shell.ShellExecutor
import dev.kholid.deviceinfo.data.SystemPropertyReader
import dev.kholid.deviceinfo.data.local.AppUsageStore
import dev.kholid.deviceinfo.data.local.BatterySampleStore
import dev.kholid.deviceinfo.data.local.BenchmarkRunStore
import dev.kholid.deviceinfo.data.local.DailyAppUsageRecord
import dev.kholid.deviceinfo.data.local.SqliteAppUsageStore
import dev.kholid.deviceinfo.data.local.SqliteBatterySampleStore
import dev.kholid.deviceinfo.data.local.SqliteBenchmarkRunStore
import dev.kholid.deviceinfo.data.system.RawAppUsage
import dev.kholid.deviceinfo.data.system.RawNetworkBucket
import dev.kholid.deviceinfo.data.system.aggregateAppUsage
import dev.kholid.deviceinfo.data.system.aggregateNetworkUsage
import dev.kholid.deviceinfo.data.system.usageWindowMillis
import dev.kholid.deviceinfo.data.system.CpuPolicyReading
import dev.kholid.deviceinfo.data.system.CpuTimes
import dev.kholid.deviceinfo.data.system.GlInfo
import dev.kholid.deviceinfo.data.system.formatVulkanVersion
import dev.kholid.deviceinfo.data.system.highestSupportedVulkanVersion
import dev.kholid.deviceinfo.data.system.parseDumpsysAlarms
import dev.kholid.deviceinfo.data.system.parseDumpsysPowerWakelocks
import dev.kholid.deviceinfo.data.system.parseDumpsysServices
import dev.kholid.deviceinfo.data.system.parseFrequencyKHz
import dev.kholid.deviceinfo.data.system.parseLogcatLines
import dev.kholid.deviceinfo.data.system.parsePerCoreCpuTimes
import dev.kholid.deviceinfo.data.system.estimateFullCapacityMah
import dev.kholid.deviceinfo.data.system.parsePowerSupplySysfs
import dev.kholid.deviceinfo.data.system.parseProcCpuInfo
import dev.kholid.deviceinfo.data.system.parseRelatedCpus
import dev.kholid.deviceinfo.data.system.selectPrivilegeMode
import dev.kholid.deviceinfo.data.system.RawCamera
import dev.kholid.deviceinfo.data.system.RawConnectivity
import dev.kholid.deviceinfo.data.system.RawDisplay
import dev.kholid.deviceinfo.data.system.RawDisplayMode
import dev.kholid.deviceinfo.data.system.RawSensor
import dev.kholid.deviceinfo.data.system.RawStorageVolume
import dev.kholid.deviceinfo.data.system.RawUsbDevice
import dev.kholid.deviceinfo.data.system.buildExportDocument
import dev.kholid.deviceinfo.data.system.categorizePermission
import dev.kholid.deviceinfo.data.system.computeTotalBenchmarkScore
import dev.kholid.deviceinfo.data.system.constellationName
import dev.kholid.deviceinfo.data.system.cpuLoad
import dev.kholid.deviceinfo.data.system.estimateLoadFromFreq
import dev.kholid.deviceinfo.data.system.frequencyToBand
import dev.kholid.deviceinfo.data.system.frequencyToChannel
import dev.kholid.deviceinfo.data.system.isThermalWarningActive
import dev.kholid.deviceinfo.data.system.mapRawCamera
import dev.kholid.deviceinfo.data.system.mapRawConnectivity
import dev.kholid.deviceinfo.data.system.mapRawDisplay
import dev.kholid.deviceinfo.data.system.mapRawGnss
import dev.kholid.deviceinfo.data.system.mapRawSensor
import dev.kholid.deviceinfo.data.system.mapRawStorageVolume
import dev.kholid.deviceinfo.data.system.mapRawUsbDevice
import dev.kholid.deviceinfo.data.system.lookupOuiVendor
import dev.kholid.deviceinfo.data.system.parseCpuTimes
import dev.kholid.deviceinfo.data.system.parsePingLatencyMs
import dev.kholid.deviceinfo.data.system.parseProcMemInfo
import dev.kholid.deviceinfo.data.system.parseProcNetArp
import dev.kholid.deviceinfo.data.system.parseThermalZones
import dev.kholid.deviceinfo.data.system.probeGlEs
import dev.kholid.deviceinfo.data.system.readGpuSysfs
import dev.kholid.deviceinfo.data.system.runCpuWorkload
import dev.kholid.deviceinfo.data.system.runDiskWorkload
import dev.kholid.deviceinfo.data.system.runGpuWorkload
import dev.kholid.deviceinfo.data.system.runMemoryWorkload
import dev.kholid.deviceinfo.data.system.sanitizeHost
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
import dev.kholid.deviceinfo.domain.model.CameraInfo
import dev.kholid.deviceinfo.domain.model.ConnectivityInfo
import dev.kholid.deviceinfo.domain.model.CpuCluster
import dev.kholid.deviceinfo.domain.model.CpuClusterType
import dev.kholid.deviceinfo.domain.model.CpuCore
import dev.kholid.deviceinfo.domain.model.CpuDetail
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import dev.kholid.deviceinfo.domain.model.DisplayDetail
import dev.kholid.deviceinfo.domain.model.ExportDocument
import dev.kholid.deviceinfo.domain.model.ExportFormat
import dev.kholid.deviceinfo.domain.model.GnssInfo
import dev.kholid.deviceinfo.domain.model.GnssSatellite
import dev.kholid.deviceinfo.domain.model.GpuDetail
import dev.kholid.deviceinfo.domain.model.LanDevice
import dev.kholid.deviceinfo.domain.model.LanScanResult
import dev.kholid.deviceinfo.domain.model.LiveMetrics
import dev.kholid.deviceinfo.domain.model.LogEntry
import dev.kholid.deviceinfo.domain.model.LogcatFilter
import dev.kholid.deviceinfo.domain.model.GrantedPermission
import dev.kholid.deviceinfo.domain.model.MemoryDetail
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.NetworkProbeRequest
import dev.kholid.deviceinfo.domain.model.NetworkProbeResult
import dev.kholid.deviceinfo.domain.model.NetworkProbeType
import dev.kholid.deviceinfo.domain.model.PrivilegeMode
import dev.kholid.deviceinfo.domain.model.PrivilegeStatus
import dev.kholid.deviceinfo.domain.model.ProcessInfo
import dev.kholid.deviceinfo.domain.model.ProcessMemory
import dev.kholid.deviceinfo.domain.model.SensorInfo
import dev.kholid.deviceinfo.domain.model.SensorReading
import dev.kholid.deviceinfo.domain.model.StorageDetail
import dev.kholid.deviceinfo.domain.model.TaskManagerSnapshot
import dev.kholid.deviceinfo.domain.model.ThermalDetail
import dev.kholid.deviceinfo.domain.model.ThermalStatus
import dev.kholid.deviceinfo.domain.model.UsbDeviceInfo
import dev.kholid.deviceinfo.domain.model.UsageTimeRange
import dev.kholid.deviceinfo.domain.model.VulkanDevice
import dev.kholid.deviceinfo.domain.model.WakelocksSnapshot
import dev.kholid.deviceinfo.domain.model.WifiNetwork
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import java.io.File
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    private val cpuSysfs: File = File("/sys/devices/system/cpu"),
    private val cpuInfoReader: () -> String? = {
        runCatching { File("/proc/cpuinfo").readText() }.getOrNull()
    },
    private val coreTimesReader: () -> Map<Int, CpuTimes> = {
        runCatching { parsePerCoreCpuTimes(File("/proc/stat").readText()) }.getOrDefault(emptyMap())
    },
    private val glProbe: () -> GlInfo? = ::probeGlEs,
    private val sysfsReadFile: (String) -> String? = { path ->
        runCatching {
            File(path).takeIf { it.isFile && it.canRead() }?.readText()?.trim()
        }.getOrNull()?.takeIf { it.isNotEmpty() }
    },
    private val vulkanSupported: (Int) -> Boolean = { version ->
        context.packageManager.hasSystemFeature(
            PackageManager.FEATURE_VULKAN_HARDWARE_VERSION,
            version,
        )
    },
    private val batteryStore: BatterySampleStore = SqliteBatterySampleStore(context),
    private val wallClockMillis: () -> Long = System::currentTimeMillis,
    private val usageStore: AppUsageStore = SqliteAppUsageStore(context),
    private val shellExecutor: ShellExecutor = ProcessShellExecutor(),
    private val benchmarkRunStore: BenchmarkRunStore = SqliteBenchmarkRunStore(context),
) : DeviceRepository {

    override fun deviceIdentity(): Flow<DeviceIdentity> = flow {
        emit(loadIdentity())
    }.flowOn(ioDispatcher)

    override fun liveMetrics(): Flow<LiveMetrics> = flow {
        var previous = cpuTimesReader()
        var previousUsages = cpuUsages()
        // Emisi langsung: baterai/RAM/storage/suhu terbaca seketika,
        // beban CPU memakai estimasi frekuensi pada snapshot pertama
        // dan delta asli menyusul sampel berikutnya. Tanpa ini
        // dashboard menunggu satu interval penuh sebelum menggambar.
        emit(snapshot(previous, previous, previousUsages, previousUsages))
        var nextSampleAt = elapsedRealtime()
        while (currentCoroutineContext().isActive) {
            nextSampleAt += sampleIntervalMillis
            delay((nextSampleAt - elapsedRealtime()).coerceAtLeast(0L))
            val current = cpuTimesReader()
            val usages = cpuUsages()
            emit(snapshot(previous, current, previousUsages, usages))
            previous = current
            previousUsages = usages
        }
    }.flowOn(ioDispatcher)

    /**
     * Beban per core dari HardwarePropertiesManager. Di kebanyakan perangkat
     * butuh izin istimewa dan melempar SecurityException; di sebagian OEM
     * terbaca. Selalu dibungkus runCatching.
     */
    private fun cpuUsages(): List<Pair<Long, Long>> = runCatching {
        val manager = context.getSystemService(HardwarePropertiesManager::class.java)
            ?: return emptyList()
        manager.cpuUsages.orEmpty().map { it.active to it.total }
    }.getOrDefault(emptyList())

    override fun cpuDetail(): Flow<CpuDetail> = flow {
        val info = cpuInfoReader()?.let(::parseProcCpuInfo)
        var previous = coreTimesReader()
        // Emisi langsung agar grid frekuensi tampil seketika; beban per
        // core menyusul pada sampel berikutnya (butuh delta interval).
        emit(cpuSnapshot(info = info, policies = readPolicies(), previous = previous, current = previous))
        var nextSampleAt = elapsedRealtime()
        while (currentCoroutineContext().isActive) {
            // Delay first, then sample: the load is a delta over the interval,
            // so sampling immediately after `previous` would divide by a
            // near-zero delta and spike to 0% or 100% on first paint.
            nextSampleAt += sampleIntervalMillis
            delay((nextSampleAt - elapsedRealtime()).coerceAtLeast(0L))
            val current = coreTimesReader()
            emit(cpuSnapshot(info = info, policies = readPolicies(), previous = previous, current = current))
            previous = current
        }
    }.flowOn(ioDispatcher)

    override fun gpuDetail(): Flow<GpuDetail> = flow {
        // EGL probing needs a GL context and is comparatively expensive,
        // so it runs once; only the cheap sysfs freq/util reads repeat.
        val gl = glProbe()
        val vulkanVersion = highestSupportedVulkanVersion(vulkanSupported)
        var nextSampleAt = elapsedRealtime()
        while (currentCoroutineContext().isActive) {
            emit(gpuSnapshot(gl = gl, vulkanVersion = vulkanVersion))
            nextSampleAt += sampleIntervalMillis
            delay((nextSampleAt - elapsedRealtime()).coerceAtLeast(0L))
        }
    }.flowOn(ioDispatcher)

    override fun memoryDetail(): Flow<MemoryDetail> = flow {
        var nextSampleAt = elapsedRealtime()
        while (currentCoroutineContext().isActive) {
            emit(memorySnapshot())
            nextSampleAt += sampleIntervalMillis
            delay((nextSampleAt - elapsedRealtime()).coerceAtLeast(0L))
        }
    }.flowOn(ioDispatcher)

    override fun storageDetail(): Flow<StorageDetail> = flow {
        emit(storageSnapshot())
    }.flowOn(ioDispatcher)

    override fun displayDetail(): Flow<DisplayDetail> = flow {
        emit(displaySnapshot())
    }.flowOn(ioDispatcher)

    override fun batteryDetail(): Flow<BatteryDetail> = flow {
        var lastPersistedAt = 0L
        var nextSampleAt = elapsedRealtime()
        while (currentCoroutineContext().isActive) {
            val detail = batterySnapshot()
            emit(detail)
            val nowWall = wallClockMillis()
            if (nowWall - lastPersistedAt >= 60_000L) {
                val lvl = detail.levelPercent.value
                val temp = detail.temperatureC.value
                if (lvl != null && temp != null) {
                    runCatching {
                        batteryStore.insert(
                            BatterySample(
                                timestampMs = nowWall,
                                levelPercent = lvl,
                                temperatureC = temp,
                                currentUa = detail.currentUa.value ?: 0,
                            ),
                        )
                        batteryStore.deleteOlderThan(nowWall - BatteryTimeRange.SEVEN_DAYS.durationMs)
                    }
                    lastPersistedAt = nowWall
                }
            }
            nextSampleAt += sampleIntervalMillis
            delay((nextSampleAt - elapsedRealtime()).coerceAtLeast(0L))
        }
    }.flowOn(ioDispatcher)

    override fun batteryHistory(range: BatteryTimeRange): Flow<List<BatterySample>> {
        val sinceMs = wallClockMillis() - range.durationMs
        return batteryStore.observeSince(sinceMs).flowOn(ioDispatcher)
    }

    override fun thermalDetail(): Flow<ThermalDetail> = flow {
        var nextSampleAt = elapsedRealtime()
        while (currentCoroutineContext().isActive) {
            emit(thermalSnapshot())
            nextSampleAt += sampleIntervalMillis
            delay((nextSampleAt - elapsedRealtime()).coerceAtLeast(0L))
        }
    }.flowOn(ioDispatcher)

    override fun sensors(): Flow<List<SensorInfo>> = flow {
        val sm = context.getSystemService(SensorManager::class.java)
        val list = runCatching {
            sm?.getSensorList(Sensor.TYPE_ALL).orEmpty().map { sensor ->
                mapRawSensor(
                    RawSensor(
                        name = sensor.name,
                        vendor = sensor.vendor,
                        type = sensor.type,
                        stringType = sensor.stringType,
                        maxRange = sensor.maximumRange,
                        resolution = sensor.resolution,
                        powerMa = sensor.power,
                    ),
                )
            }
        }.getOrDefault(emptyList())
        emit(list)
    }.flowOn(ioDispatcher)

    override fun sensorReadings(type: Int): Flow<SensorReading> = callbackFlow {
        val sm = context.getSystemService(SensorManager::class.java)
        val sensor = sm?.getDefaultSensor(type)
        if (sm == null || sensor == null) {
            close()
            return@callbackFlow
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                trySend(
                    SensorReading(
                        type = event.sensor.type,
                        values = event.values.toList(),
                        timestampNs = event.timestamp,
                    ),
                )
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        awaitClose { sm.unregisterListener(listener) }
    }

    override fun cameras(): Flow<List<CameraInfo>> = flow {
        val cm = context.getSystemService(CameraManager::class.java)
        val list = runCatching {
            cm?.cameraIdList.orEmpty().map { id ->
                val chars = cm?.getCameraCharacteristics(id)
                val size = chars?.get(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE)
                val apertures = chars?.get(CameraCharacteristics.LENS_INFO_AVAILABLE_APERTURES)
                val focals = chars?.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
                val oisModes = chars?.get(CameraCharacteristics.LENS_INFO_AVAILABLE_OPTICAL_STABILIZATION)
                val afModes = (chars?.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES) ?: intArrayOf())
                    .toList()
                    .mapNotNull { mode ->
                        when (mode) {
                            CameraCharacteristics.CONTROL_AF_MODE_OFF -> "Off"
                            CameraCharacteristics.CONTROL_AF_MODE_AUTO -> "Auto"
                            CameraCharacteristics.CONTROL_AF_MODE_MACRO -> "Macro"
                            CameraCharacteristics.CONTROL_AF_MODE_CONTINUOUS_VIDEO -> "Continuous Video"
                            CameraCharacteristics.CONTROL_AF_MODE_CONTINUOUS_PICTURE -> "Continuous Picture"
                            CameraCharacteristics.CONTROL_AF_MODE_EDOF -> "EDOF"
                            else -> null
                        }
                    }
                mapRawCamera(
                    RawCamera(
                        id = id,
                        lensFacing = chars?.get(CameraCharacteristics.LENS_FACING),
                        pixelWidth = size?.width,
                        pixelHeight = size?.height,
                        aperture = apertures?.firstOrNull(),
                        focalLengthMm = focals?.firstOrNull(),
                        maxZoom = chars?.get(CameraCharacteristics.SCALER_AVAILABLE_MAX_DIGITAL_ZOOM),
                        flashAvailable = chars?.get(CameraCharacteristics.FLASH_INFO_AVAILABLE),
                        oisSupported = oisModes?.any {
                            it == CameraCharacteristics.LENS_OPTICAL_STABILIZATION_MODE_ON
                        },
                        afModes = afModes,
                    ),
                )
            }
        }.getOrDefault(emptyList())
        emit(list)
    }.flowOn(ioDispatcher)

    @Suppress("DEPRECATION")
    @SuppressLint("MissingPermission")
    override fun connectivity(): Flow<ConnectivityInfo> = flow {
        val hasLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val hasBt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        val hasPhone = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE,
        ) == PackageManager.PERMISSION_GRANTED

        val cm = context.getSystemService(ConnectivityManager::class.java)
        val network = cm?.activeNetwork
        val caps = network?.let { cm.getNetworkCapabilities(it) }
        val wifiConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ?: false
        val linkProps = network?.let { cm.getLinkProperties(it) }
        val wifiIp = if (wifiConnected) {
            linkProps?.linkAddresses?.firstOrNull { !it.address.isLoopbackAddress }?.address?.hostAddress
        } else {
            null
        }
        val wm = context.applicationContext.getSystemService(WifiManager::class.java)
        val wifiInfo: WifiInfo? = runCatching { wm?.connectionInfo }.getOrNull()
        val wifiStd = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            when (wifiInfo?.wifiStandard) {
                4 -> "Wi-Fi 4 (802.11n)"
                5 -> "Wi-Fi 5 (802.11ac)"
                6 -> "Wi-Fi 6 (802.11ax)"
                8 -> "Wi-Fi 7 (802.11be)"
                else -> null
            }
        } else {
            null
        }

        val btManager = context.getSystemService(BluetoothManager::class.java)
        val btAdapter = btManager?.adapter
        val btSupported = context.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH)
        val btName = if (hasBt) runCatching { btAdapter?.name }.getOrNull() else null

        val nfcAdapter = runCatching { NfcAdapter.getDefaultAdapter(context) }.getOrNull()
        val nfcSupported = context.packageManager.hasSystemFeature(PackageManager.FEATURE_NFC)
        val irManager = context.getSystemService(ConsumerIrManager::class.java)
        val irSupported = runCatching { irManager?.hasIrEmitter() == true }.getOrDefault(false)

        val biometricStatus = runCatching {
            val bm = context.getSystemService(BiometricManager::class.java)
            val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                bm?.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
            } else {
                null
            }
            when (result) {
                BiometricManager.BIOMETRIC_SUCCESS -> "Tersedia & terdaftar"
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> "Tersedia (belum terdaftar)"
                BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> "Tidak tersedia"
                else -> null
            }
        }.getOrNull()

        val tm = context.getSystemService(TelephonyManager::class.java)
        val euicc = context.getSystemService(EuiccManager::class.java)

        emit(
            mapRawConnectivity(
                RawConnectivity(
                    wifiConnected = wifiConnected,
                    wifiSsid = wifiInfo?.ssid,
                    wifiIp = wifiIp,
                    wifiStandard = wifiStd,
                    wifiFrequencyMhz = wifiInfo?.frequency,
                    hasLocationPermission = hasLocation,
                    bluetoothSupported = btSupported,
                    bluetoothEnabled = runCatching { btAdapter?.isEnabled }.getOrNull(),
                    bluetoothName = btName,
                    hasBluetoothPermission = hasBt,
                    nfcSupported = nfcSupported,
                    nfcEnabled = runCatching { nfcAdapter?.isEnabled }.getOrNull(),
                    irSupported = irSupported,
                    biometricStatus = biometricStatus,
                    simOperator = runCatching { tm?.simOperatorName }.getOrNull(),
                    simCountry = runCatching { tm?.simCountryIso?.uppercase() }.getOrNull(),
                    esimSupported = runCatching { euicc?.isEnabled }.getOrNull(),
                    hasPhoneStatePermission = hasPhone),
            ),
        )
    }.flowOn(ioDispatcher)

    override fun usbDevices(): Flow<List<UsbDeviceInfo>> = flow {
        val um = context.getSystemService(UsbManager::class.java)
        val devices = runCatching {
            um?.deviceList?.values.orEmpty().map { device ->
                mapRawUsbDevice(
                    RawUsbDevice(
                        deviceName = device.deviceName,
                        productName = device.productName,
                        manufacturer = device.manufacturerName,
                        vendorId = device.vendorId,
                        productId = device.productId,
                        deviceClassCode = device.deviceClass,
                    ),
                )
            }
        }.getOrDefault(emptyList())
        emit(devices)
    }.flowOn(ioDispatcher)

    @Suppress("DEPRECATION")
    override fun permissionsAudit(): Flow<List<AppPermissions>> = flow {
        val pm = context.packageManager
        val packages = runCatching {
            pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
        }.getOrDefault(emptyList())
        val mapped = packages.mapNotNull { pkg ->
            val requested = pkg.requestedPermissions ?: return@mapNotNull null
            val flags = pkg.requestedPermissionsFlags ?: IntArray(requested.size)
            val perms = requested.mapIndexed { index, name ->
                val granted = index < flags.size &&
                    (flags[index] and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
                GrantedPermission(
                    name = name,
                    category = categorizePermission(name),
                    granted = granted,
                )
            }
            val appInfo = pkg.applicationInfo
            val isSystem = appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val label = appInfo?.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg.packageName }
            AppPermissions(
                packageName = pkg.packageName,
                appName = label,
                isSystemApp = isSystem,
                permissions = perms,
            )
        }.sortedBy { it.appName.lowercase() }
        emit(mapped)
    }.flowOn(ioDispatcher)

    override fun screenTime(range: UsageTimeRange): Flow<Metric<List<AppUsage>>> = flow {
        if (!hasUsageAccess()) {
            emit(Metric.missing(DataStatus.PermissionRequired))
            return@flow
        }
        val usm = context.getSystemService(UsageStatsManager::class.java)
        val pm = context.packageManager
        val (startMs, endMs) = usageWindowMillis(wallClockMillis(), range)
        val stats = runCatching {
            usm?.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startMs, endMs).orEmpty()
        }.getOrDefault(emptyList())
        val raw = stats.map { stat ->
            val label = runCatching {
                pm.getApplicationInfo(stat.packageName, 0).loadLabel(pm).toString()
            }.getOrDefault(stat.packageName)
            RawAppUsage(
                packageName = stat.packageName,
                appName = label,
                foregroundTimeMs = stat.totalTimeInForeground,
            )
        }
        val aggregated = aggregateAppUsage(raw)
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(endMs))
        runCatching {
            usageStore.upsertAll(
                aggregated.map {
                    DailyAppUsageRecord(dateKey, it.packageName, it.appName, it.foregroundTimeMs)
                },
            )
        }
        emit(Metric.available(aggregated))
    }.flowOn(ioDispatcher)

    @Suppress("DEPRECATION")
    override fun networkUsage(range: UsageTimeRange): Flow<Metric<List<AppNetworkUsage>>> = flow {
        if (!hasUsageAccess()) {
            emit(Metric.missing(DataStatus.PermissionRequired))
            return@flow
        }
        val nsm = context.getSystemService(NetworkStatsManager::class.java)
        val pm = context.packageManager
        val (startMs, endMs) = usageWindowMillis(wallClockMillis(), range)
        val buckets = mutableListOf<RawNetworkBucket>()
        listOf(
            android.net.ConnectivityManager.TYPE_WIFI,
            android.net.ConnectivityManager.TYPE_MOBILE,
        ).forEach { netType ->
            runCatching {
                val stats = nsm?.querySummary(netType, null, startMs, endMs) ?: return@runCatching
                val bucket = NetworkStats.Bucket()
                while (stats.hasNextBucket()) {
                    stats.getNextBucket(bucket)
                    val pkg = pm.getPackagesForUid(bucket.uid)?.firstOrNull() ?: "uid:${bucket.uid}"
                    val label = runCatching {
                        pm.getApplicationInfo(pkg, 0).loadLabel(pm).toString()
                    }.getOrDefault(pkg)
                    buckets.add(RawNetworkBucket(pkg, label, bucket.rxBytes, bucket.txBytes))
                }
                stats.close()
            }
        }
        emit(Metric.available(aggregateNetworkUsage(buckets)))
    }.flowOn(ioDispatcher)

    @Suppress("DEPRECATION")
    private fun hasUsageAccess(): Boolean = runCatching {
        val appOps = context.getSystemService(AppOpsManager::class.java) ?: return false
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        )
        mode == AppOpsManager.MODE_ALLOWED
    }.getOrDefault(false)

    override fun privilegeStatus(): Flow<PrivilegeStatus> = flow {
        emit(detectPrivilege())
    }.flowOn(ioDispatcher)

    override fun processes(): Flow<TaskManagerSnapshot> = flow {
        val priv = detectPrivilege()
        val am = context.getSystemService(ActivityManager::class.java)
        val procs = runCatching {
            val running = am?.runningAppProcesses.orEmpty()
            if (running.isEmpty()) return@runCatching emptyList()
            val pids = running.map { it.pid }.toIntArray()
            val memInfos = am?.getProcessMemoryInfo(pids).orEmpty()
            running.zip(memInfos) { proc, info ->
                val imp = when (proc.importance) {
                    ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND -> "Foreground"
                    ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE -> "Visible"
                    ActivityManager.RunningAppProcessInfo.IMPORTANCE_SERVICE -> "Service"
                    else -> "Background"
                }
                ProcessInfo(
                    pid = proc.pid,
                    name = proc.processName.orEmpty().ifBlank { "pid:${proc.pid}" },
                    rssBytes = info.totalPss.toLong() * 1024L,
                    importance = imp,
                )
            }.sortedByDescending { it.rssBytes }
        }.getOrDefault(emptyList())

        val services = if (priv.mode == PrivilegeMode.NONE) {
            Metric.missing(DataStatus.PrivilegeRequired)
        } else {
            val cmd = if (priv.mode == PrivilegeMode.ROOT) {
                "su -c 'dumpsys activity services'"
            } else {
                "dumpsys activity services"
            }
            val res = shellExecutor.run(cmd)
            if (res.exitCode == 0) {
                Metric.available(parseDumpsysServices(res.output))
            } else {
                Metric.missing(DataStatus.PrivilegeRequired)
            }
        }
        emit(
            TaskManagerSnapshot(
                processes = procs,
                services = services,
                limitedWithoutPrivilege = priv.mode == PrivilegeMode.NONE,
            ),
        )
    }.flowOn(ioDispatcher)

    override fun wakelocks(): Flow<WakelocksSnapshot> = flow {
        val priv = detectPrivilege()
        if (priv.mode == PrivilegeMode.NONE) {
            emit(
                WakelocksSnapshot(
                    wakelocks = Metric.missing(DataStatus.PrivilegeRequired),
                    alarms = Metric.missing(DataStatus.PrivilegeRequired),
                ),
            )
            return@flow
        }
        val powerCmd = if (priv.mode == PrivilegeMode.ROOT) "su -c 'dumpsys power'" else "dumpsys power"
        val alarmCmd = if (priv.mode == PrivilegeMode.ROOT) "su -c 'dumpsys alarm'" else "dumpsys alarm"
        val powerRes = shellExecutor.run(powerCmd)
        val alarmRes = shellExecutor.run(alarmCmd)
        emit(
            WakelocksSnapshot(
                wakelocks = if (powerRes.exitCode == 0) {
                    Metric.available(parseDumpsysPowerWakelocks(powerRes.output))
                } else {
                    Metric.missing(DataStatus.PrivilegeRequired)
                },
                alarms = if (alarmRes.exitCode == 0) {
                    Metric.available(parseDumpsysAlarms(alarmRes.output))
                } else {
                    Metric.missing(DataStatus.PrivilegeRequired)
                },
            ),
        )
    }.flowOn(ioDispatcher)

    private fun detectPrivilege(): PrivilegeStatus {
        val shizukuInstalled = runCatching {
            context.packageManager.getPackageInfo("moe.shizuku.privileged.api", 0)
            true
        }.getOrDefault(false)
        val rootAvailable = runCatching {
            listOf("/system/bin/su", "/system/xbin/su", "/sbin/su").any { File(it).exists() }
        }.getOrDefault(false)
        return PrivilegeStatus(
            mode = selectPrivilegeMode(shizukuAvailable = shizukuInstalled, rootAvailable = rootAvailable),
            shizukuAvailable = shizukuInstalled,
            rootAvailable = rootAvailable,
        )
    }

    override fun scanLan(): Flow<LanScanResult> = flow {
        emit(LanScanResult(scanning = true, devices = emptyList()))
        val arpEntries = runCatching {
            parseProcNetArp(File("/proc/net/arp").readText())
        }.getOrDefault(emptyList())

        val devices = LinkedHashMap<String, LanDevice>()
        arpEntries.forEach { (ip, mac) ->
            val host = runCatching { InetAddress.getByName(ip).canonicalHostName }
                .getOrNull()?.takeIf { it != ip }
            devices[ip] = LanDevice(
                ip = ip,
                mac = mac,
                hostname = host,
                vendor = lookupOuiVendor(mac),
            )
        }
        emit(LanScanResult(scanning = true, devices = devices.values.toList()))

        val prefix = devices.keys.firstOrNull()?.substringBeforeLast('.')
        if (prefix != null) {
            for (i in 1..254) {
                if (!currentCoroutineContext().isActive) break
                val ip = "$prefix.$i"
                if (devices.containsKey(ip)) continue
                val reachable = runCatching { InetAddress.getByName(ip).isReachable(120) }
                    .getOrDefault(false)
                if (reachable) {
                    val host = runCatching { InetAddress.getByName(ip).canonicalHostName }
                        .getOrNull()?.takeIf { it != ip }
                    devices[ip] = LanDevice(ip = ip, mac = null, hostname = host, vendor = null)
                    emit(LanScanResult(scanning = true, devices = devices.values.toList()))
                }
            }
        }
        emit(LanScanResult(scanning = false, devices = devices.values.toList()))
    }.flowOn(ioDispatcher)

    override suspend fun networkProbe(request: NetworkProbeRequest): NetworkProbeResult =
        withContext(ioDispatcher) {
            val host = sanitizeHost(request.host)
                ?: return@withContext NetworkProbeResult(false, "Host tidak valid")
            val started = elapsedRealtime()
            when (request.type) {
                NetworkProbeType.PING -> {
                    val res = shellExecutor.run("ping -c 3 -W 2 $host")
                    val latency = parsePingLatencyMs(res.output)
                    NetworkProbeResult(
                        success = res.exitCode == 0,
                        output = res.output.ifBlank { "Timeout / tidak ada respons" },
                        latencyMs = latency,
                    )
                }
                NetworkProbeType.TRACEROUTE -> {
                    val sb = StringBuilder()
                    for (ttl in 1..8) {
                        if (!currentCoroutineContext().isActive) break
                        val res = shellExecutor.run("ping -c 1 -t $ttl -W 1 $host")
                        val line = res.output.lineSequence()
                            .firstOrNull { it.contains("From ") || it.contains("bytes from") }
                            ?: "$ttl: *"
                        sb.appendLine("$ttl: $line")
                        if (res.exitCode == 0) break
                    }
                    NetworkProbeResult(true, sb.toString().trim(), elapsedRealtime() - started)
                }
                NetworkProbeType.DNS_LOOKUP -> {
                    runCatching {
                        val addrs = InetAddress.getAllByName(host)
                        val out = addrs.joinToString("\n") { "${it.hostAddress} (${it.canonicalHostName})" }
                        NetworkProbeResult(true, out, elapsedRealtime() - started)
                    }.getOrElse { err ->
                        NetworkProbeResult(false, err.message ?: "DNS lookup gagal")
                    }
                }
                NetworkProbeType.TCP_PORT -> {
                    runCatching {
                        Socket().use { socket ->
                            socket.connect(InetSocketAddress(host, request.port), request.timeoutMs)
                        }
                        val ms = elapsedRealtime() - started
                        NetworkProbeResult(true, "Port ${request.port} terbuka (${ms} ms)", ms)
                    }.getOrElse { err ->
                        NetworkProbeResult(false, "Port ${request.port} tertutup/timeout: ${err.message}")
                    }
                }
            }
        }

    @Suppress("DEPRECATION")
    @SuppressLint("MissingPermission")
    override fun nearbyWifi(): Flow<Metric<List<WifiNetwork>>> = callbackFlow {
        val hasLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasLocation) {
            trySend(Metric.missing(DataStatus.PermissionRequired))
            close()
            return@callbackFlow
        }
        val wm = context.applicationContext.getSystemService(WifiManager::class.java)
        if (wm == null) {
            trySend(Metric.missing())
            close()
            return@callbackFlow
        }
        fun currentNetworks(): List<WifiNetwork> {
            val results = runCatching { wm.scanResults.orEmpty() }.getOrDefault(emptyList())
            return results.map { sr ->
                val ssid = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    sr.wifiSsid?.toString()?.trim('"').orEmpty()
                } else {
                    sr.SSID.orEmpty()
                }.ifBlank { "<Tersembunyi>" }
                WifiNetwork(
                    ssid = ssid,
                    bssid = sr.BSSID.orEmpty(),
                    frequencyMhz = sr.frequency,
                    channel = frequencyToChannel(sr.frequency),
                    band = frequencyToBand(sr.frequency),
                    rssiDbm = sr.level,
                    security = sr.capabilities.orEmpty().ifBlank { "Open" },
                )
            }.sortedByDescending { it.rssiDbm }
        }
        var delivered = false
        fun deliver() {
            if (delivered) return
            delivered = true
            trySend(Metric.available(currentNetworks()))
            close()
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context, intent: Intent) {
                // EXTRA_RESULTS_UPDATED false means the scan failed or was
                // throttled; scanResults then holds the previous (stale)
                // results, which we still deliver rather than nothing.
                deliver()
            }
        }
        val filter = IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
        val scanStarted = runCatching { wm.startScan() }.getOrDefault(false)
        if (!scanStarted) {
            // Throttled or Wi-Fi off: no broadcast is guaranteed, so fall
            // back to the last known results immediately.
            deliver()
        } else {
            launch {
                delay(15_000L)
                deliver()
            }
        }
        awaitClose { runCatching { context.unregisterReceiver(receiver) } }
    }.flowOn(ioDispatcher)

    @Suppress("DEPRECATION")
    @SuppressLint("MissingPermission")
    override fun gnssStatus(): Flow<Metric<GnssInfo>> = callbackFlow {
        val hasLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasLocation) {
            trySend(Metric.missing(DataStatus.PermissionRequired))
            close()
            return@callbackFlow
        }
        val lm = context.getSystemService(LocationManager::class.java)
        if (lm == null) {
            trySend(Metric.missing())
            close()
            return@callbackFlow
        }
        var lastAccuracy: Float? = null
        var lastTtffMs: Int? = null
        var lastSatellites: List<GnssSatellite> = emptyList()

        val gnssCallback = object : GnssStatus.Callback() {
            override fun onSatelliteStatusChanged(status: GnssStatus) {
                val list = (0 until status.satelliteCount).map { i ->
                    GnssSatellite(
                        svid = status.getSvid(i),
                        constellation = constellationName(status.getConstellationType(i)),
                        cn0DbHz = status.getCn0DbHz(i),
                        usedInFix = status.usedInFix(i),
                    )
                }
                lastSatellites = list
                trySend(Metric.available(mapRawGnss(lastSatellites, lastAccuracy, lastTtffMs)))
            }

            override fun onFirstFix(ttffMillis: Int) {
                lastTtffMs = ttffMillis
                trySend(Metric.available(mapRawGnss(lastSatellites, lastAccuracy, lastTtffMs)))
            }
        }
        val locListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (location.hasAccuracy()) {
                    lastAccuracy = location.accuracy
                    trySend(Metric.available(mapRawGnss(lastSatellites, lastAccuracy, lastTtffMs)))
                }
            }
        }
        val mainHandler = Handler(Looper.getMainLooper())
        runCatching {
            lm.registerGnssStatusCallback(gnssCallback, mainHandler)
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1_000L, 0f, locListener, Looper.getMainLooper())
        }
        trySend(Metric.available(mapRawGnss(lastSatellites, lastAccuracy, lastTtffMs)))
        awaitClose {
            runCatching {
                lm.unregisterGnssStatusCallback(gnssCallback)
                lm.removeUpdates(locListener)
            }
        }
    }

    override suspend fun readLogcat(filter: LogcatFilter): List<LogEntry> =
        withContext(ioDispatcher) {
            val res = shellExecutor.run("logcat -d -t 400 -v threadtime")
            parseLogcatLines(res.output, filter)
        }

    @Suppress("DEPRECATION")
    override fun inspectManifests(): Flow<List<AppManifestInfo>> = flow {
        val pm = context.packageManager
        val flags = PackageManager.GET_ACTIVITIES or
            PackageManager.GET_SERVICES or
            PackageManager.GET_RECEIVERS or
            PackageManager.GET_PERMISSIONS
        val packages = runCatching { pm.getInstalledPackages(flags) }.getOrDefault(emptyList())
        val mapped = packages.map { pkg ->
            val label = pkg.applicationInfo?.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg.packageName }
            AppManifestInfo(
                packageName = pkg.packageName,
                appName = label,
                versionName = pkg.versionName,
                activities = pkg.activities?.map { it.name }.orEmpty(),
                services = pkg.services?.map { it.name }.orEmpty(),
                receivers = pkg.receivers?.map { it.name }.orEmpty(),
                permissions = pkg.requestedPermissions?.toList().orEmpty(),
            )
        }.sortedBy { it.appName.lowercase() }
        emit(mapped)
    }.flowOn(ioDispatcher)

    override suspend fun exportSnapshot(format: ExportFormat): ExportDocument =
        withContext(ioDispatcher) {
            val prev = cpuTimesReader()
            val curr = cpuTimesReader()
            buildExportDocument(format, loadIdentity(), snapshot(prev, curr))
        }

    override fun runBenchmark(request: BenchmarkRequest): Flow<BenchmarkProgress> = flow {
        val phases = request.categories.toList().ifEmpty { listOf(BenchmarkCategory.CPU) }
        val repeats = request.repeatCount.coerceIn(1, 5)
        val scores = mutableMapOf<BenchmarkCategory, Int>()
        val timeline = mutableListOf<BenchmarkTimelinePoint>()
        val startedAt = elapsedRealtime()
        var prevCpu = cpuTimesReader()
        val totalSteps = phases.size * repeats
        var stepIndex = 0

        for (repeat in 1..repeats) {
            phases.forEach { phase ->
                if (!currentCoroutineContext().isActive) return@flow
                emit(
                    BenchmarkProgress(
                        phase = phase,
                        progress = stepIndex.toFloat() / totalSteps,
                        subProgress = 0.1f,
                        interimScores = scores.toMap(),
                        timeline = timeline.toList(),
                    ),
                )
                val score = when (phase) {
                    BenchmarkCategory.CPU -> runCpuWorkload { }
                    BenchmarkCategory.MEMORY -> runMemoryWorkload { }
                    BenchmarkCategory.DISK -> {
                        val avail = storageUsage()?.second ?: 0L
                        runDiskWorkload(context.cacheDir, avail) { } ?: run {
                            emit(
                                BenchmarkProgress(
                                    phase = phase,
                                    progress = stepIndex.toFloat() / totalSteps,
                                    subProgress = 0f,
                                    interimScores = scores.toMap(),
                                    error = "Ruang penyimpanan kurang dari 512 MB untuk tes disk",
                                    timeline = timeline.toList(),
                                ),
                            )
                            return@flow
                        }
                    }
                    BenchmarkCategory.GPU -> runGpuWorkload { }
                }
                scores[phase] = score
                stepIndex++
                val currCpu = cpuTimesReader()
                val load = if (prevCpu != null && currCpu != null) cpuLoad(prevCpu, currCpu) else null
                prevCpu = currCpu
                val bat = readBattery()
                timeline.add(
                    BenchmarkTimelinePoint(
                        elapsedMs = elapsedRealtime() - startedAt,
                        temperatureC = bat.temperatureC.value,
                        batteryLevel = bat.level.value?.times(100)?.toInt(),
                        cpuLoad = load,
                    ),
                )
                val isDone = stepIndex == totalSteps
                emit(
                    BenchmarkProgress(
                        phase = phase,
                        progress = stepIndex.toFloat() / totalSteps,
                        subProgress = 1f,
                        interimScores = scores.toMap(),
                        completed = isDone,
                        timeline = timeline.toList(),
                    ),
                )
            }
            if (repeat < repeats && request.cooldownSeconds > 0) {
                delay(request.cooldownSeconds * 1000L)
            }
        }

        val durationMs = (elapsedRealtime() - startedAt).coerceAtLeast(1L)
        runCatching {
            benchmarkRunStore.insert(
                BenchmarkRun(
                    timestampMs = wallClockMillis(),
                    totalScore = computeTotalBenchmarkScore(scores),
                    categoryScores = scores.toMap(),
                    durationMs = durationMs,
                    maxTempC = timeline.mapNotNull { it.temperatureC }.maxOrNull(),
                    timeline = timeline.toList(),
                ),
            )
        }
    }.flowOn(ioDispatcher)

    override fun benchmarkHistory(): Flow<List<BenchmarkRun>> =
        benchmarkRunStore.observeHistory().flowOn(ioDispatcher)

    private fun gpuSnapshot(gl: GlInfo?, vulkanVersion: Int?): GpuDetail {
        val sysfs = runCatching { readGpuSysfs(sysfsReadFile) }.getOrNull()
        return GpuDetail(
            vendor = gl?.vendor.toMetric(),
            renderer = gl?.renderer.toMetric(),
            glVersion = gl?.version.toMetric(),
            shadingLanguageVersion = gl?.shadingLanguageVersion.toMetric(),
            extensions = gl?.extensions?.takeIf { it.isNotEmpty() }?.let { Metric.available(it) }
                ?: Metric.missing(),
            vulkanSupported = vulkanVersion != null,
            vulkanApiVersion = vulkanVersion?.let(::formatVulkanVersion).toMetric(),
            vulkanDevices = vulkanVersion?.let { version ->
                // No public Java API enumerates Vulkan physical devices;
                // the single device is the same physical GPU the GL
                // renderer string already names.
                Metric.available(
                    listOf(
                        VulkanDevice(
                            name = gl?.renderer ?: "Perangkat Vulkan",
                            apiVersion = formatVulkanVersion(version),
                        ),
                    ),
                )
            } ?: Metric.missing(),
            currentFreqHz = sysfs?.currentFreqHz.toMetric(),
            minFreqHz = sysfs?.minFreqHz.toMetric(),
            maxFreqHz = sysfs?.maxFreqHz.toMetric(),
            utilization = sysfs?.utilization.toMetric(),
        )
    }

    private fun cpuSnapshot(
        info: dev.kholid.deviceinfo.data.system.ProcCpuInfo?,
        policies: List<CpuPolicyReading>,
        previous: Map<Int, CpuTimes>,
        current: Map<Int, CpuTimes>,
    ): CpuDetail {
        val effectivePolicies = policies.ifEmpty {
            listOf(
                CpuPolicyReading(
                    coreIds = listOf(0),
                    governor = null,
                    minFreqKHz = null,
                    maxFreqKHz = null,
                    currentFreqKHz = null,
                ),
            )
        }
        val types = clusterTypes(effectivePolicies)
        val coreCount = listOfNotNull(
            info?.coreCount,
            effectivePolicies.maxOfOrNull { it.coreIds.maxOrNull() ?: -1 }?.plus(1),
            Runtime.getRuntime().availableProcessors().takeIf { it > 0 },
        ).maxOrNull() ?: 0

        val clusters = effectivePolicies.map { policy ->
            val type = types.getValue(policy.coreIds.firstOrNull() ?: 0)
            val currents = policy.coreIds.mapNotNull { coreFreq(it)?.first }
            CpuCluster(
                type = type,
                coreIds = policy.coreIds,
                governor = policy.governor.toMetric(),
                minFreqKHz = policy.minFreqKHz.toMetric(),
                maxFreqKHz = policy.maxFreqKHz.toMetric(),
                currentFreqKHz = (policy.currentFreqKHz ?: currents.maxOrNull()).toMetric(),
            )
        }

        val cores = (0 until coreCount).map { id ->
            val policy = effectivePolicies.firstOrNull { id in it.coreIds }
            val (coreCurrent, coreMin, coreMax) = coreFreq(id) ?: Triple(null, null, null)
            // Newer kernels only expose the policy dir, not cpu*/cpufreq:
            // fall back to the owning policy's frequencies instead of
            // reporting the core as unavailable.
            CpuCore(
                id = id,
                cluster = types[policy?.coreIds?.firstOrNull() ?: id] ?: CpuClusterType.ALL,
                currentFreqKHz = (coreCurrent ?: policy?.currentFreqKHz).toMetric(),
                minFreqKHz = (coreMin ?: policy?.minFreqKHz).toMetric(),
                maxFreqKHz = (coreMax ?: policy?.maxFreqKHz).toMetric(),
                load = coreLoad(previous[id], current[id]).takeIf { it.value != null }
                    ?: policy?.let { estimateLoadFromFreq(listOf(it)) }
                        ?.let { Metric.available(it) }
                    ?: Metric.missing(),
            )
        }

        return CpuDetail(
            cores = cores,
            clusters = clusters,
            hardware = info?.hardware.toMetric(),
            architecture = info?.architecture.toMetric(),
            abi = Build.SUPPORTED_ABIS.joinToString(", ").toMetric(),
            bogomips = info?.bogomips.toMetric(),
            features = info?.features?.takeIf { it.isNotEmpty() }?.let { Metric.available(it) }
                ?: Metric.missing(),
        )
    }

    private fun clusterTypes(policies: List<CpuPolicyReading>): Map<Int, CpuClusterType> {
        val ordered = policies.sortedWith(
            compareBy({ it.minFreqKHz ?: Long.MAX_VALUE }, { it.coreIds.firstOrNull() ?: Int.MAX_VALUE }),
        )
        val types = when (ordered.size) {
            0, 1 -> listOf(CpuClusterType.ALL)
            2 -> listOf(CpuClusterType.LITTLE, CpuClusterType.BIG)
            else -> listOf(CpuClusterType.LITTLE, CpuClusterType.BIG, CpuClusterType.PRIME)
        }
        return ordered.mapIndexed { index, policy ->
            (policy.coreIds.firstOrNull() ?: 0) to types[index.coerceAtMost(types.lastIndex)]
        }.toMap()
    }

    private fun usagesLoad(
        previous: List<Pair<Long, Long>>,
        current: List<Pair<Long, Long>>,
    ): Float? {
        if (previous.isEmpty() || previous.size != current.size) return null
        var activeDelta = 0L
        var totalDelta = 0L
        current.forEachIndexed { index, (active, total) ->
            val (prevActive, prevTotal) = previous[index]
            if (total > prevTotal) {
                activeDelta += (active - prevActive).coerceAtLeast(0L)
                totalDelta += total - prevTotal
            }
        }
        if (totalDelta <= 0L) return null
        return (activeDelta.toFloat() / totalDelta).coerceIn(0f, 1f)
    }

    private fun coreLoad(previous: CpuTimes?, current: CpuTimes?): Metric<Float> {
        if (previous == null || current == null) return Metric.missing()
        return cpuLoad(previous, current)?.let { Metric.available(it) } ?: Metric.missing()
    }

    private fun coreFreq(coreId: Int): Triple<Long?, Long?, Long?>? = runCatching {
        val dir = File(cpuSysfs, "cpu$coreId/cpufreq")
        Triple(
            parseFrequencyKHz(
                readText(File(dir, "scaling_cur_freq"))
                    ?: readText(File(dir, "cpuinfo_cur_freq")),
            ),
            parseFrequencyKHz(
                readText(File(dir, "cpuinfo_min_freq"))
                    ?: readText(File(dir, "scaling_min_freq")),
            ),
            parseFrequencyKHz(
                readText(File(dir, "cpuinfo_max_freq"))
                    ?: readText(File(dir, "scaling_max_freq")),
            ),
        )
    }.getOrNull()

    private fun readPolicies(): List<CpuPolicyReading> = runCatching {
        val listed = File(cpuSysfs, "cpufreq")
            .listFiles { file -> file.isDirectory && file.name.startsWith("policy") }
            .orEmpty()
            .sortedBy { it.name }
        // Listing direktori cpufreq bisa ditolak walau file di dalamnya
        // terbaca langsung; probe policy0..policy15 sebagai fallback.
        val dirs = listed.ifEmpty {
            (0..15).map { File(cpuSysfs, "cpufreq/policy$it") }
                .filter { readText(File(it, "related_cpus")) != null }
        }
        dirs.map { dir ->
            CpuPolicyReading(
                coreIds = parseRelatedCpus(readText(File(dir, "related_cpus"))),
                governor = readText(File(dir, "scaling_governor")),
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

    private fun snapshot(
        previous: CpuTimes?,
        current: CpuTimes?,
        previousUsages: List<Pair<Long, Long>> = emptyList(),
        usages: List<Pair<Long, Long>> = emptyList(),
    ): LiveMetrics {
        val battery = readBattery()
        // /proc/stat ditolak SELinux untuk aplikasi di Android modern,
        // jadi beban asli sering null. Urutan fallback: delta
        // HardwarePropertiesManager, lalu estimasi posisi frekuensi
        // policy (ditandai cpuLoadEstimated agar label UI jujur).
        val realLoad = if (previous != null && current != null) {
            cpuLoad(previous, current)
        } else {
            null
        } ?: usagesLoad(previousUsages, usages)
        val estimatedLoad = if (realLoad == null) {
            estimateLoadFromFreq(readPolicies())
        } else {
            null
        }
        return LiveMetrics(
            cpuLoad = (realLoad ?: estimatedLoad)?.let { Metric.available(it) }
                ?: Metric.missing(),
            cpuLoadEstimated = realLoad == null && estimatedLoad != null,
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

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    /**
     * Kapasitas desain dari PowerProfile (mAh) via reflection; sysfs
     * charge_full_design ditolak SELinux di banyak device modern.
     * Null bila reflection diblokir hidden-API — tampil "—", tidak dikarang.
     */
    private fun powerProfileCapacityMah(): Int? = runCatching {
        val clazz = Class.forName("com.android.internal.os.PowerProfile")
        val instance = clazz.getConstructor(Context::class.java).newInstance(context)
        val capacity = clazz.getMethod("getBatteryCapacity").invoke(instance) as? Double
        capacity?.toInt()?.takeIf { it in 500..30_000 }
    }.getOrNull()

    /** Kapasitas terukur dari charge counter dibagi fraksi level. */
    private fun measuredCapacityMah(bm: BatteryManager?, levelPercent: Int?): Int? {
        if (bm == null || levelPercent == null) return null
        val counter = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
        if (counter == Int.MIN_VALUE) return null
        return estimateFullCapacityMah(counter, levelPercent)
    }

    private fun batterySnapshot(): BatteryDetail {
        val intent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val bm = context.getSystemService(BatteryManager::class.java)
        val sysfs = parsePowerSupplySysfs(sysfsReadFile)

        val levelFromIntent = intent?.let {
            val l = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val s = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (l >= 0 && s > 0) (l * 100f / s).toInt() else null
        }
        val levelFromBm = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            ?.takeIf { it in 0..100 }
        val level = (levelFromIntent ?: levelFromBm)?.let { Metric.available(it) } ?: Metric.missing()

        val tempIntent = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
            ?.takeIf { it > 0 }?.div(10f)
        val temp = (tempIntent ?: sysfs.temperatureC).toMetric()

        val voltageIntent = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)?.takeIf { it > 0 }
        val voltage = (voltageIntent ?: sysfs.voltageMv)?.let { Metric.available(it) } ?: Metric.missing()

        val currentBm = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
            ?.takeIf { it != Int.MIN_VALUE && it != 0 }
        val current = (currentBm ?: sysfs.currentUa)?.let { Metric.available(it) } ?: Metric.missing()

        val statusLabel = when (intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1)) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Mengisi daya"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Menggunakan baterai"
            BatteryManager.BATTERY_STATUS_FULL -> "Penuh"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Tidak mengisi"
            else -> null
        }
        val healthLabel = when (intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Baik"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Terlalu panas"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Rusak"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Tegangan berlebih"
            BatteryManager.BATTERY_HEALTH_COLD -> "Terlalu dingin"
            else -> null
        }
        val tech = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.takeIf { it.isNotBlank() }

        val cycleFromIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            intent?.getIntExtra(BatteryManager.EXTRA_CYCLE_COUNT, -1)?.takeIf { it >= 0 }
        } else {
            null
        }
        val cycleCount = cycleFromIntent ?: sysfs.cycleCount

        return BatteryDetail(
            levelPercent = level,
            temperatureC = temp,
            voltageMv = voltage,
            currentUa = current,
            status = statusLabel.toMetric(),
            health = healthLabel.toMetric(),
            technology = tech.toMetric(),
            designCapacityMah = (sysfs.designCapacityMah ?: powerProfileCapacityMah())
                ?.let { Metric.available(it) } ?: Metric.missing(),
            measuredCapacityMah = (sysfs.measuredCapacityMah ?: measuredCapacityMah(bm, level.value))
                ?.let { Metric.available(it) } ?: Metric.missing(),
            cycleCount = cycleCount?.let { Metric.available(it) } ?: Metric.missing(),
        )
    }

    private fun thermalSnapshot(): ThermalDetail {
        val pm = context.getSystemService(PowerManager::class.java)
        val status = readMetric { thermalStatus() }
        val headroom = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            readMetric {
                pm?.getThermalHeadroom(10)?.takeIf { !it.isNaN() && it >= 0f }
            }
        } else {
            Metric.missing()
        }
        val zoneDirs = runCatching {
            File("/sys/class/thermal")
                .listFiles { file -> file.isDirectory && file.name.startsWith("thermal_zone") }
                .orEmpty()
                .map { it.absolutePath }
        }.getOrDefault(emptyList())
        val zones = parseThermalZones(zoneDirs, sysfsReadFile)
        return ThermalDetail(
            status = status,
            headroom = headroom,
            zones = zones,
            warningActive = isThermalWarningActive(status.value, zones),
        )
    }

    private inline fun <T> readMetric(crossinline block: () -> T?): Metric<T> = try {
        block()?.let { Metric.available(it) } ?: Metric.missing()
    } catch (error: Exception) {
        Metric.missing(DataStatus.Error(error.message ?: error.javaClass.simpleName))
    }

    private fun memorySnapshot(): MemoryDetail {
        val am = context.getSystemService(ActivityManager::class.java)
        val memInfo = ActivityManager.MemoryInfo()
        val hasMemInfo = runCatching { am?.getMemoryInfo(memInfo) }.isSuccess && am != null
        val procMem = runCatching { File("/proc/meminfo").readText() }.getOrNull()?.let(::parseProcMemInfo)

        val total = (if (hasMemInfo && memInfo.totalMem > 0) memInfo.totalMem else procMem?.totalBytes)
        val avail = (if (hasMemInfo && memInfo.availMem >= 0) memInfo.availMem else procMem?.availableBytes)
        val used = if (total != null && avail != null) (total - avail).coerceAtLeast(0L) else null

        val topProcesses = runCatching {
            val running = am?.runningAppProcesses.orEmpty()
            if (running.isEmpty()) return@runCatching emptyList()
            val pids = running.map { it.pid }.toIntArray()
            val memInfos = am?.getProcessMemoryInfo(pids).orEmpty()
            running.zip(memInfos) { proc, info ->
                ProcessMemory(
                    pid = proc.pid,
                    name = proc.processName.orEmpty().ifBlank { "pid:${proc.pid}" },
                    rssBytes = info.totalPss.toLong() * 1024L,
                )
            }.sortedByDescending { it.rssBytes }.take(10)
        }.getOrDefault(emptyList())

        return MemoryDetail(
            totalBytes = total.toMetric(),
            availableBytes = avail.toMetric(),
            usedBytes = used.toMetric(),
            cachedBytes = procMem?.cachedBytes.toMetric(),
            swapTotalBytes = procMem?.swapTotalBytes.toMetric(),
            swapFreeBytes = procMem?.swapFreeBytes.toMetric(),
            lowMemory = if (hasMemInfo) Metric.available(memInfo.lowMemory) else Metric.missing(),
            topProcesses = topProcesses,
        )
    }

    private fun storageSnapshot(): StorageDetail {
        val mounts = readMountFsTypes()
        val sm = context.getSystemService(StorageManager::class.java)
        val volumes = runCatching {
            sm?.storageVolumes.orEmpty().map { vol ->
                val dir = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) vol.directory else null
                val path = dir?.absolutePath
                val stats = dir?.let { runCatching { StatFs(it.absolutePath) }.getOrNull() }
                val fsType = path?.let { p ->
                    mounts.entries.firstOrNull { p.startsWith(it.key) }?.value
                }
                mapRawStorageVolume(
                    RawStorageVolume(
                        name = vol.getDescription(context).orEmpty().ifBlank { path ?: "Volume" },
                        path = path,
                        fsType = fsType,
                        totalBytes = stats?.totalBytes ?: -1L,
                        availableBytes = stats?.availableBytes ?: -1L,
                        removable = vol.isRemovable,
                        primary = vol.isPrimary,
                    ),
                )
            }
        }.getOrDefault(emptyList())

        val fallback = if (volumes.isEmpty()) {
            val dir = context.filesDir
            val stats = runCatching { StatFs(dir.absolutePath) }.getOrNull()
            listOf(
                mapRawStorageVolume(
                    RawStorageVolume(
                        name = "Internal",
                        path = dir.absolutePath,
                        fsType = mounts["/data"],
                        totalBytes = stats?.totalBytes ?: -1L,
                        availableBytes = stats?.availableBytes ?: -1L,
                        removable = false,
                        primary = true,
                    ),
                ),
            )
        } else {
            volumes
        }
        return StorageDetail(volumes = fallback)
    }

    private fun readMountFsTypes(): Map<String, String> = runCatching {
        File("/proc/mounts").readLines()
            .mapNotNull { line ->
                val parts = line.split(' ')
                if (parts.size >= 3) parts[1] to parts[2] else null
            }
            .sortedByDescending { it.first.length }
            .toMap()
    }.getOrDefault(emptyMap())

    @Suppress("DEPRECATION")
    private fun displaySnapshot(): DisplayDetail {
        val dm = context.getSystemService(DisplayManager::class.java)
        val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
            ?: return mapRawDisplay(
                RawDisplay(0, 0, 0, 0f, 0f, 0f, 0f, emptyList(), emptyList(), 0, null),
            )
        val metrics = DisplayMetrics()
        display.getRealMetrics(metrics)
        val activeMode = display.mode
        val modes = display.supportedModes.map {
            RawDisplayMode(it.physicalWidth, it.physicalHeight, it.refreshRate)
        }
        val hdrTypes = (display.hdrCapabilities?.supportedHdrTypes ?: intArrayOf()).map { type ->
            when (type) {
                Display.HdrCapabilities.HDR_TYPE_DOLBY_VISION -> "Dolby Vision"
                Display.HdrCapabilities.HDR_TYPE_HDR10 -> "HDR10"
                Display.HdrCapabilities.HDR_TYPE_HDR10_PLUS -> "HDR10+"
                Display.HdrCapabilities.HDR_TYPE_HLG -> "HLG"
                else -> "HDR ($type)"
            }
        }
        val cutoutRects = display.cutout?.boundingRects.orEmpty()
        val cutoutSummary = if (cutoutRects.isNotEmpty()) {
            val first = cutoutRects.first()
            "${cutoutRects.size} area (${first.width()}×${first.height()} px)"
        } else {
            null
        }
        return mapRawDisplay(
            RawDisplay(
                widthPx = metrics.widthPixels,
                heightPx = metrics.heightPixels,
                densityDpi = metrics.densityDpi,
                densityScale = metrics.density,
                xdpi = metrics.xdpi,
                ydpi = metrics.ydpi,
                activeRefreshRateHz = activeMode?.refreshRate ?: display.refreshRate,
                supportedModes = modes,
                hdrTypes = hdrTypes,
                cutoutCount = cutoutRects.size,
                cutoutSummary = cutoutSummary,
            ),
        )
    }

    private fun Long?.toMetric(): Metric<Long> =
        this?.let { Metric.available(it) } ?: Metric.missing()

    private fun Float?.toMetric(): Metric<Float> =
        this?.let { Metric.available(it) } ?: Metric.missing()

    private data class BatteryReading(
        val level: Metric<Float>,
        val temperatureC: Metric<Float>,
    )
}
