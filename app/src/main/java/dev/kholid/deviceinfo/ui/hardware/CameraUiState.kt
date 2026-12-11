package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.domain.model.CameraInfo
import dev.kholid.deviceinfo.domain.model.DataStatus

sealed interface CameraUiState {
    data object Loading : CameraUiState

    data class Content(val cameras: List<CameraInfo>) : CameraUiState

    data class Unavailable(val status: DataStatus) : CameraUiState
}
