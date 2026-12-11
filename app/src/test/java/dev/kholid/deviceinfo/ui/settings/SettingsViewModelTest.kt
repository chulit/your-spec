package dev.kholid.deviceinfo.ui.settings

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.data.local.InMemoryAppPreferencesStore
import dev.kholid.deviceinfo.data.local.TemperatureUnit
import dev.kholid.deviceinfo.data.local.ThemeMode
import dev.kholid.deviceinfo.data.update.AppUpdater
import dev.kholid.deviceinfo.data.update.ReleaseInfo
import dev.kholid.deviceinfo.data.update.UpdateCheckResult
import java.io.File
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

    @Test
    fun tracksApkDownloadProgressAndInstallsOnSuccess() = runTest {
        var installedFile: File? = null
        val progressEvents = mutableListOf<Long>()
        val fakeUpdater = object : AppUpdater {
            override suspend fun checkLatestRelease(currentVersion: String): UpdateCheckResult =
                UpdateCheckResult.UpToDate(currentVersion)

            override suspend fun downloadApk(
                url: String,
                fileName: String,
                onProgress: (Long, Long) -> Unit,
            ): Result<File> {
                onProgress(512_000L, 1_024_000L)
                progressEvents.add(512_000L)
                onProgress(1_024_000L, 1_024_000L)
                progressEvents.add(1_024_000L)
                return Result.success(File(fileName))
            }

            override fun installApk(apkFile: File) {
                installedFile = apkFile
            }
        }

        val vm = SettingsViewModel(InMemoryAppPreferencesStore(), FakeDeviceRepository(), fakeUpdater)
        val release = ReleaseInfo(
            tagName = "v0.26.0",
            versionName = "0.26.0",
            releaseNotes = "",
            apkDownloadUrl = "https://example.com/app.apk",
            apkFileName = "app.apk",
            htmlUrl = "",
        )
        vm.downloadAndInstall(release)
        advanceUntilIdle()

        assertEquals(listOf(512_000L, 1_024_000L), progressEvents)
        assertEquals(1_024_000L, vm.uiState.value.downloadedBytes)
        assertEquals(1_024_000L, vm.uiState.value.totalDownloadBytes)
        assertFalse(vm.uiState.value.downloadingUpdate)
        assertEquals("app.apk", installedFile?.name)
    }
}
