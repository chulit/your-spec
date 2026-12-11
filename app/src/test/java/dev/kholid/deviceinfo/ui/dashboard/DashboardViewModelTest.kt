package dev.kholid.deviceinfo.ui.dashboard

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
class DashboardViewModelTest {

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
    fun `starts in loading and then shows identity content`() = runTest(dispatcher) {
        val viewModel = DashboardViewModel(FakeDeviceRepository())

        assertEquals(DashboardUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is DashboardUiState.Content)
        val identity = (state as DashboardUiState.Content).identity
        assertEquals("Pixel 8 Pro", identity.model.value)
    }

    @Test
    fun `shows unavailable when repository has no device data`() = runTest(dispatcher) {
        val viewModel = DashboardViewModel(
            FakeDeviceRepository(FakeDeviceRepository.emptyIdentity()),
        )

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is DashboardUiState.Unavailable)
    }
}
