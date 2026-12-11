package dev.kholid.deviceinfo.data.system

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VulkanProbeTest {

    @Test
    fun `returns highest supported version`() {
        val supported = setOf(VULKAN_1_0, VULKAN_1_1, VULKAN_1_2)

        assertEquals(VULKAN_1_2, highestSupportedVulkanVersion { it in supported })
    }

    @Test
    fun `returns 1 dot 3 when supported`() {
        assertEquals(VULKAN_1_3, highestSupportedVulkanVersion { true })
    }

    @Test
    fun `returns null when vulkan is unsupported`() {
        assertNull(highestSupportedVulkanVersion { false })
    }

    @Test
    fun `formats api versions`() {
        assertEquals("1.0", formatVulkanVersion(VULKAN_1_0))
        assertEquals("1.2", formatVulkanVersion(VULKAN_1_2))
        assertEquals("1.3", formatVulkanVersion(VULKAN_1_3))
        assertEquals("1.3.1", formatVulkanVersion(0x00403001))
    }
}
