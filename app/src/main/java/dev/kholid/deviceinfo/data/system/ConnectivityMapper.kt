package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.ConnectivityInfo
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.UsbDeviceInfo

data class RawConnectivity(
    val wifiConnected: Boolean?,
    val wifiSsid: String?,
    val wifiIp: String?,
    val wifiStandard: String?,
    val wifiFrequencyMhz: Int?,
    val hasLocationPermission: Boolean,
    val bluetoothSupported: Boolean,
    val bluetoothEnabled: Boolean?,
    val bluetoothName: String?,
    val hasBluetoothPermission: Boolean,
    val nfcSupported: Boolean,
    val nfcEnabled: Boolean?,
    val irSupported: Boolean,
    val biometricStatus: String?,
    val simOperator: String?,
    val simCountry: String?,
    val esimSupported: Boolean?,
    val hasPhoneStatePermission: Boolean,
)

data class RawUsbDevice(
    val deviceName: String,
    val productName: String?,
    val manufacturer: String?,
    val vendorId: Int,
    val productId: Int,
    val deviceClassCode: Int,
)

fun mapRawConnectivity(raw: RawConnectivity): ConnectivityInfo {
    val ssidMetric = when {
        !raw.hasLocationPermission -> Metric.missing<String>(DataStatus.PermissionRequired)
        raw.wifiSsid.isNullOrBlank() || raw.wifiSsid == "<unknown ssid>" -> Metric.missing()
        else -> Metric.available(raw.wifiSsid.trim('"'))
    }
    val btNameMetric = when {
        !raw.bluetoothSupported -> Metric.missing()
        !raw.hasBluetoothPermission -> Metric.missing(DataStatus.PermissionRequired)
        raw.bluetoothName.isNullOrBlank() -> Metric.missing()
        else -> Metric.available(raw.bluetoothName)
    }
    val simOpMetric = when {
        !raw.hasPhoneStatePermission && raw.simOperator.isNullOrBlank() ->
            Metric.missing(DataStatus.PermissionRequired)
        raw.simOperator.isNullOrBlank() -> Metric.missing()
        else -> Metric.available(raw.simOperator)
    }

    return ConnectivityInfo(
        wifiConnected = raw.wifiConnected?.let { Metric.available(it) } ?: Metric.missing(),
        wifiSsid = ssidMetric,
        wifiIp = raw.wifiIp?.takeIf { it.isNotBlank() }?.let { Metric.available(it) } ?: Metric.missing(),
        wifiStandard = raw.wifiStandard?.takeIf { it.isNotBlank() }?.let { Metric.available(it) } ?: Metric.missing(),
        wifiFrequencyMhz = raw.wifiFrequencyMhz?.takeIf { it > 0 }?.let { Metric.available(it) } ?: Metric.missing(),
        bluetoothSupported = raw.bluetoothSupported,
        bluetoothEnabled = if (raw.bluetoothSupported) {
            raw.bluetoothEnabled?.let { Metric.available(it) } ?: Metric.missing()
        } else {
            Metric.missing()
        },
        bluetoothName = btNameMetric,
        nfcSupported = raw.nfcSupported,
        nfcEnabled = if (raw.nfcSupported) {
            raw.nfcEnabled?.let { Metric.available(it) } ?: Metric.missing()
        } else {
            Metric.missing()
        },
        irSupported = raw.irSupported,
        biometricStatus = raw.biometricStatus?.takeIf { it.isNotBlank() }?.let { Metric.available(it) }
            ?: Metric.missing(),
        simOperator = simOpMetric,
        simCountry = raw.simCountry?.takeIf { it.isNotBlank() }?.let { Metric.available(it) } ?: Metric.missing(),
        esimSupported = raw.esimSupported?.let { Metric.available(it) } ?: Metric.missing(),
    )
}

fun mapRawUsbDevice(raw: RawUsbDevice): UsbDeviceInfo {
    val className = when (raw.deviceClassCode) {
        1 -> "Audio"
        2 -> "Communications"
        3 -> "HID (Input)"
        8 -> "Mass Storage"
        9 -> "Hub"
        else -> "Class #${raw.deviceClassCode}"
    }
    return UsbDeviceInfo(
        deviceName = raw.deviceName,
        productName = raw.productName?.takeIf { it.isNotBlank() }?.let { Metric.available(it) } ?: Metric.missing(),
        manufacturer = raw.manufacturer?.takeIf { it.isNotBlank() }?.let { Metric.available(it) } ?: Metric.missing(),
        vendorId = raw.vendorId,
        productId = raw.productId,
        deviceClass = className,
    )
}
