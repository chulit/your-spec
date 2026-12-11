package dev.kholid.deviceinfo.ui.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.TaskManagerSnapshot
import dev.kholid.deviceinfo.domain.model.WakelocksSnapshot
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface TaskManagerUiState {
    data object Loading : TaskManagerUiState
    data class Content(val snapshot: TaskManagerSnapshot) : TaskManagerUiState
    data class Unavailable(val status: DataStatus) : TaskManagerUiState
}

sealed interface WakelocksUiState {
    data object Loading : WakelocksUiState
    data class Content(val snapshot: WakelocksSnapshot) : WakelocksUiState
    data class Unavailable(val status: DataStatus) : WakelocksUiState
}

class TaskManagerViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<TaskManagerUiState>(TaskManagerUiState.Loading)
    val uiState: StateFlow<TaskManagerUiState> = _uiState.asStateFlow()
    private var job: Job? = null

    fun start() {
        if (job != null) return
        job = viewModelScope.launch {
            repository.processes()
                .catch { error ->
                    _uiState.value = TaskManagerUiState.Unavailable(
                        DataStatus.Error(error.message ?: error.javaClass.simpleName),
                    )
                }
                .collect { _uiState.value = TaskManagerUiState.Content(it) }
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
            initializer { TaskManagerViewModel(repository) }
        }
    }
}

class WakelocksViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<WakelocksUiState>(WakelocksUiState.Loading)
    val uiState: StateFlow<WakelocksUiState> = _uiState.asStateFlow()
    private var job: Job? = null

    fun start() {
        if (job != null) return
        job = viewModelScope.launch {
            repository.wakelocks()
                .catch { error ->
                    _uiState.value = WakelocksUiState.Unavailable(
                        DataStatus.Error(error.message ?: error.javaClass.simpleName),
                    )
                }
                .collect { _uiState.value = WakelocksUiState.Content(it) }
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
            initializer { WakelocksViewModel(repository) }
        }
    }
}
