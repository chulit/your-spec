package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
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
class ConnectivityViewModelTest {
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
    fun emitsConnectivityAndUsbDevices() = runTest {
        val vm = ConnectivityViewModel(FakeDeviceRepository())
        vm.start()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state is ConnectivityUiState.Content)
        val content = state as ConnectivityUiState.Content
        assertEquals("HomeWiFi", content.connectivity.wifiSsid.value)
        assertEquals(1, content.usbDevices.size)
        vm.stop()
    }
}
