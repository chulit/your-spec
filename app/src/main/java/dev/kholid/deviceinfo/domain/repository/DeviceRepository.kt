package dev.kholid.deviceinfo.domain.repository

import dev.kholid.deviceinfo.domain.model.CpuDetail
import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import dev.kholid.deviceinfo.domain.model.GpuDetail
import dev.kholid.deviceinfo.domain.model.LiveMetrics
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {
    fun deviceIdentity(): Flow<DeviceIdentity>

    fun liveMetrics(): Flow<LiveMetrics>

    fun cpuDetail(): Flow<CpuDetail>

    fun gpuDetail(): Flow<GpuDetail>
}
