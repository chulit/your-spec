package dev.kholid.deviceinfo.ui.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.GnssInfo
import dev.kholid.deviceinfo.domain.model.WifiNetwork
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface WifiScannerUiState {
    data object Loading : WifiScannerUiState
    data class Content(val networks: List<WifiNetwork>) : WifiScannerUiState
    data class Unavailable(val status: DataStatus) : WifiScannerUiState
}

sealed interface GpsStatusUiState {
    data object Loading : GpsStatusUiState
    data class Content(val info: GnssInfo) : GpsStatusUiState
    data class Unavailable(val status: DataStatus) : GpsStatusUiState
}

class WifiScannerViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<WifiScannerUiState>(WifiScannerUiState.Loading)
    val uiState: StateFlow<WifiScannerUiState> = _uiState.asStateFlow()
    private var job: Job? = null

    fun scan() {
        stop()
        start()
    }

    fun start() {
        if (job != null) return
        job = viewModelScope.launch {
            repository.nearbyWifi()
                .catch { err ->
                    _uiState.value = WifiScannerUiState.Unavailable(
                        DataStatus.Error(err.message ?: err.javaClass.simpleName),
                    )
                }
                .collect { metric ->
                    val list = metric.value
                    _uiState.value = if (list != null) {
                        WifiScannerUiState.Content(list)
                    } else {
                        WifiScannerUiState.Unavailable(metric.status)
                    }
                }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    override fun onCleared() {
        stop()
        super.onCleared()
    }

    companion object {
        fun factory(repository: DeviceRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { WifiScannerViewModel(repository) }
        }
    }
}

class GpsStatusViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<GpsStatusUiState>(GpsStatusUiState.Loading)
    val uiState: StateFlow<GpsStatusUiState> = _uiState.asStateFlow()
    private var job: Job? = null

    fun refresh() {
        stop()
        start()
    }

    fun start() {
        if (job != null) return
        job = viewModelScope.launch {
            repository.gnssStatus()
                .catch { err ->
                    _uiState.value = GpsStatusUiState.Unavailable(
                        DataStatus.Error(err.message ?: err.javaClass.simpleName),
                    )
                }
                .collect { metric ->
                    val info = metric.value
                    _uiState.value = if (info != null) {
                        GpsStatusUiState.Content(info)
                    } else {
                        GpsStatusUiState.Unavailable(metric.status)
                    }
                }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    override fun onCleared() {
        stop()
        super.onCleared()
    }

    companion object {
        fun factory(repository: DeviceRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { GpsStatusViewModel(repository) }
        }
    }
}
