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
class GpuViewModelTest {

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
    fun `starts in loading and then shows gpu content`() = runTest(dispatcher) {
        val viewModel = GpuViewModel(FakeDeviceRepository())

        assertEquals(GpuUiState.Loading, viewModel.uiState.value)

        viewModel.start()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is GpuUiState.Content)
        val detail = (state as GpuUiState.Content).detail
        assertEquals("ARM", detail.vendor.value)
        assertEquals("Mali-G715 MC10", detail.renderer.value)
        assertEquals("OpenGL ES 3.2", detail.glVersion.value)
        assertTrue(detail.vulkanSupported)
        assertEquals("1.3", detail.vulkanApiVersion.value)
        assertEquals(0.42f, detail.utilization.value)
    }

    @Test
    fun `updates content when a new gpu sample arrives`() = runTest(dispatcher) {
        val repository = ControllableRepository(FakeDeviceRepository.sampleGpuDetail())
        val viewModel = GpuViewModel(repository)

        viewModel.start()
        advanceUntilIdle()
        assertEquals(
            "Mali-G715 MC10",
            (viewModel.uiState.value as GpuUiState.Content).detail.renderer.value,
        )

        repository.emit(
            FakeDeviceRepository.sampleGpuDetail().copy(
                renderer = Metric.available("Other GPU"),
            ),
        )
        advanceUntilIdle()

        assertEquals(
            "Other GPU",
            (viewModel.uiState.value as GpuUiState.Content).detail.renderer.value,
        )
    }

    @Test
    fun `shows unavailable when repository has no gpu data`() = runTest(dispatcher) {
        val viewModel = GpuViewModel(
            FakeDeviceRepository(gpuDetail = FakeDeviceRepository.emptyGpuDetail()),
        )

        viewModel.start()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is GpuUiState.Unavailable)
        assertEquals(DataStatus.Unavailable, (state as GpuUiState.Unavailable).status)
    }

    @Test
    fun `maps repository error to unavailable with reason`() = runTest(dispatcher) {
        val viewModel = GpuViewModel(FailingRepository())

        viewModel.start()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is GpuUiState.Unavailable)
        assertEquals(
            DataStatus.Error("sysfs tidak terbaca"),
            (state as GpuUiState.Unavailable).status,
        )
    }

    @Test
    fun `stopping sampling ignores later samples`() = runTest(dispatcher) {
        val repository = ControllableRepository(FakeDeviceRepository.sampleGpuDetail())
        val viewModel = GpuViewModel(repository)

        viewModel.start()
        advanceUntilIdle()
        assertEquals(
            "Mali-G715 MC10",
            (viewModel.uiState.value as GpuUiState.Content).detail.renderer.value,
        )

        viewModel.stop()
        repository.emit(
            FakeDeviceRepository.sampleGpuDetail().copy(
                renderer = Metric.available("Other GPU"),
            ),
        )
        advanceTimeBy(2_000)

        assertEquals(
            "Mali-G715 MC10",
            (viewModel.uiState.value as GpuUiState.Content).detail.renderer.value,
        )
    }

    @Test
    fun `empty detail is empty when vulkan unsupported and everything missing`() {
        val detail = FakeDeviceRepository.emptyGpuDetail()

        assertTrue(detail.isEmpty)
        assertTrue(!FakeDeviceRepository.sampleGpuDetail().isEmpty)
    }

    private class ControllableRepository(initial: GpuDetail) : DeviceRepository {
        private val detailFlow = MutableStateFlow(initial)

        fun emit(detail: GpuDetail) {
            detailFlow.value = detail
        }

        override fun deviceIdentity(): Flow<DeviceIdentity> =
            flowOf(FakeDeviceRepository.sampleIdentity())

        override fun liveMetrics(): Flow<LiveMetrics> =
            flowOf(FakeDeviceRepository.sampleLiveMetrics())

        override fun cpuDetail(): Flow<CpuDetail> =
            flowOf(FakeDeviceRepository.sampleCpuDetail())

        override fun gpuDetail(): Flow<GpuDetail> = detailFlow
    }

    private class FailingRepository : DeviceRepository {
        override fun deviceIdentity(): Flow<DeviceIdentity> =
            flowOf(FakeDeviceRepository.sampleIdentity())

        override fun liveMetrics(): Flow<LiveMetrics> =
            flowOf(FakeDeviceRepository.sampleLiveMetrics())

        override fun cpuDetail(): Flow<CpuDetail> =
            flowOf(FakeDeviceRepository.sampleCpuDetail())

        override fun gpuDetail(): Flow<GpuDetail> = flow {
            throw IllegalStateException("sysfs tidak terbaca")
        }
    }
}
