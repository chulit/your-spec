package dev.kholid.deviceinfo.domain.model

enum class CpuClusterType {
    ALL,
    LITTLE,
    BIG,
    PRIME,
}

data class CpuCluster(
    val type: CpuClusterType,
    val coreIds: List<Int>,
    val governor: Metric<String>,
    val minFreqKHz: Metric<Long>,
    val maxFreqKHz: Metric<Long>,
    val currentFreqKHz: Metric<Long>,
)

data class CpuCore(
    val id: Int,
    val cluster: CpuClusterType,
    val currentFreqKHz: Metric<Long>,
    val minFreqKHz: Metric<Long>,
    val maxFreqKHz: Metric<Long>,
    val load: Metric<Float>,
)

data class CpuDetail(
    val cores: List<CpuCore>,
    val clusters: List<CpuCluster>,
    val hardware: Metric<String>,
    val architecture: Metric<String>,
    val abi: Metric<String>,
    val bogomips: Metric<String>,
    val features: Metric<List<String>>,
) {
    val isEmpty: Boolean
        get() = cores.isEmpty() &&
            listOf<Metric<*>>(hardware, architecture, abi, bogomips, features).allUnavailable()
}
