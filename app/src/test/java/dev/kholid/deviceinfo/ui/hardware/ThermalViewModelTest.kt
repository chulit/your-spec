package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.ThermalDetail
import dev.kholid.deviceinfo.domain.model.ThermalStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ThermalViewModelTest {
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
    fun emitsContentAndWarningFlag() = runTest {
        val vm = ThermalViewModel(FakeDeviceRepository())
        vm.start()
        advanceUntilIdle()
        val state = vm.uiState.value as ThermalUiState.Content
        assertFalse(state.detail.warningActive)
        vm.stop()

        val hot = ThermalDetail(
            status = Metric.available(ThermalStatus.SEVERE),
            headroom = Metric.available(0.1f),
            zones = emptyList(),
            warningActive = true,
        )
        val hotVm = ThermalViewModel(FakeDeviceRepository(thermalDetail = hot))
        hotVm.start()
        advanceUntilIdle()
        assertTrue((hotVm.uiState.value as ThermalUiState.Content).detail.warningActive)
        hotVm.stop()
    }
}
