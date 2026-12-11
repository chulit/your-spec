package dev.kholid.deviceinfo.domain.model

data class DeviceIdentity(
    val manufacturer: Metric<String>,
    val model: Metric<String>,
    val soc: Metric<String>,
    val androidVersion: Metric<String>,
    val securityPatch: Metric<String>,
) {
    val isEmpty: Boolean
        get() = metrics.all { it.value == null }

    val status: DataStatus
        get() = metrics.firstOrNull { it.value == null }?.status ?: DataStatus.Available

    private val metrics: List<Metric<String>>
        get() = listOf(manufacturer, model, soc, androidVersion, securityPatch)
}
