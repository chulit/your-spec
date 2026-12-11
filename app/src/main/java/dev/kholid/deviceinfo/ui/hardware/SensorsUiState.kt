package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.SensorInfo
import dev.kholid.deviceinfo.domain.model.SensorReading

sealed interface SensorsUiState {
    data object Loading : SensorsUiState

    data class Content(
        val sensors: List<SensorInfo>,
        val selectedType: Int?,
        val reading: SensorReading?,
        val paused: Boolean,
    ) : SensorsUiState

    data class Unavailable(val status: DataStatus) : SensorsUiState
}
