package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.ThermalDetail

sealed interface ThermalUiState {
    data object Loading : ThermalUiState

    data class Content(val detail: ThermalDetail) : ThermalUiState

    data class Unavailable(val status: DataStatus) : ThermalUiState
}
