package dev.kholid.deviceinfo.domain.model

data class LanDevice(
    val ip: String,
    val mac: String?,
    val hostname: String?,
    val vendor: String?,
)

data class LanScanResult(
    val scanning: Boolean,
    val devices: List<LanDevice>,
    val error: String? = null,
)

enum class NetworkProbeType {
    PING,
    TRACEROUTE,
    DNS_LOOKUP,
    TCP_PORT,
}

data class NetworkProbeRequest(
    val type: NetworkProbeType,
    val host: String,
    val port: Int = 80,
    val timeoutMs: Int = 1500,
)

data class NetworkProbeResult(
    val success: Boolean,
    val output: String,
    val latencyMs: Long? = null,
)
