package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.CpuDetail
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import dev.kholid.deviceinfo.domain.model.GpuDetail
import dev.kholid.deviceinfo.domain.model.LiveMetrics
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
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
class CpuViewModelTest {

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
    fun `starts in loading and then shows cpu content`() = runTest(dispatcher) {
        val viewModel = CpuViewModel(FakeDeviceRepository())

        assertEquals(CpuUiState.Loading, viewModel.uiState.value)

        viewModel.start()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is CpuUiState.Content)
        val detail = (state as CpuUiState.Content).detail
        assertEquals(8, detail.cores.size)
        assertEquals(3, detail.clusters.size)
        assertEquals("Google Tensor G3", detail.hardware.value)
        assertEquals(0.18f, detail.cores.first().load.value)
    }

    @Test
    fun `updates content when a new cpu sample arrives`() = runTest(dispatcher) {
        val repository = ControllableRepository(FakeDeviceRepository.sampleCpuDetail())
        val viewModel = CpuViewModel(repository)

        viewModel.start()
        advanceUntilIdle()
        assertEquals(
            "Google Tensor G3",
            (viewModel.uiState.value as CpuUiState.Content).detail.hardware.value,
        )

        repository.emit(
            FakeDeviceRepository.sampleCpuDetail().copy(
                hardware = Metric.available("Other SoC"),
            ),
        )
        advanceUntilIdle()

        assertEquals(
            "Other SoC",
            (viewModel.uiState.value as CpuUiState.Content).detail.hardware.value,
        )
    }

    @Test
    fun `shows unavailable when repository has no cpu data`() = runTest(dispatcher) {
        val viewModel = CpuViewModel(
            FakeDeviceRepository(cpuDetail = FakeDeviceRepository.emptyCpuDetail()),
        )

        viewModel.start()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is CpuUiState.Unavailable)
        assertEquals(DataStatus.Unavailable, (state as CpuUiState.Unavailable).status)
    }

    @Test
    fun `maps repository error to unavailable with reason`() = runTest(dispatcher) {
        val viewModel = CpuViewModel(FailingRepository())

        viewModel.start()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is CpuUiState.Unavailable)
        assertEquals(
            DataStatus.Error("sysfs tidak terbaca"),
            (state as CpuUiState.Unavailable).status,
        )
    }

    @Test
    fun `stopping sampling ignores later samples`() = runTest(dispatcher) {
        val repository = ControllableRepository(FakeDeviceRepository.sampleCpuDetail())
        val viewModel = CpuViewModel(repository)

        viewModel.start()
        advanceUntilIdle()
        assertEquals(
            "Google Tensor G3",
            (viewModel.uiState.value as CpuUiState.Content).detail.hardware.value,
        )

        viewModel.stop()
        repository.emit(
            FakeDeviceRepository.sampleCpuDetail().copy(
                hardware = Metric.available("Other SoC"),
            ),
        )
        advanceTimeBy(2_000)

        assertEquals(
            "Google Tensor G3",
            (viewModel.uiState.value as CpuUiState.Content).detail.hardware.value,
        )
    }

    private class ControllableRepository(initial: CpuDetail) : DeviceRepository {
        private val detailFlow = MutableStateFlow(initial)

        fun emit(detail: CpuDetail) {
            detailFlow.value = detail
        }

        override fun deviceIdentity(): Flow<DeviceIdentity> =
            flowOf(FakeDeviceRepository.sampleIdentity())

        override fun liveMetrics(): Flow<LiveMetrics> =
            flowOf(FakeDeviceRepository.sampleLiveMetrics())

        override fun cpuDetail(): Flow<CpuDetail> = detailFlow

        override fun gpuDetail(): Flow<GpuDetail> =
            flowOf(FakeDeviceRepository.sampleGpuDetail())
    }

    private class FailingRepository : DeviceRepository {
        override fun deviceIdentity(): Flow<DeviceIdentity> =
            flowOf(FakeDeviceRepository.sampleIdentity())

        override fun liveMetrics(): Flow<LiveMetrics> =
            flowOf(FakeDeviceRepository.sampleLiveMetrics())

        override fun cpuDetail(): Flow<CpuDetail> = flow {
            throw IllegalStateException("sysfs tidak terbaca")
        }

        override fun gpuDetail(): Flow<GpuDetail> =
            flowOf(FakeDeviceRepository.sampleGpuDetail())
    }
}
