package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.DataStatus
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SensorsViewModelTest {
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
    fun selectsSensorPausesAndHandlesEmptyList() = runTest {
        val vm = SensorsViewModel(FakeDeviceRepository())
        vm.start()
        advanceUntilIdle()

        val content = vm.uiState.value as SensorsUiState.Content
        assertEquals(3, content.sensors.size)
        assertNotNull(content.reading)

        vm.togglePause()
        advanceUntilIdle()
        val pausedState = vm.uiState.value as SensorsUiState.Content
        assertTrue(pausedState.paused)
        assertNull(pausedState.reading)
        vm.stop()

        val emptyVm = SensorsViewModel(FakeDeviceRepository(sensorList = emptyList()))
        emptyVm.start()
        advanceUntilIdle()
        assertEquals(SensorsUiState.Unavailable(DataStatus.Unavailable), emptyVm.uiState.value)
        emptyVm.stop()
    }
}
