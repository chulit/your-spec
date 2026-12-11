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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CameraViewModelTest {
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
    fun emitsContentAndHandlesNoCameras() = runTest {
        val vm = CameraViewModel(FakeDeviceRepository())
        vm.start()
        advanceUntilIdle()
        val state = vm.uiState.value
        assertTrue(state is CameraUiState.Content)
        assertEquals(2, (state as CameraUiState.Content).cameras.size)
        vm.stop()

        val emptyVm = CameraViewModel(FakeDeviceRepository(cameraList = emptyList()))
        emptyVm.start()
        advanceUntilIdle()
        assertEquals(CameraUiState.Unavailable(DataStatus.Unavailable), emptyVm.uiState.value)
        emptyVm.stop()
    }
}
