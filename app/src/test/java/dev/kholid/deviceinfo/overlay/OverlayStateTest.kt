package dev.kholid.deviceinfo.overlay

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.data.local.InMemoryAppPreferencesStore
import dev.kholid.deviceinfo.domain.model.OverlayMetric
import dev.kholid.deviceinfo.domain.model.OverlayState
import dev.kholid.deviceinfo.domain.model.formatOverlaySummary
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OverlayStateTest {
    @Test
    fun stopsSamplingWhenScreenOffAndFormatsSelectedMetrics() {
        val active = OverlayState(enabled = true, screenOn = true)
        assertTrue(active.shouldSample)
        assertFalse(active.copy(screenOn = false).shouldSample)
        assertFalse(active.copy(enabled = false).shouldSample)

        val summary = formatOverlaySummary(
            setOf(OverlayMetric.CPU, OverlayMetric.TEMP),
            FakeDeviceRepository.sampleLiveMetrics(),
        )
        assertEquals("CPU 37% · T 38.5°C", summary)
    }

    @Test
    fun persistsOverlayPositionAndMetrics() = runTest {
        val store = InMemoryAppPreferencesStore()
        store.update {
            it.copy(
                overlayMetrics = setOf(OverlayMetric.RAM),
                overlayX = 100,
                overlayY = 250,
            )
        }
        val saved = store.settings.first()
        assertEquals(setOf(OverlayMetric.RAM), saved.overlayMetrics)
        assertEquals(100, saved.overlayX)
        assertEquals(250, saved.overlayY)
    }
}
