package dev.kholid.deviceinfo.ui.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.kholid.deviceinfo.domain.model.LanScanResult
import dev.kholid.deviceinfo.domain.model.NetworkProbeRequest
import dev.kholid.deviceinfo.domain.model.NetworkProbeResult
import dev.kholid.deviceinfo.domain.model.NetworkProbeType
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class NetworkMapperViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(LanScanResult(scanning = false, devices = emptyList()))
    val state: StateFlow<LanScanResult> = _state.asStateFlow()
    private var job: Job? = null

    fun startScan() {
        job?.cancel()
        job = viewModelScope.launch {
            repository.scanLan()
                .catch { err ->
                    _state.value = _state.value.copy(scanning = false, error = err.message)
                }
                .collect { _state.value = it }
        }
    }

    fun cancelScan() {
        job?.cancel()
        job = null
        _state.value = _state.value.copy(scanning = false)
    }

    override fun onCleared() {
        cancelScan()
        super.onCleared()
    }

    companion object {
        fun factory(repository: DeviceRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { NetworkMapperViewModel(repository) }
        }
    }
}

data class NetworkUtilitiesUiState(
    val running: Boolean = false,
    val selectedType: NetworkProbeType = NetworkProbeType.PING,
    val host: String = "1.1.1.1",
    val port: String = "80",
    val result: NetworkProbeResult? = null,
)

class NetworkUtilitiesViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(NetworkUtilitiesUiState())
    val state: StateFlow<NetworkUtilitiesUiState> = _state.asStateFlow()
    private var job: Job? = null

    fun selectType(type: NetworkProbeType) {
        _state.value = _state.value.copy(selectedType = type)
    }

    fun updateHost(host: String) {
        _state.value = _state.value.copy(host = host)
    }

    fun updatePort(port: String) {
        _state.value = _state.value.copy(port = port)
    }

    fun runProbe() {
        job?.cancel()
        val current = _state.value
        _state.value = current.copy(running = true)
        job = viewModelScope.launch {
            val res = repository.networkProbe(
                NetworkProbeRequest(
                    type = current.selectedType,
                    host = current.host,
                    port = current.port.toIntOrNull() ?: 80,
                ),
            )
            _state.value = _state.value.copy(running = false, result = res)
        }
    }

    fun cancelProbe() {
        job?.cancel()
        job = null
        _state.value = _state.value.copy(running = false)
    }

    override fun onCleared() {
        cancelProbe()
        super.onCleared()
    }

    companion object {
        fun factory(repository: DeviceRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { NetworkUtilitiesViewModel(repository) }
        }
    }
}
