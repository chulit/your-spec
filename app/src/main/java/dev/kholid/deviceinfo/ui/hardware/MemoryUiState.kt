package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.MemoryDetail

sealed interface MemoryUiState {
    data object Loading : MemoryUiState

    data class Content(val detail: MemoryDetail) : MemoryUiState

    data class Unavailable(val status: DataStatus) : MemoryUiState
}
