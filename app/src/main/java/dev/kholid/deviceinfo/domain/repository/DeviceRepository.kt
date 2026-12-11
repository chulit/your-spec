package dev.kholid.deviceinfo.domain.repository

import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {
    fun deviceIdentity(): Flow<DeviceIdentity>
}
