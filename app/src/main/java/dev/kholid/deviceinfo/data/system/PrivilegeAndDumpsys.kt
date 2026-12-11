package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.AlarmInfo
import dev.kholid.deviceinfo.domain.model.PrivilegeMode
import dev.kholid.deviceinfo.domain.model.ServiceInfo
import dev.kholid.deviceinfo.domain.model.WakelockInfo

fun selectPrivilegeMode(
    shizukuAvailable: Boolean,
    rootAvailable: Boolean,
    preferred: PrivilegeMode? = null,
): PrivilegeMode = when (preferred) {
    PrivilegeMode.ROOT -> if (rootAvailable) PrivilegeMode.ROOT else if (shizukuAvailable) PrivilegeMode.SHIZUKU else PrivilegeMode.NONE
    PrivilegeMode.SHIZUKU -> if (shizukuAvailable) PrivilegeMode.SHIZUKU else if (rootAvailable) PrivilegeMode.ROOT else PrivilegeMode.NONE
    PrivilegeMode.NONE -> PrivilegeMode.NONE
    null -> when {
        shizukuAvailable -> PrivilegeMode.SHIZUKU
        rootAvailable -> PrivilegeMode.ROOT
        else -> PrivilegeMode.NONE
    }
}

private val SERVICE_RECORD_REGEX = Regex("""ServiceRecord\{[^\s]+\s+[^\s]+\s+([^/\s]+)/([^}\s]+)\}""")
private val WAKELOCK_REGEX = Regex("""([A-Z0-9_]+_WAKE_LOCK)\s+'([^']+)'(?:\s+([A-Z_]+))?""")
private val ALARM_REGEX = Regex("""(RTC_WAKEUP|RTC|ELAPSED_REALTIME_WAKEUP|ELAPSED_REALTIME)\s+.*?([a-zA-Z0-9_]+(?:\.[a-zA-Z0-9_]+)+)""")

fun parseDumpsysServices(raw: String): List<ServiceInfo> =
    SERVICE_RECORD_REGEX.findAll(raw)
        .map { match ->
            ServiceInfo(
                packageName = match.groupValues[1],
                className = match.groupValues[2],
            )
        }
        .distinct()
        .toList()

fun parseDumpsysPowerWakelocks(raw: String): List<WakelockInfo> {
    val lines = raw.lineSequence()
    val inSection = mutableListOf<String>()
    var capturing = false
    for (line in lines) {
        if (line.contains("Wake Locks:")) {
            capturing = true
            continue
        }
        if (capturing) {
            if (line.isBlank() || (!line.startsWith("  ") && !line.startsWith("\t"))) break
            inSection.add(line)
        }
    }
    val target = if (inSection.isNotEmpty()) inSection.joinToString("\n") else raw
    return WAKELOCK_REGEX.findAll(target)
        .map { match ->
            WakelockInfo(
                tag = match.groupValues[2],
                type = match.groupValues[1],
                owner = match.groupValues.getOrNull(3)?.takeIf { it.isNotBlank() },
            )
        }
        .toList()
}

fun parseDumpsysAlarms(raw: String): List<AlarmInfo> =
    ALARM_REGEX.findAll(raw)
        .map { match ->
            AlarmInfo(
                packageName = match.groupValues[2],
                type = match.groupValues[1],
            )
        }
        .distinct()
        .toList()
