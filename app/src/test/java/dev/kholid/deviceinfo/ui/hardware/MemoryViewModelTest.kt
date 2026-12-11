package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.MemoryDetail
import dev.kholid.deviceinfo.domain.model.Metric
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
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
class MemoryViewModelTest {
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
    fun emitsContentFromRepository() = runTest {
        val vm = MemoryViewModel(FakeDeviceRepository())
        vm.start()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state is MemoryUiState.Content)
        assertEquals(12L * 1024 * 1024 * 1024, (state as MemoryUiState.Content).detail.totalBytes.value)
        vm.stop()
    }

    @Test
    fun emitsUnavailableWhenBothTotalAndAvailableMissing() = runTest {
        val empty = MemoryDetail(
            totalBytes = Metric.missing(),
            availableBytes = Metric.missing(),
            usedBytes = Metric.missing(),
            cachedBytes = Metric.missing(),
            swapTotalBytes = Metric.missing(),
            swapFreeBytes = Metric.missing(),
            lowMemory = Metric.missing(),
            topProcesses = emptyList(),
        )
        val vm = MemoryViewModel(FakeDeviceRepository(memoryDetail = empty))
        vm.start()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(MemoryUiState.Unavailable(DataStatus.Unavailable), state)
        vm.stop()
    }
}
