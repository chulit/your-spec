package dev.kholid.deviceinfo.data.fake

import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeDeviceRepository(
    private val identity: DeviceIdentity = sampleIdentity(),
) : DeviceRepository {

    override fun deviceIdentity(): Flow<DeviceIdentity> = flowOf(identity)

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
    }
}
