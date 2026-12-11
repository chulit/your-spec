package dev.kholid.deviceinfo.ui.settings

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.data.local.InMemoryAppPreferencesStore
import dev.kholid.deviceinfo.data.local.TemperatureUnit
import dev.kholid.deviceinfo.data.local.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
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
    fun persistsThemeUnitAndSamplingIntervalChanges() = runTest {
        val store = InMemoryAppPreferencesStore()
        val vm = SettingsViewModel(store, FakeDeviceRepository())
        advanceUntilIdle()

        vm.setDynamicColor(false)
        vm.setAccentIndex(1)
        vm.setThemeMode(ThemeMode.DARK)
        vm.setTemperatureUnit(TemperatureUnit.FAHRENHEIT)
        vm.setSamplingIntervalMs(2000L)
        advanceUntilIdle()

        val s = vm.uiState.value.settings
        assertFalse(s.dynamicColor)
        assertEquals(1, s.accentIndex)
        assertEquals(ThemeMode.DARK, s.themeMode)
        assertEquals(TemperatureUnit.FAHRENHEIT, s.temperatureUnit)
        assertEquals(2000L, s.samplingIntervalMs)
    }
}
