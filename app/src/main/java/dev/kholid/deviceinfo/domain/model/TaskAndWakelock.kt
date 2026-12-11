package dev.kholid.deviceinfo.domain.model

enum class PrivilegeMode {
    NONE,
    SHIZUKU,
    ROOT,
}

data class PrivilegeStatus(
    val mode: PrivilegeMode,
    val shizukuAvailable: Boolean,
    val rootAvailable: Boolean,
)

data class ProcessInfo(
    val pid: Int,
    val name: String,
    val rssBytes: Long,
    val importance: String,
)

data class ServiceInfo(
    val packageName: String,
    val className: String,
)

data class WakelockInfo(
    val tag: String,
    val type: String,
    val owner: String?,
)

data class AlarmInfo(
    val packageName: String,
    val type: String,
)

data class TaskManagerSnapshot(
    val processes: List<ProcessInfo>,
    val services: Metric<List<ServiceInfo>>,
    val limitedWithoutPrivilege: Boolean,
)

data class WakelocksSnapshot(
    val wakelocks: Metric<List<WakelockInfo>>,
    val alarms: Metric<List<AlarmInfo>>,
)
