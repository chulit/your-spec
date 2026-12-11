package dev.kholid.deviceinfo.domain.model

data class ConnectivityInfo(
    val wifiConnected: Metric<Boolean>,
    val wifiSsid: Metric<String>,
    val wifiIp: Metric<String>,
    val wifiStandard: Metric<String>,
    val wifiFrequencyMhz: Metric<Int>,
    val bluetoothSupported: Boolean,
    val bluetoothEnabled: Metric<Boolean>,
    val bluetoothName: Metric<String>,
    val nfcSupported: Boolean,
    val nfcEnabled: Metric<Boolean>,
    val irSupported: Boolean,
    val biometricStatus: Metric<String>,
    val simOperator: Metric<String>,
    val simCountry: Metric<String>,
    val esimSupported: Metric<Boolean>,
)

data class UsbDeviceInfo(
    val deviceName: String,
    val productName: Metric<String>,
    val manufacturer: Metric<String>,
    val vendorId: Int,
    val productId: Int,
    val deviceClass: String,
)
