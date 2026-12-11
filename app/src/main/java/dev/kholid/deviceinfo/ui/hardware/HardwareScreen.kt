package dev.kholid.deviceinfo.ui.hardware

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.ui.components.MenuEntryCard

@Composable
fun HardwareRoute(
    onCpuClick: () -> Unit,
    onGpuClick: () -> Unit,
    onMemoryClick: () -> Unit,
    onStorageClick: () -> Unit,
    onDisplayClick: () -> Unit,
    onBatteryClick: () -> Unit,
    onThermalClick: () -> Unit,
    onSensorsClick: () -> Unit,
    onCameraClick: () -> Unit,
    onConnectivityClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.hardware_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        MenuEntryCard(
            title = stringResource(R.string.hardware_cpu_title),
            subtitle = stringResource(R.string.hardware_cpu_subtitle),
            onClick = onCpuClick,
        )
        MenuEntryCard(
            title = stringResource(R.string.hardware_gpu_title),
            subtitle = stringResource(R.string.hardware_gpu_subtitle),
            onClick = onGpuClick,
        )
        MenuEntryCard(
            title = stringResource(R.string.hardware_memory_title),
            subtitle = stringResource(R.string.hardware_memory_subtitle),
            onClick = onMemoryClick,
        )
        MenuEntryCard(
            title = stringResource(R.string.hardware_storage_title),
            subtitle = stringResource(R.string.hardware_storage_subtitle),
            onClick = onStorageClick,
        )
        MenuEntryCard(
            title = stringResource(R.string.hardware_display_title),
            subtitle = stringResource(R.string.hardware_display_subtitle),
            onClick = onDisplayClick,
        )
        MenuEntryCard(
            title = stringResource(R.string.hardware_battery_title),
            subtitle = stringResource(R.string.hardware_battery_subtitle),
            onClick = onBatteryClick,
        )
        MenuEntryCard(
            title = stringResource(R.string.hardware_thermal_title),
            subtitle = stringResource(R.string.hardware_thermal_subtitle),
            onClick = onThermalClick,
        )
        MenuEntryCard(
            title = stringResource(R.string.hardware_sensors_title),
            subtitle = stringResource(R.string.hardware_sensors_subtitle),
            onClick = onSensorsClick,
        )
        MenuEntryCard(
            title = stringResource(R.string.hardware_camera_title),
            subtitle = stringResource(R.string.hardware_camera_subtitle),
            onClick = onCameraClick,
        )
        MenuEntryCard(
            title = stringResource(R.string.hardware_connectivity_title),
            subtitle = stringResource(R.string.hardware_connectivity_subtitle),
            onClick = onConnectivityClick,
        )
    }
}
