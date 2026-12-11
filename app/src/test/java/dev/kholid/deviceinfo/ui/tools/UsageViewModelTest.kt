package dev.kholid.deviceinfo.ui.tools

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.UsageTimeRange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UsageViewModelTest {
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
    fun screenTimeSwitchesRangesAndHandlesMissingPermission() = runTest {
        val vm = ScreenTimeViewModel(FakeDeviceRepository())
        vm.start()
        advanceUntilIdle()
        val today = vm.uiState.value as ScreenTimeUiState.Content
        assertEquals(45 * 60_000L, today.items[0].foregroundTimeMs)

        vm.selectRange(UsageTimeRange.SEVEN_DAYS)
        advanceUntilIdle()
        val week = vm.uiState.value as ScreenTimeUiState.Content
        assertEquals(7 * 45 * 60_000L, week.items[0].foregroundTimeMs)
        vm.stop()

        val deniedVm = ScreenTimeViewModel(
            FakeDeviceRepository(appUsageList = Metric.missing(DataStatus.PermissionRequired)),
        )
        deniedVm.start()
        advanceUntilIdle()
        assertEquals(
            ScreenTimeUiState.Unavailable(DataStatus.PermissionRequired),
            deniedVm.uiState.value,
        )
        deniedVm.stop()
    }

    @Test
    fun networkUsageSwitchesRanges() = runTest {
        val vm = NetworkUsageViewModel(FakeDeviceRepository())
        vm.start()
        advanceUntilIdle()
        val sevenDays = vm.uiState.value as NetworkUsageUiState.Content
        assertEquals(UsageTimeRange.SEVEN_DAYS, sevenDays.range)
        vm.selectRange(UsageTimeRange.THIRTY_DAYS)
        advanceUntilIdle()
        val thirtyDays = vm.uiState.value as NetworkUsageUiState.Content
        assertEquals(UsageTimeRange.THIRTY_DAYS, thirtyDays.range)
        vm.stop()
    }
}
