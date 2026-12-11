package dev.kholid.deviceinfo.ui.hardware

import dev.kholid.deviceinfo.domain.model.ConnectivityInfo
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.UsbDeviceInfo

sealed interface ConnectivityUiState {
    data object Loading : ConnectivityUiState

    data class Content(
        val connectivity: ConnectivityInfo,
        val usbDevices: List<UsbDeviceInfo>,
    ) : ConnectivityUiState

    data class Unavailable(val status: DataStatus) : ConnectivityUiState
}
