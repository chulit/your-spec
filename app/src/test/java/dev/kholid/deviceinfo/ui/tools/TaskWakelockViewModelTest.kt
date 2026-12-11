package dev.kholid.deviceinfo.ui.tools

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.WakelocksSnapshot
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
class TaskWakelockViewModelTest {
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
    fun emitsProcessesAndPrivilegeRequiredWakelocks() = runTest {
        val taskVm = TaskManagerViewModel(FakeDeviceRepository())
        taskVm.start()
        advanceUntilIdle()
        val taskState = taskVm.uiState.value as TaskManagerUiState.Content
        assertEquals(2, taskState.snapshot.processes.size)
        taskVm.stop()

        val wlVm = WakelocksViewModel(
            FakeDeviceRepository(
                wakelocksSnapshot = WakelocksSnapshot(
                    wakelocks = Metric.missing(DataStatus.PrivilegeRequired),
                    alarms = Metric.missing(DataStatus.PrivilegeRequired),
                ),
            ),
        )
        wlVm.start()
        advanceUntilIdle()
        val wlState = wlVm.uiState.value as WakelocksUiState.Content
        assertEquals(DataStatus.PrivilegeRequired, wlState.snapshot.wakelocks.status)
        wlVm.stop()
    }
}
