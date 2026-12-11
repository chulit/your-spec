package dev.kholid.deviceinfo.domain.model

data class DeviceIdentity(
    val manufacturer: Metric<String>,
    val model: Metric<String>,
    val soc: Metric<String>,
    val androidVersion: Metric<String>,
    val securityPatch: Metric<String>,
) {
    val isEmpty: Boolean
        get() = listOf(manufacturer, model, soc, androidVersion, securityPatch).all { it.value == null }
}
