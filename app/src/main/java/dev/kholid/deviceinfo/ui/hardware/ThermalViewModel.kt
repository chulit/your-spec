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
import kotlinx.coroutines.launch

class ThermalViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ThermalUiState>(ThermalUiState.Loading)
    val uiState: StateFlow<ThermalUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    fun start() {
        if (job != null) return
        job = viewModelScope.launch {
            repository.thermalDetail()
                .catch { error ->
                    _uiState.value = ThermalUiState.Unavailable(
                        DataStatus.Error(error.message ?: error.javaClass.simpleName),
                    )
                }
                .collect { detail ->
                    _uiState.value = if (detail.status.value == null && detail.zones.isEmpty()) {
                        ThermalUiState.Unavailable(DataStatus.Unavailable)
                    } else {
                        ThermalUiState.Content(detail)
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
            initializer { ThermalViewModel(repository) }
        }
    }
}
