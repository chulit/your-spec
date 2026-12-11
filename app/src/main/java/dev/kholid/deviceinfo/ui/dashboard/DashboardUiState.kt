package dev.kholid.deviceinfo.ui.dashboard

import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import dev.kholid.deviceinfo.domain.model.LiveMetrics

sealed interface DashboardUiState {
    data object Loading : DashboardUiState

    data class Content(
        val identity: DeviceIdentity,
        val live: LiveMetrics,
    ) : DashboardUiState

    data class Unavailable(
        val status: DataStatus = DataStatus.Unavailable,
    ) : DashboardUiState
}
