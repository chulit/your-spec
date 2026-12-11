package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.StorageDetail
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
class StorageViewModelTest {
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
    fun emitsContentAndUnavailableForEmptyVolumes() = runTest {
        val vm = StorageViewModel(FakeDeviceRepository())
        vm.start()
        advanceUntilIdle()
        assertTrue(vm.uiState.value is StorageUiState.Content)
        vm.stop()

        val emptyVm = StorageViewModel(FakeDeviceRepository(storageDetail = StorageDetail(emptyList())))
        emptyVm.start()
        advanceUntilIdle()
        assertEquals(StorageUiState.Unavailable(DataStatus.Unavailable), emptyVm.uiState.value)
        emptyVm.stop()
    }
}
