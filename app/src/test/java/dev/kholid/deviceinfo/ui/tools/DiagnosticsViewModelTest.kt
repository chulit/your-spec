package dev.kholid.deviceinfo.ui.tools

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.ExportFormat
import dev.kholid.deviceinfo.domain.model.LogLevel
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
class DiagnosticsViewModelTest {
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
    fun filtersLogcatInspectsManifestAndGeneratesExport() = runTest {
        val logVm = LogcatViewModel(FakeDeviceRepository())
        logVm.setLevel(LogLevel.WARN)
        advanceUntilIdle()
        assertEquals(1, logVm.state.value.entries.size)

        val manVm = ManifestExplorerViewModel(FakeDeviceRepository())
        manVm.start()
        advanceUntilIdle()
        assertEquals(1, manVm.state.value.manifests.size)
        manVm.stop()

        val expVm = ExportViewModel(FakeDeviceRepository())
        expVm.selectFormat(ExportFormat.CSV)
        advanceUntilIdle()
        assertTrue(expVm.state.value.document?.content?.startsWith("key,value") == true)
    }
}
