package dev.kholid.deviceinfo.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.kholid.deviceinfo.data.local.AppPreferencesStore
import dev.kholid.deviceinfo.data.local.AppSettings
import dev.kholid.deviceinfo.data.local.TemperatureUnit
import dev.kholid.deviceinfo.data.local.ThemeMode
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
)

class SettingsViewModel(
    private val preferencesStore: AppPreferencesStore,
    private val repository: DeviceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                preferencesStore.settings,
                repository.privilegeStatus(),
            ) { settings, priv ->
                SettingsUiState(settings = settings, privilegeStatus = priv)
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

    companion object {
        fun factory(
            preferencesStore: AppPreferencesStore,
            repository: DeviceRepository,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { SettingsViewModel(preferencesStore, repository) }
        }
    }
}
