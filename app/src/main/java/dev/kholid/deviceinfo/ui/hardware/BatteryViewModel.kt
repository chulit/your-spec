package dev.kholid.deviceinfo.ui.hardware

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.kholid.deviceinfo.domain.model.BatteryTimeRange
import dev.kholid.deviceinfo.domain.model.DataStatus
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

@OptIn(ExperimentalCoroutinesApi::class)
class BatteryViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {

    private val _selectedRange = MutableStateFlow(BatteryTimeRange.TWENTY_FOUR_HOURS)
    private val _uiState = MutableStateFlow<BatteryUiState>(BatteryUiState.Loading)
    val uiState: StateFlow<BatteryUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    fun selectRange(range: BatteryTimeRange) {
        _selectedRange.value = range
    }

    fun start() {
        if (job != null) return
        job = viewModelScope.launch {
            val historyFlow = _selectedRange.flatMapLatest { range ->
                repository.batteryHistory(range)
            }
            combine(
                repository.batteryDetail(),
                _selectedRange,
                historyFlow,
            ) { detail, range, history ->
                if (detail.levelPercent.value == null && detail.temperatureC.value == null) {
                    BatteryUiState.Unavailable(DataStatus.Unavailable)
                } else {
                    BatteryUiState.Content(detail = detail, range = range, history = history)
                }
            }
                .catch { error ->
                    _uiState.value = BatteryUiState.Unavailable(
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
            initializer { BatteryViewModel(repository) }
        }
    }
}
