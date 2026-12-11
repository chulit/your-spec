package dev.kholid.deviceinfo.ui.hardware

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class ConnectivityViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ConnectivityUiState>(ConnectivityUiState.Loading)
    val uiState: StateFlow<ConnectivityUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    fun refresh() {
        stop()
        start()
    }

    fun start() {
        if (job != null) return
        job = viewModelScope.launch {
            combine(
                repository.connectivity(),
                repository.usbDevices(),
            ) { connectivity, usb ->
                ConnectivityUiState.Content(connectivity = connectivity, usbDevices = usb)
            }
                .catch { error ->
                    _uiState.value = ConnectivityUiState.Unavailable(
                        DataStatus.Error(error.message ?: error.javaClass.simpleName),
                    )
                }
                .collect { state ->
                    _uiState.value = state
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
            initializer { ConnectivityViewModel(repository) }
        }
    }
}
