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

class CpuViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<CpuUiState>(CpuUiState.Loading)
    val uiState: StateFlow<CpuUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    fun start() {
        if (job != null) return
        job = viewModelScope.launch {
            repository.cpuDetail()
                .catch { error ->
                    _uiState.value = CpuUiState.Unavailable(
                        DataStatus.Error(error.message ?: error.javaClass.simpleName),
                    )
                }
                .collect { detail ->
                    _uiState.value = if (detail.isEmpty) {
                        CpuUiState.Unavailable(DataStatus.Unavailable)
                    } else {
                        CpuUiState.Content(detail)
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
            initializer { CpuViewModel(repository) }
        }
    }
}
