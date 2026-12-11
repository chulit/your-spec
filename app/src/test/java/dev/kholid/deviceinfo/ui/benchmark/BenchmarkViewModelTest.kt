package dev.kholid.deviceinfo.ui.benchmark

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BenchmarkViewModelTest {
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
    fun runsCpuAndMemoryToCompletionAndSupportsCancel() = runTest {
        val vm = BenchmarkViewModel(FakeDeviceRepository(benchmarkStepDelayMs = 50L))
        vm.startBenchmark()
        advanceUntilIdle()

        assertFalse(vm.uiState.value.running)
        assertNotNull(vm.uiState.value.totalScore)
        assertEquals(7320, vm.uiState.value.totalScore)
        assertEquals(4, vm.uiState.value.progress?.timeline?.size)
        assertEquals(2, vm.uiState.value.history.size)

        vm.toggleCompareRun(1L)
        vm.toggleCompareRun(2L)
        assertEquals(listOf(1L, 2L), vm.uiState.value.compareIds)

        vm.startBenchmark()
        advanceTimeBy(10L)
        runCurrent()
        assertTrue(vm.uiState.value.running)
        vm.cancelBenchmark()
        assertFalse(vm.uiState.value.running)
        assertTrue(vm.uiState.value.cancelled)
    }
}
