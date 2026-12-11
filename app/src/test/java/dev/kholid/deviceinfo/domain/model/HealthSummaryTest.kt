package dev.kholid.deviceinfo.domain.model

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class HealthSummaryTest {

    @Test
    fun `computes component scores and overall average`() {
        val summary = HealthSummary.from(FakeDeviceRepository.sampleLiveMetrics())

        assertEquals(82, summary.score(HealthArea.BATTERY))
        assertEquals(100, summary.score(HealthArea.THERMAL))
        assertEquals(26, summary.score(HealthArea.STORAGE))
        assertEquals(39, summary.score(HealthArea.MEMORY))
        assertEquals(62, summary.overall.value)
    }

    @Test
    fun `averages only available components`() {
        val live = FakeDeviceRepository.sampleLiveMetrics().copy(
            batteryLevel = Metric.missing(),
            storageUsed = Metric.missing(),
        )

        val summary = HealthSummary.from(live)

        assertEquals(null, summary.score(HealthArea.BATTERY))
        assertEquals(100, summary.score(HealthArea.THERMAL))
        assertEquals(39, summary.score(HealthArea.MEMORY))
        assertEquals(70, summary.overall.value)
    }

    @Test
    fun `reports unavailable when no component is available`() {
        val summary = HealthSummary.from(FakeDeviceRepository.emptyLiveMetrics())

        assertEquals(null, summary.overall.value)
        assertEquals(DataStatus.Unavailable, summary.overall.status)
    }

    private fun HealthSummary.score(area: HealthArea): Int? =
        components.first { it.area == area }.score.value
}
