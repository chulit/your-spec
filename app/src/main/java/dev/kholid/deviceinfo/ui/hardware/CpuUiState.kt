package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.domain.model.CpuDetail
import dev.kholid.deviceinfo.domain.model.DataStatus

sealed interface CpuUiState {
    data object Loading : CpuUiState

    data class Content(val detail: CpuDetail) : CpuUiState

    data class Unavailable(val status: DataStatus) : CpuUiState
}
