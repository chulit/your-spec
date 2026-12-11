package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.BatteryTimeRange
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
class BatteryViewModelTest {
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
    fun switchesHistoryRangeAndHandlesEmptyHistory() = runTest {
        val vm = BatteryViewModel(FakeDeviceRepository())
        vm.start()
        advanceUntilIdle()

        val initial = vm.uiState.value as BatteryUiState.Content
        assertEquals(BatteryTimeRange.TWENTY_FOUR_HOURS, initial.range)
        assertEquals(3, initial.history.size)

        vm.selectRange(BatteryTimeRange.ONE_HOUR)
        advanceUntilIdle()
        val oneHour = vm.uiState.value as BatteryUiState.Content
        assertEquals(2, oneHour.history.size)

        vm.selectRange(BatteryTimeRange.SEVEN_DAYS)
        advanceUntilIdle()
        val sevenDays = vm.uiState.value as BatteryUiState.Content
        assertEquals(4, sevenDays.history.size)
        vm.stop()

        val emptyVm = BatteryViewModel(FakeDeviceRepository(batterySamples = emptyList()))
        emptyVm.start()
        advanceUntilIdle()
        val emptyState = emptyVm.uiState.value as BatteryUiState.Content
        assertTrue(emptyState.history.isEmpty())
        emptyVm.stop()
    }
}
