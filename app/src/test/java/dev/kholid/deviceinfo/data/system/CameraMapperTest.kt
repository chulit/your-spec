package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.CameraFacing
import dev.kholid.deviceinfo.domain.model.DataStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraMapperTest {
    @Test
    fun mapsCameraCharacteristicsAndMegapixels() {
        val cam = mapRawCamera(
            RawCamera(
                id = "0",
                lensFacing = 1,
                pixelWidth = 8160,
                pixelHeight = 6144,
                aperture = 1.68f,
                focalLengthMm = 6.9f,
                maxZoom = 8.0f,
                flashAvailable = true,
                oisSupported = true,
                afModes = listOf("Continuous Picture", "Auto"),
            ),
        )

        assertEquals(CameraFacing.BACK, cam.facing)
        assertEquals(50.1f, cam.megapixel.value)
        assertEquals("8160 × 6144", cam.resolutionPx.value)
        assertEquals(1.68f, cam.aperture.value)
        assertEquals(8.0f, cam.maxZoom.value)
        assertTrue(cam.hasFlash.value == true)
        assertTrue(cam.hasOis.value == true)
    }

    @Test
    fun marksMissingCharacteristicsAsUnavailable() {
        val cam = mapRawCamera(
            RawCamera(
                id = "1",
                lensFacing = null,
                pixelWidth = null,
                pixelHeight = null,
                aperture = null,
                focalLengthMm = null,
                maxZoom = null,
                flashAvailable = null,
                oisSupported = null,
                afModes = emptyList(),
            ),
        )

        assertEquals(CameraFacing.UNKNOWN, cam.facing)
        assertEquals(DataStatus.Unavailable, cam.megapixel.status)
        assertEquals(DataStatus.Unavailable, cam.aperture.status)
        assertEquals(DataStatus.Unavailable, cam.hasOis.status)
        assertEquals(DataStatus.Unavailable, cam.afModes.status)
    }
}
