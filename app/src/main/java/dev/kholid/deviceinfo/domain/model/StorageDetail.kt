package dev.kholid.deviceinfo.domain.model

data class StorageDetail(
    val volumes: List<StorageVolumeInfo>,
)

data class StorageVolumeInfo(
    val name: String,
    val path: Metric<String>,
    val fsType: Metric<String>,
    val totalBytes: Metric<Long>,
    val usedBytes: Metric<Long>,
    val availableBytes: Metric<Long>,
    val removable: Boolean,
    val primary: Boolean,
)
