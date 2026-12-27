package dev.kholid.deviceinfo.data.system

data class PowerSupplyReading(
    val designCapacityMah: Int?,
    val measuredCapacityMah: Int?,
    val cycleCount: Int?,
    val currentUa: Int?,
    val voltageMv: Int?,
    val temperatureC: Float?,
)

private val BATTERY_SYSFS_DIRS = listOf(
    "/sys/class/power_supply/battery",
    "/sys/class/power_supply/bms",
)

fun parsePowerSupplySysfs(readFile: (String) -> String?): PowerSupplyReading {
    fun readInt(name: String): Int? = BATTERY_SYSFS_DIRS
        .asSequence()
        .mapNotNull { dir -> readFile("$dir/$name")?.trim()?.toLongOrNull() }
        .firstOrNull()
        ?.toInt()

    fun normalizeMah(raw: Int?): Int? = when {
        raw == null || raw <= 0 -> null
        raw > 50_000 -> raw / 1000 // microamp-hours -> mAh
        else -> raw
    }

    fun normalizeMv(raw: Int?): Int? = when {
        raw == null || raw <= 0 -> null
        raw > 20_000 -> raw / 1000 // microvolts -> mV
        else -> raw
    }

    val tempRaw = readInt("temp")
    val temperatureC = tempRaw?.takeIf { it > -400 && it < 1500 }?.let { it / 10f }

    return PowerSupplyReading(
        designCapacityMah = normalizeMah(readInt("charge_full_design")),
        measuredCapacityMah = normalizeMah(readInt("charge_full")),
        cycleCount = readInt("cycle_count")?.takeIf { it >= 0 },
        currentUa = readInt("current_now"),
        voltageMv = normalizeMv(readInt("voltage_now")),
        temperatureC = temperatureC,
    )
}

/**
 * Kapasitas penuh terukur dari BATTERY_PROPERTY_CHARGE_COUNTER (µAh sisa)
 * dibagi fraksi level. Null bila counter/level tidak masuk akal.
 */
fun estimateFullCapacityMah(chargeCounterUah: Int, levelPercent: Int): Int? {
    if (chargeCounterUah <= 0 || levelPercent !in 1..100) return null
    val fullUah = chargeCounterUah * 100.0 / levelPercent
    val mah = (fullUah / 1000.0).toInt()
    return mah.takeIf { it in 500..30_000 }
}
