package dev.kholid.deviceinfo.ui.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.kholid.deviceinfo.domain.model.AppNetworkUsage
import dev.kholid.deviceinfo.domain.model.AppUsage
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.UsageTimeRange
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

sealed interface ScreenTimeUiState {
    data object Loading : ScreenTimeUiState
    data class Content(val range: UsageTimeRange, val items: List<AppUsage>) : ScreenTimeUiState
    data class Unavailable(val status: DataStatus) : ScreenTimeUiState
}

sealed interface NetworkUsageUiState {
    data object Loading : NetworkUsageUiState
    data class Content(val range: UsageTimeRange, val items: List<AppNetworkUsage>) : NetworkUsageUiState
    data class Unavailable(val status: DataStatus) : NetworkUsageUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class ScreenTimeViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {
    private val range = MutableStateFlow(UsageTimeRange.TODAY)
    private val _uiState = MutableStateFlow<ScreenTimeUiState>(ScreenTimeUiState.Loading)
    val uiState: StateFlow<ScreenTimeUiState> = _uiState.asStateFlow()
    private var job: Job? = null

    fun selectRange(newRange: UsageTimeRange) {
        range.value = newRange
    }

    fun start() {
        if (job != null) return
        job = viewModelScope.launch {
            range.flatMapLatest { r ->
                repository.screenTime(r).combine(MutableStateFlow(r)) { metric, sel -> sel to metric }
            }
                .catch { error ->
                    _uiState.value = ScreenTimeUiState.Unavailable(
                        DataStatus.Error(error.message ?: error.javaClass.simpleName),
                    )
                }
                .collect { (sel, metric) ->
                    val list = metric.value
                    _uiState.value = if (list != null) {
                        ScreenTimeUiState.Content(sel, list)
                    } else {
                        ScreenTimeUiState.Unavailable(metric.status)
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
            initializer { ScreenTimeViewModel(repository) }
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class NetworkUsageViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {
    private val range = MutableStateFlow(UsageTimeRange.SEVEN_DAYS)
    private val _uiState = MutableStateFlow<NetworkUsageUiState>(NetworkUsageUiState.Loading)
    val uiState: StateFlow<NetworkUsageUiState> = _uiState.asStateFlow()
    private var job: Job? = null

    fun selectRange(newRange: UsageTimeRange) {
        range.value = newRange
    }

    fun start() {
        if (job != null) return
        job = viewModelScope.launch {
            range.flatMapLatest { r ->
                repository.networkUsage(r).combine(MutableStateFlow(r)) { metric, sel -> sel to metric }
            }
                .catch { error ->
                    _uiState.value = NetworkUsageUiState.Unavailable(
                        DataStatus.Error(error.message ?: error.javaClass.simpleName),
                    )
                }
                .collect { (sel, metric) ->
                    val list = metric.value
                    _uiState.value = if (list != null) {
                        NetworkUsageUiState.Content(sel, list)
                    } else {
                        NetworkUsageUiState.Unavailable(metric.status)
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
            initializer { NetworkUsageViewModel(repository) }
        }
    }
}
