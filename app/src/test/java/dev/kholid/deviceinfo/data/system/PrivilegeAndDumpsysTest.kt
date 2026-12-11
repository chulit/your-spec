package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.PrivilegeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class PrivilegeAndDumpsysTest {
    @Test
    fun selectsPrivilegeModeWithFallback() {
        assertEquals(PrivilegeMode.SHIZUKU, selectPrivilegeMode(shizukuAvailable = true, rootAvailable = true))
        assertEquals(PrivilegeMode.ROOT, selectPrivilegeMode(shizukuAvailable = false, rootAvailable = true))
        assertEquals(PrivilegeMode.NONE, selectPrivilegeMode(shizukuAvailable = false, rootAvailable = false))
        assertEquals(
            PrivilegeMode.NONE,
            selectPrivilegeMode(shizukuAvailable = true, rootAvailable = true, preferred = PrivilegeMode.NONE),
        )
    }

    @Test
    fun parsesDumpsysServicesWakelocksAndAlarms() {
        val servicesRaw = """
            * ServiceRecord{a1b2c3d u0 dev.kholid.deviceinfo/.MonitorService}
            * ServiceRecord{e4f5g6h u0 com.android.systemui/.SystemUIService}
        """.trimIndent()
        val services = parseDumpsysServices(servicesRaw)
        assertEquals(2, services.size)
        assertEquals("dev.kholid.deviceinfo", services[0].packageName)

        val powerRaw = """
            Wake Locks: size=2
              PARTIAL_WAKE_LOCK 'AudioMix' ACQ=-1s (uid=1041 pid=900)
              FULL_WAKE_LOCK 'KeepOn' ACQ=-5s (uid=1000 pid=1200)
            Suspend Blockers:
        """.trimIndent()
        val wakelocks = parseDumpsysPowerWakelocks(powerRaw)
        assertEquals(2, wakelocks.size)
        assertEquals("AudioMix", wakelocks[0].tag)
        assertEquals("PARTIAL_WAKE_LOCK", wakelocks[0].type)

        val alarmRaw = """
            RTC_WAKEUP #0: Alarm{123 type 0 origWhen 1700000 com.google.android.gms}
        """.trimIndent()
        val alarms = parseDumpsysAlarms(alarmRaw)
        assertEquals(1, alarms.size)
        assertEquals("com.google.android.gms", alarms[0].packageName)
    }
}
