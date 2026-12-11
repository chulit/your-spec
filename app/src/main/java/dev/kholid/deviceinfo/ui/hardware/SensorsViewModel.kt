package dev.kholid.deviceinfo.ui.hardware

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.SensorReading
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SensorsViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {

    private val selectedType = MutableStateFlow<Int?>(null)
    private val paused = MutableStateFlow(false)
    private val _uiState = MutableStateFlow<SensorsUiState>(SensorsUiState.Loading)
    val uiState: StateFlow<SensorsUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    fun selectSensor(type: Int) {
        selectedType.value = type
        paused.value = false
    }

    fun togglePause() {
        paused.value = !paused.value
    }

    fun start() {
        if (job != null) return
        job = viewModelScope.launch {
            val readingFlow = combine(selectedType, paused) { type, isPaused ->
                if (isPaused) null else type
            }.flatMapLatest { activeType ->
                if (activeType == null) {
                    kotlinx.coroutines.flow.flowOf<SensorReading?>(null)
                } else {
                    repository.sensorReadings(activeType)
                        .map<SensorReading, SensorReading?> { it }
                        .catch { emit(null) }
                }
            }

            combine(
                repository.sensors(),
                selectedType,
                paused,
                readingFlow,
            ) { sensors, type, isPaused, reading ->
                if (sensors.isEmpty()) {
                    SensorsUiState.Unavailable(DataStatus.Unavailable)
                } else {
                    val effectiveType = type ?: sensors.first().type
                    if (selectedType.value == null) {
                        selectedType.value = effectiveType
                    }
                    SensorsUiState.Content(
                        sensors = sensors,
                        selectedType = effectiveType,
                        reading = if (isPaused) null else reading,
                        paused = isPaused,
                    )
                }
            }
                .catch { error ->
                    _uiState.value = SensorsUiState.Unavailable(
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
            initializer { SensorsViewModel(repository) }
        }
    }
}
