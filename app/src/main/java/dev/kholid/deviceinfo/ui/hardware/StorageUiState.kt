package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.StorageDetail

sealed interface StorageUiState {
    data object Loading : StorageUiState

    data class Content(val detail: StorageDetail) : StorageUiState

    data class Unavailable(val status: DataStatus) : StorageUiState
}
