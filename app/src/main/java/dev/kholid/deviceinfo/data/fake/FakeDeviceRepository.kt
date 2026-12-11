package dev.kholid.deviceinfo.data.fake

import dev.kholid.deviceinfo.domain.model.CpuCluster
import dev.kholid.deviceinfo.domain.model.CpuClusterType
import dev.kholid.deviceinfo.domain.model.CpuCore
import dev.kholid.deviceinfo.domain.model.CpuDetail
import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import dev.kholid.deviceinfo.domain.model.GpuDetail
import dev.kholid.deviceinfo.domain.model.LiveMetrics
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.ThermalStatus
import dev.kholid.deviceinfo.domain.model.VulkanDevice
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

class FakeDeviceRepository(
    private val identity: DeviceIdentity = sampleIdentity(),
    private val liveSnapshots: List<LiveMetrics> = listOf(sampleLiveMetrics()),
    private val liveIntervalMillis: Long = 1_000L,
    private val cpuDetail: CpuDetail = sampleCpuDetail(),
    private val gpuDetail: GpuDetail = sampleGpuDetail(),
) : DeviceRepository {

    override fun deviceIdentity(): Flow<DeviceIdentity> = flowOf(identity)

    override fun cpuDetail(): Flow<CpuDetail> = flowOf(cpuDetail)

    override fun gpuDetail(): Flow<GpuDetail> = flowOf(gpuDetail)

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
    }
}
