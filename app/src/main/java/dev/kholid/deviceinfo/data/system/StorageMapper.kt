package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.StorageVolumeInfo

data class RawStorageVolume(
    val name: String,
    val path: String?,
    val fsType: String?,
    val totalBytes: Long,
    val availableBytes: Long,
    val removable: Boolean,
    val primary: Boolean,
)

fun mapRawStorageVolume(raw: RawStorageVolume): StorageVolumeInfo {
    val total = if (raw.totalBytes >= 0L) Metric.available(raw.totalBytes) else Metric.missing()
    val avail = if (raw.availableBytes >= 0L) Metric.available(raw.availableBytes) else Metric.missing()
    val used = if (raw.totalBytes >= 0L && raw.availableBytes >= 0L) {
        Metric.available((raw.totalBytes - raw.availableBytes).coerceAtLeast(0L))
    } else {
        Metric.missing()
    }
    val pathMetric = raw.path?.takeIf { it.isNotBlank() }?.let { Metric.available(it) } ?: Metric.missing()
    val fsMetric = raw.fsType?.takeIf { it.isNotBlank() }?.let { Metric.available(it) } ?: Metric.missing()
    return StorageVolumeInfo(
        name = raw.name,
        path = pathMetric,
        fsType = fsMetric,
        totalBytes = total,
        usedBytes = used,
        availableBytes = avail,
        removable = raw.removable,
        primary = raw.primary,
    )
}
