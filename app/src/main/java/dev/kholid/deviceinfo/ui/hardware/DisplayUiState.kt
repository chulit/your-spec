package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.DisplayDetail

sealed interface DisplayUiState {
    data object Loading : DisplayUiState

    data class Content(val detail: DisplayDetail) : DisplayUiState

    data class Unavailable(val status: DataStatus) : DisplayUiState
}
