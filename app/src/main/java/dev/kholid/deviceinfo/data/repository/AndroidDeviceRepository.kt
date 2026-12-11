package dev.kholid.deviceinfo.data.repository

import android.os.Build
import dev.kholid.deviceinfo.data.AndroidProps
import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class AndroidDeviceRepository(
    private val props: AndroidProps = AndroidProps(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : DeviceRepository {

    override fun deviceIdentity(): Flow<DeviceIdentity> = flow {
        emit(loadIdentity())
    }.flowOn(ioDispatcher)

    private fun loadIdentity(): DeviceIdentity = DeviceIdentity(
        manufacturer = Build.MANUFACTURER
            .takeIf { it.isNotBlank() }
            ?.replaceFirstChar { it.uppercase() }
            ?.let { Metric.available(it) }
            ?: Metric.missing(),
        model = Build.MODEL
            .takeIf { it.isNotBlank() }
            ?.let { Metric.available(it) }
            ?: Metric.missing(),
        soc = socModel()?.let { Metric.available(it) } ?: Metric.missing(),
        androidVersion = Metric.available("${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}"),
        securityPatch = Build.VERSION.SECURITY_PATCH
            .takeIf { it.isNotBlank() }
            ?.let { Metric.available(it) }
            ?: Metric.missing(),
    )

    private fun socModel(): String? {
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
}
