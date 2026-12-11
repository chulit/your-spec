package dev.kholid.deviceinfo.ui.hardware

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.ConnectivityInfo
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.UsbDeviceInfo
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.MetricRow
import dev.kholid.deviceinfo.ui.components.SectionTitle
import dev.kholid.deviceinfo.ui.components.UnavailableStateBox

@Composable
fun ConnectivityRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: ConnectivityViewModel = viewModel(factory = ConnectivityViewModel.factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        viewModel.refresh()
    }
    LifecycleStartStop(onStart = viewModel::start, onStop = viewModel::stop)
    ConnectivityScreen(
        state = state,
        onRequestPermissions = {
            val perms = buildList {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
                add(Manifest.permission.READ_PHONE_STATE)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    add(Manifest.permission.BLUETOOTH_CONNECT)
                }
            }
            permissionLauncher.launch(perms.toTypedArray())
        },
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun ConnectivityScreen(
    state: ConnectivityUiState,
    onRequestPermissions: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DetailScaffold(
        title = stringResource(R.string.connectivity_title),
        onBack = onBack,
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (state) {
            ConnectivityUiState.Loading -> LoadingStateBox(contentModifier)
            is ConnectivityUiState.Unavailable -> UnavailableStateBox(state.status, contentModifier)
            is ConnectivityUiState.Content -> ConnectivityContent(
                connectivity = state.connectivity,
                usbDevices = state.usbDevices,
                onRequestPermissions = onRequestPermissions,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun ConnectivityContent(
    connectivity: ConnectivityInfo,
    usbDevices: List<UsbDeviceInfo>,
    onRequestPermissions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val needsPermission = connectivity.wifiSsid.status == DataStatus.PermissionRequired ||
        connectivity.bluetoothName.status == DataStatus.PermissionRequired ||
        connectivity.simOperator.status == DataStatus.PermissionRequired
    val yesText = stringResource(R.string.status_yes)
    val noText = stringResource(R.string.status_no)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (needsPermission) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.connectivity_permission_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Button(onClick = onRequestPermissions) {
                        Text(stringResource(R.string.connectivity_grant_permission))
                    }
                }
            }
        }

        SectionTitle(stringResource(R.string.connectivity_wifi_title))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                MetricRow(
                    stringResource(R.string.connectivity_wifi_connected),
                    connectivity.wifiConnected.map { if (it) yesText else noText },
                )
                MetricRow(stringResource(R.string.connectivity_wifi_ssid), connectivity.wifiSsid)
                MetricRow(stringResource(R.string.connectivity_wifi_ip), connectivity.wifiIp)
                MetricRow(stringResource(R.string.connectivity_wifi_standard), connectivity.wifiStandard)
                MetricRow(
                    stringResource(R.string.connectivity_wifi_freq),
                    connectivity.wifiFrequencyMhz.map { "$it MHz" },
                )
            }
        }

        SectionTitle(stringResource(R.string.connectivity_radios_title))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                MetricRow(
                    stringResource(R.string.connectivity_bluetooth),
                    if (!connectivity.bluetoothSupported) {
                        Metric.missing()
                    } else {
                        connectivity.bluetoothEnabled.map { if (it) yesText else noText }
                    },
                )
                MetricRow(stringResource(R.string.connectivity_bt_name), connectivity.bluetoothName)
                MetricRow(
                    stringResource(R.string.connectivity_nfc),
                    if (!connectivity.nfcSupported) {
                        Metric.missing()
                    } else {
                        connectivity.nfcEnabled.map { if (it) yesText else noText }
                    },
                )
                MetricRow(
                    stringResource(R.string.connectivity_ir),
                    Metric.available(if (connectivity.irSupported) yesText else noText),
                )
                MetricRow(stringResource(R.string.connectivity_biometric), connectivity.biometricStatus)
                MetricRow(stringResource(R.string.connectivity_sim_operator), connectivity.simOperator)
                MetricRow(stringResource(R.string.connectivity_sim_country), connectivity.simCountry)
                MetricRow(
                    stringResource(R.string.connectivity_esim),
                    connectivity.esimSupported.map { if (it) yesText else noText },
                )
            }
        }

        SectionTitle(stringResource(R.string.connectivity_usb_title))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (usbDevices.isEmpty()) {
                    Text(
                        text = stringResource(R.string.connectivity_usb_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    usbDevices.forEach { usb ->
                        MetricRow(
                            usb.productName.value ?: usb.deviceName,
                            Metric.available("${usb.deviceClass} · VID ${usb.vendorId.toString(16)} / PID ${usb.productId.toString(16)}"),
                        )
                    }
                }
            }
        }
    }
}
