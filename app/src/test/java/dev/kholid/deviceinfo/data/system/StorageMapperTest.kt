package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.DataStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StorageMapperTest {
    @Test
    fun mapsRawVolumeAndComputesUsedBytes() {
        val volume = mapRawStorageVolume(
            RawStorageVolume(
                name = "Internal shared storage",
                path = "/storage/emulated/0",
                fsType = "fuse",
                totalBytes = 128_000_000_000L,
                availableBytes = 48_000_000_000L,
                removable = false,
                primary = true,
            ),
        )

        assertEquals("Internal shared storage", volume.name)
        assertEquals("fuse", volume.fsType.value)
        assertEquals(128_000_000_000L, volume.totalBytes.value)
        assertEquals(80_000_000_000L, volume.usedBytes.value)
        assertEquals(48_000_000_000L, volume.availableBytes.value)
        assertFalse(volume.removable)
        assertTrue(volume.primary)
    }

    @Test
    fun marksNegativeSizesAsUnavailable() {
        val volume = mapRawStorageVolume(
            RawStorageVolume(
                name = "SD Card",
                path = "/storage/1234-5678",
                fsType = null,
                totalBytes = -1L,
                availableBytes = -1L,
                removable = true,
                primary = false,
            ),
        )

        assertEquals(DataStatus.Unavailable, volume.fsType.status)
        assertEquals(DataStatus.Unavailable, volume.totalBytes.status)
        assertEquals(DataStatus.Unavailable, volume.usedBytes.status)
        assertEquals(DataStatus.Unavailable, volume.availableBytes.status)
        assertTrue(volume.removable)
    }
}
