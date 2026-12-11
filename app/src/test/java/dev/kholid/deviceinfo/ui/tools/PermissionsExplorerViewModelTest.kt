package dev.kholid.deviceinfo.ui.tools

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.PermissionCategory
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
class PermissionsExplorerViewModelTest {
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
    fun filtersSystemAppsAndCategoryAndExposesAll12Tools() = runTest {
        assertEquals(12, ToolEntry.entries.size)

        val vm = PermissionsExplorerViewModel(FakeDeviceRepository())
        vm.start()
        advanceUntilIdle()

        val userOnly = vm.uiState.value as PermissionsExplorerUiState.Content
        assertEquals(1, userOnly.apps.size)

        vm.toggleIncludeSystem()
        advanceUntilIdle()
        val withSystem = vm.uiState.value as PermissionsExplorerUiState.Content
        assertEquals(2, withSystem.apps.size)

        vm.selectCategory(PermissionCategory.CAMERA_MIC)
        advanceUntilIdle()
        val cameraOnly = vm.uiState.value as PermissionsExplorerUiState.Content
        assertEquals(1, cameraOnly.apps.size)
        assertEquals("com.android.systemui", cameraOnly.apps[0].packageName)
        vm.stop()
    }
}
