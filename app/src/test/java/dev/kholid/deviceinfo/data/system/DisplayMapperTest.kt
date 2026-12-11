package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.DataStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DisplayMapperTest {
    @Test
    fun mapsRawDisplayMetricsAndDiagonalSize() {
        val detail = mapRawDisplay(
            RawDisplay(
                widthPx = 1080,
                heightPx = 2400,
                densityDpi = 420,
                densityScale = 2.625f,
                xdpi = 395f,
                ydpi = 395f,
                activeRefreshRateHz = 120f,
                supportedModes = listOf(
                    RawDisplayMode(1080, 2400, 60f),
                    RawDisplayMode(1080, 2400, 120f),
                ),
                hdrTypes = listOf("HDR10", "HLG"),
                cutoutCount = 1,
                cutoutSummary = "Atas tengah (120×90 px)",
            ),
        )

        assertEquals(1080, detail.widthPx.value)
        assertEquals(2400, detail.heightPx.value)
        assertEquals(420, detail.densityDpi.value)
        assertEquals(120f, detail.activeRefreshRateHz.value)
        assertEquals(2, detail.supportedModes.size)
        assertTrue(detail.hdrSupported)
        assertEquals(listOf("HDR10", "HLG"), detail.hdrTypes)
        assertTrue(detail.hasCutout)
        assertEquals("Atas tengah (120×90 px)", detail.cutoutSummary.value)
        val inches = detail.sizeInches.value!!
        assertTrue("Expected ~6.67 in, got $inches", inches in 6.5f..6.8f)
    }

    @Test
    fun marksZeroDpiAsUnavailableSize() {
        val detail = mapRawDisplay(
            RawDisplay(
                widthPx = 1080,
                heightPx = 2400,
                densityDpi = 0,
                densityScale = 0f,
                xdpi = 0f,
                ydpi = 0f,
                activeRefreshRateHz = 0f,
                supportedModes = emptyList(),
                hdrTypes = emptyList(),
                cutoutCount = 0,
                cutoutSummary = null,
            ),
        )

        assertEquals(DataStatus.Unavailable, detail.sizeInches.status)
        assertEquals(DataStatus.Unavailable, detail.activeRefreshRateHz.status)
        assertFalse(detail.hdrSupported)
        assertFalse(detail.hasCutout)
    }
}
