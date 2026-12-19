package dev.kholid.deviceinfo.ui.hardware

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.ConnectivityInfo
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.UsbDeviceInfo
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.CheckRow
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LabelValueGrid
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.MonoBox
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.SpecChip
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
        showBack = false,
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
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (needsPermission) {
            SectionCard(title = null) {
                Text(
                    text = stringResource(R.string.connectivity_permission_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Button(onClick = onRequestPermissions) {
                    Text(stringResource(R.string.connectivity_grant_permission))
                }
            }
        }

        SectionCard(title = stringResource(R.string.connectivity_wifi_title)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = connectivity.wifiSsid.value ?: "—",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (connectivity.wifiSsid.value != null) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    Text(
                        text = connectivity.wifiFrequencyMhz.value
                            ?.let { "$it MHz" } ?: "—",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                connectivity.wifiStandard.value?.let { standard ->
                    SpecChip(label = standard)
                }
            }
            LabelValueGrid(
                items = listOf(
                    stringResource(R.string.connectivity_wifi_connected) to
                        connectivity.wifiConnected.value?.let { if (it) yesText else noText },
                    stringResource(R.string.connectivity_wifi_standard) to
                        connectivity.wifiStandard.value,
                ),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.connectivity_wifi_ip),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                MonoBox(text = connectivity.wifiIp.value)
            }
        }

        SectionCard(title = stringResource(R.string.connectivity_radios_title)) {
            // Centang = radio aktif/tersedia saat ini; tidak didukung tampil silang.
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CheckRow(
                    label = stringResource(R.string.connectivity_bluetooth),
                    supported = if (!connectivity.bluetoothSupported) {
                        false
                    } else {
                        connectivity.bluetoothEnabled.value
                    },
                )
                CheckRow(
                    label = stringResource(R.string.connectivity_nfc),
                    supported = if (!connectivity.nfcSupported) {
                        false
                    } else {
                        connectivity.nfcEnabled.value
                    },
                )
                CheckRow(
                    label = stringResource(R.string.connectivity_ir),
                    supported = connectivity.irSupported,
                )
                CheckRow(
                    label = stringResource(R.string.connectivity_esim),
                    supported = connectivity.esimSupported.value,
                )
            }
            LabelValueGrid(
                items = listOf(
                    stringResource(R.string.connectivity_bt_name) to
                        connectivity.bluetoothName.value,
                    stringResource(R.string.connectivity_biometric) to
                        connectivity.biometricStatus.value,
                    stringResource(R.string.connectivity_sim_operator) to
                        connectivity.simOperator.value,
                    stringResource(R.string.connectivity_sim_country) to
                        connectivity.simCountry.value,
                ),
            )
        }

        SectionCard(title = stringResource(R.string.connectivity_usb_title)) {
            if (usbDevices.isEmpty()) {
                Text(
                    text = stringResource(R.string.connectivity_usb_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                usbDevices.forEach { usb ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = usb.productName.value ?: usb.deviceName,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        usb.manufacturer.value?.let { manufacturer ->
                            Text(
                                text = manufacturer,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        MonoBox(
                            text = "${usb.deviceClass} · VID ${usb.vendorId.toString(16)}" +
                                " / PID ${usb.productId.toString(16)}",
                        )
                    }
                }
            }
        }
    }
}
