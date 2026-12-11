package dev.kholid.deviceinfo.ui.tools

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.DataStatus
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WifiAndGnssViewModelTest {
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
    fun emitsWifiScanResultsAndHandlesPermissionDenied() = runTest {
        val vm = WifiScannerViewModel(FakeDeviceRepository())
        vm.start()
        advanceUntilIdle()
        assertEquals(2, (vm.uiState.value as WifiScannerUiState.Content).networks.size)
        vm.stop()

        val denied = WifiScannerViewModel(
            FakeDeviceRepository(nearbyWifiList = Metric.missing(DataStatus.PermissionRequired)),
        )
        denied.start()
        advanceUntilIdle()
        assertEquals(WifiScannerUiState.Unavailable(DataStatus.PermissionRequired), denied.uiState.value)
        denied.stop()
    }

    @Test
    fun emitsGnssSatellites() = runTest {
        val vm = GpsStatusViewModel(FakeDeviceRepository())
        vm.start()
        advanceUntilIdle()
        val content = vm.uiState.value as GpsStatusUiState.Content
        assertEquals(9, content.info.satellitesUsed)
        vm.stop()
    }
}
