package dev.kholid.deviceinfo.domain.repository

import dev.kholid.deviceinfo.domain.model.CpuDetail
import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import dev.kholid.deviceinfo.domain.model.DisplayDetail
import dev.kholid.deviceinfo.domain.model.GpuDetail
import dev.kholid.deviceinfo.domain.model.LiveMetrics
import dev.kholid.deviceinfo.domain.model.MemoryDetail
import dev.kholid.deviceinfo.domain.model.StorageDetail
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {
    fun deviceIdentity(): Flow<DeviceIdentity>

    fun liveMetrics(): Flow<LiveMetrics>

    fun cpuDetail(): Flow<CpuDetail>

    fun gpuDetail(): Flow<GpuDetail>

    fun memoryDetail(): Flow<MemoryDetail>

    fun storageDetail(): Flow<StorageDetail>

    fun displayDetail(): Flow<DisplayDetail>
}
