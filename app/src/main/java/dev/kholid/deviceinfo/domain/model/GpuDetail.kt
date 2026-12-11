package dev.kholid.deviceinfo.domain.model

data class VulkanDevice(
    val name: String,
    val apiVersion: String,
)

data class GpuDetail(
    val vendor: Metric<String>,
    val renderer: Metric<String>,
    val glVersion: Metric<String>,
    val shadingLanguageVersion: Metric<String>,
    val extensions: Metric<List<String>>,
    val vulkanSupported: Boolean,
    val vulkanApiVersion: Metric<String>,
    val vulkanDevices: Metric<List<VulkanDevice>>,
    val currentFreqHz: Metric<Long>,
    val minFreqHz: Metric<Long>,
    val maxFreqHz: Metric<Long>,
    val utilization: Metric<Float>,
) {
    val isEmpty: Boolean
        get() = !vulkanSupported &&
            listOf<Metric<*>>(
                vendor,
                renderer,
                glVersion,
                shadingLanguageVersion,
                extensions,
                vulkanApiVersion,
                vulkanDevices,
                currentFreqHz,
                minFreqHz,
                maxFreqHz,
                utilization,
            ).allUnavailable()
}
