package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.DataStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectivityMapperTest {
    @Test
    fun mapsPermissionRequiredAndHardwareAvailability() {
        val info = mapRawConnectivity(
            RawConnectivity(
                wifiConnected = true,
                wifiSsid = null,
                wifiIp = "192.168.1.10",
                wifiStandard = "Wi-Fi 6",
                wifiFrequencyMhz = 5180,
                hasLocationPermission = false,
                bluetoothSupported = true,
                bluetoothEnabled = true,
                bluetoothName = null,
                hasBluetoothPermission = false,
                nfcSupported = false,
                nfcEnabled = null,
                irSupported = false,
                biometricStatus = "Tersedia",
                simOperator = "Telkomsel",
                simCountry = "ID",
                esimSupported = true,
                hasPhoneStatePermission = true,
            ),
        )

        assertTrue(info.wifiConnected.value == true)
        assertEquals(DataStatus.PermissionRequired, info.wifiSsid.status)
        assertEquals(DataStatus.PermissionRequired, info.bluetoothName.status)
        assertFalse(info.nfcSupported)
        assertEquals(DataStatus.Unavailable, info.nfcEnabled.status)
        assertEquals("Telkomsel", info.simOperator.value)
    }

    @Test
    fun mapsUsbDeviceClass() {
        val usb = mapRawUsbDevice(
            RawUsbDevice(
                deviceName = "/dev/bus/usb/001/002",
                productName = "USB DAC",
                manufacturer = "FiiO",
                vendorId = 0x2972,
                productId = 0x0047,
                deviceClassCode = 1,
            ),
        )

        assertEquals("Audio", usb.deviceClass)
        assertEquals("USB DAC", usb.productName.value)
    }
}
