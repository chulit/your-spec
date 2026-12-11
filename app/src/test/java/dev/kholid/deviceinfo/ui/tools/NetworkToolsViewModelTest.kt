package dev.kholid.deviceinfo.ui.tools

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.NetworkProbeType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NetworkToolsViewModelTest {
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
    fun runsLanScanAndNetworkProbe() = runTest {
        val mapperVm = NetworkMapperViewModel(FakeDeviceRepository())
        mapperVm.startScan()
        advanceUntilIdle()
        assertEquals(2, mapperVm.state.value.devices.size)

        val utilVm = NetworkUtilitiesViewModel(FakeDeviceRepository())
        utilVm.selectType(NetworkProbeType.PING)
        utilVm.updateHost("1.1.1.1")
        utilVm.runProbe()
        advanceUntilIdle()
        assertNotNull(utilVm.state.value.result)
        assertTrue(utilVm.state.value.result?.success == true)
    }
}
