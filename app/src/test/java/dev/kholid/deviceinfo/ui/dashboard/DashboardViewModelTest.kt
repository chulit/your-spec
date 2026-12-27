package dev.kholid.deviceinfo.ui.dashboard

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.HealthSummary
import dev.kholid.deviceinfo.domain.model.LiveMetrics
import dev.kholid.deviceinfo.domain.model.Metric
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `starts with skeleton content and then shows identity with live metrics`() = runTest(dispatcher) {
        val viewModel = DashboardViewModel(FakeDeviceRepository())

        // Tanpa layar loading: state awal kerangka Content bernilai "—".
        val initial = viewModel.uiState.value
        assertTrue(initial is DashboardUiState.Content)
        assertEquals(null, (initial as DashboardUiState.Content).live.cpuLoad.value)

        viewModel.start()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is DashboardUiState.Content)
        val content = state as DashboardUiState.Content
        assertEquals("Pixel 8 Pro", content.identity.model.value)
        assertEquals(0.37f, content.live.cpuLoad.value)
        assertEquals(62, HealthSummary.from(content.live).overall.value)
    }

    @Test
    fun `updates gauges when a new live sample arrives`() = runTest(dispatcher) {
        val first = FakeDeviceRepository.sampleLiveMetrics()
        val second = first.copy(cpuLoad = Metric.available(0.9f))
        val viewModel = DashboardViewModel(
            FakeDeviceRepository(liveSnapshots = listOf(first, second)),
        )

        viewModel.start()
        advanceTimeBy(100)

        assertEquals(
            0.37f,
            (viewModel.uiState.value as DashboardUiState.Content).live.cpuLoad.value,
        )

        advanceTimeBy(1_000)

        assertEquals(
            0.9f,
            (viewModel.uiState.value as DashboardUiState.Content).live.cpuLoad.value,
        )
        advanceUntilIdle()
    }

    @Test
    fun `keeps content and exposes status when a single metric fails`() = runTest(dispatcher) {
        val live = FakeDeviceRepository.sampleLiveMetrics().copy(
            cpuLoad = Metric.missing(DataStatus.Error("CPU tidak terbaca")),
        )
        val viewModel = DashboardViewModel(
            FakeDeviceRepository(liveSnapshots = listOf(live)),
        )

        viewModel.start()
        advanceUntilIdle()

        val content = viewModel.uiState.value as DashboardUiState.Content
        assertEquals(null, content.live.cpuLoad.value)
        assertEquals(DataStatus.Error("CPU tidak terbaca"), content.live.cpuLoad.status)
        assertEquals(0.61f, content.live.memoryUsed.value)
    }

    @Test
    fun `shows unavailable when repository has no device data`() = runTest(dispatcher) {
        val viewModel = DashboardViewModel(
            FakeDeviceRepository(FakeDeviceRepository.emptyIdentity()),
        )

        viewModel.start()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is DashboardUiState.Unavailable)
        assertEquals(DataStatus.Unavailable, (state as DashboardUiState.Unavailable).status)
    }

    @Test
    fun `refresh reloads device data`() = runTest(dispatcher) {
        val viewModel = DashboardViewModel(FakeDeviceRepository())
        viewModel.start()
        advanceUntilIdle()

        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is DashboardUiState.Content)
        assertEquals(0.37f, (state as DashboardUiState.Content).live.cpuLoad.value)
    }

    @Test
    fun `stopping monitoring cancels live sampling`() = runTest(dispatcher) {
        val first = FakeDeviceRepository.sampleLiveMetrics()
        val second = first.copy(cpuLoad = Metric.available(0.9f))
        val viewModel = DashboardViewModel(
            FakeDeviceRepository(liveSnapshots = listOf(first, second)),
        )

        viewModel.start()
        advanceTimeBy(100)
        assertEquals(
            0.37f,
            (viewModel.uiState.value as DashboardUiState.Content).live.cpuLoad.value,
        )

        viewModel.stop()
        advanceTimeBy(2_000)

        assertEquals(
            0.37f,
            (viewModel.uiState.value as DashboardUiState.Content).live.cpuLoad.value,
        )
    }

    @Test
    fun `live metrics flow contains values for gauges`() = runTest(dispatcher) {
        val snapshot: LiveMetrics = FakeDeviceRepository.sampleLiveMetrics()
        assertEquals(0.82f, snapshot.batteryLevel.value)
        assertEquals(38.5f, snapshot.batteryTemperatureC.value)
    }
}
