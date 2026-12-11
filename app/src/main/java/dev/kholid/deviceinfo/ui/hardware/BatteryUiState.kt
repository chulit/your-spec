package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.domain.model.BatteryDetail
import dev.kholid.deviceinfo.domain.model.BatterySample
import dev.kholid.deviceinfo.domain.model.BatteryTimeRange
import dev.kholid.deviceinfo.domain.model.DataStatus

sealed interface BatteryUiState {
    data object Loading : BatteryUiState

    data class Content(
        val detail: BatteryDetail,
        val range: BatteryTimeRange,
        val history: List<BatterySample>,
    ) : BatteryUiState

    data class Unavailable(val status: DataStatus) : BatteryUiState
}
