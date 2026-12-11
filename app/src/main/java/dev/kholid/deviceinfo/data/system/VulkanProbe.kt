package dev.kholid.deviceinfo.data.system

/** Vulkan API version encoding: major << 22 | minor << 12 | patch. */
const val VULKAN_1_0: Int = 0x00400000
const val VULKAN_1_1: Int = 0x00401000
const val VULKAN_1_2: Int = 0x00402000
const val VULKAN_1_3: Int = 0x00403000

/**
 * Highest Vulkan version the device reports via
 * `PackageManager.FEATURE_VULKAN_HARDWARE_VERSION`, or null when Vulkan is
 * not supported at all. `isSupported` is the versioned `hasSystemFeature`
 * check, injected so this stays unit-testable without a PackageManager.
 */
fun highestSupportedVulkanVersion(isSupported: (Int) -> Boolean): Int? =
    listOf(VULKAN_1_3, VULKAN_1_2, VULKAN_1_1, VULKAN_1_0).firstOrNull(isSupported)

fun formatVulkanVersion(version: Int): String {
    val major = version shr 22
    val minor = (version shr 12) and 0x3FF
    val patch = version and 0xFFF
    return if (patch > 0) "$major.$minor.$patch" else "$major.$minor"
}
