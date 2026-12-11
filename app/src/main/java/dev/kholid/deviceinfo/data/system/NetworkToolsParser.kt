package dev.kholid.deviceinfo.data.system

private val OUI_PREFIXES = mapOf(
    "00:1A:11" to "Google",
    "3C:5A:B4" to "Google",
    "F4:F5:D8" to "Google",
    "00:17:F2" to "Apple",
    "A4:83:E7" to "Apple",
    "F0:18:98" to "Apple",
    "28:39:5E" to "Samsung",
    "8C:F5:A3" to "Samsung",
    "64:CC:2E" to "Xiaomi",
    "78:11:DC" to "Xiaomi",
    "50:C7:BF" to "TP-Link",
    "C0:25:E9" to "TP-Link",
    "74:83:C2" to "Ubiquiti",
    "FC:EC:DA" to "Ubiquiti",
    "B8:27:EB" to "Raspberry Pi",
    "DC:A6:32" to "Raspberry Pi",
    "E4:5F:01" to "Raspberry Pi",
    "24:0A:C4" to "Espressif",
    "30:AE:A4" to "Espressif",
    "00:1B:21" to "Intel",
    "00:E0:4C" to "Realtek",
    "04:D4:C4" to "ASUS",
    "C0:56:27" to "Belkin",
)

fun lookupOuiVendor(mac: String?): String? {
    if (mac.isNullOrBlank()) return null
    val normalized = mac.trim().uppercase().replace('-', ':')
    if (normalized.length < 8) return null
    return OUI_PREFIXES[normalized.substring(0, 8)]
}

fun parseProcNetArp(raw: String): List<Pair<String, String>> = raw
    .lineSequence()
    .drop(1)
    .mapNotNull { line ->
        val parts = line.trim().split(Regex("\\s+"))
        if (parts.size < 4) return@mapNotNull null
        val ip = parts[0]
        val mac = parts[3]
        if (ip.isBlank() || mac == "00:00:00:00:00:00") null else ip to mac
    }
    .toList()

private val SAFE_HOST_REGEX = Regex("^[a-zA-Z0-9.:-]+$")

fun sanitizeHost(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty() || trimmed.length > 253) return null
    return trimmed.takeIf { SAFE_HOST_REGEX.matches(it) }
}

private val PING_TIME_REGEX = Regex("""time=([0-9]+(?:\.[0-9]+)?)\s*ms""")

fun parsePingLatencyMs(output: String): Long? =
    PING_TIME_REGEX.find(output)?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.toLong()
