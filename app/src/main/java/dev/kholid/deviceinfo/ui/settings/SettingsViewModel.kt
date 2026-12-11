package dev.kholid.deviceinfo.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.kholid.deviceinfo.BuildConfig
import dev.kholid.deviceinfo.data.local.AppPreferencesStore
import dev.kholid.deviceinfo.data.local.AppSettings
import dev.kholid.deviceinfo.data.local.TemperatureUnit
import dev.kholid.deviceinfo.data.local.ThemeMode
import dev.kholid.deviceinfo.data.update.AppUpdater
import dev.kholid.deviceinfo.data.update.ReleaseInfo
import dev.kholid.deviceinfo.data.update.UpdateCheckResult
import dev.kholid.deviceinfo.domain.model.OverlayMetric
import dev.kholid.deviceinfo.domain.model.PrivilegeMode
import dev.kholid.deviceinfo.domain.model.PrivilegeStatus
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val privilegeStatus: PrivilegeStatus = PrivilegeStatus(PrivilegeMode.NONE, false, false),
    val checkingUpdate: Boolean = false,
    val downloadingUpdate: Boolean = false,
    val downloadProgress: Float? = null,
    val downloadedBytes: Long = 0L,
    val totalDownloadBytes: Long = -1L,
    val updateResult: UpdateCheckResult? = null,
    val updateError: String? = null,
)

class SettingsViewModel(
    private val preferencesStore: AppPreferencesStore,
    private val repository: DeviceRepository,
    private val appUpdater: AppUpdater? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                preferencesStore.settings,
                repository.privilegeStatus(),
            ) { settings, priv ->
                _uiState.value.copy(settings = settings, privilegeStatus = priv)
            }.collect { _uiState.value = it }
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            preferencesStore.update { it.copy(dynamicColor = enabled) }
        }
    }

    fun setAccentIndex(index: Int) {
        viewModelScope.launch {
            preferencesStore.update { it.copy(accentIndex = index) }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesStore.update { it.copy(themeMode = mode) }
        }
    }

    fun setTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch {
            preferencesStore.update { it.copy(temperatureUnit = unit) }
        }
    }

    fun setSamplingIntervalMs(intervalMs: Long) {
        viewModelScope.launch {
            preferencesStore.update { it.copy(samplingIntervalMs = intervalMs) }
        }
    }

    fun toggleOverlayMetric(metric: OverlayMetric) {
        viewModelScope.launch {
            preferencesStore.update { current ->
                val updated = if (metric in current.overlayMetrics) {
                    if (current.overlayMetrics.size > 1) current.overlayMetrics - metric else current.overlayMetrics
                } else {
                    current.overlayMetrics + metric
                }
                current.copy(overlayMetrics = updated)
            }
        }
    }

    fun checkForUpdate() {
        val updater = appUpdater ?: return
        _uiState.value = _uiState.value.copy(checkingUpdate = true, updateError = null)
        viewModelScope.launch {
            val result = updater.checkLatestRelease(BuildConfig.VERSION_NAME)
            _uiState.value = _uiState.value.copy(checkingUpdate = false, updateResult = result)
        }
    }

    fun downloadAndInstall(release: ReleaseInfo) {
        val updater = appUpdater ?: return
        val url = release.apkDownloadUrl ?: return
        _uiState.value = _uiState.value.copy(
            downloadingUpdate = true,
            downloadProgress = 0f,
            downloadedBytes = 0L,
            totalDownloadBytes = -1L,
            updateError = null,
        )
        viewModelScope.launch {
            val res = updater.downloadApk(
                url = url,
                fileName = release.apkFileName ?: "yourspec-${release.versionName}.apk",
                onProgress = { downloaded, total ->
                    val fraction = if (total > 0L) (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f) else null
                    _uiState.value = _uiState.value.copy(
                        downloadProgress = fraction,
                        downloadedBytes = downloaded,
                        totalDownloadBytes = total,
                    )
                },
            )
            res.fold(
                onSuccess = { file ->
                    _uiState.value = _uiState.value.copy(downloadingUpdate = false, downloadProgress = null)
                    updater.installApk(file)
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        downloadingUpdate = false,
                        downloadProgress = null,
                        updateError = err.message ?: "Gagal mengunduh pembaruan",
                    )
                },
            )
        }
    }

    companion object {
        fun factory(
            preferencesStore: AppPreferencesStore,
            repository: DeviceRepository,
            appUpdater: AppUpdater? = null,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { SettingsViewModel(preferencesStore, repository, appUpdater) }
        }
    }
}
