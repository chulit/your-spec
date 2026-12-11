package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.GpuDetail

sealed interface GpuUiState {
    data object Loading : GpuUiState

    data class Content(val detail: GpuDetail) : GpuUiState

    data class Unavailable(val status: DataStatus) : GpuUiState
}
