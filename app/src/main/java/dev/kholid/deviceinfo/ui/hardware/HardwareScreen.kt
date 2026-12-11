package dev.kholid.deviceinfo.ui.hardware

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.kholid.deviceinfo.R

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
        HardwareEntry(
            title = stringResource(R.string.hardware_cpu_title),
            subtitle = stringResource(R.string.hardware_cpu_subtitle),
            onClick = onCpuClick,
        )
        HardwareEntry(
            title = stringResource(R.string.hardware_gpu_title),
            subtitle = stringResource(R.string.hardware_gpu_subtitle),
            onClick = onGpuClick,
        )
        HardwareEntry(
            title = stringResource(R.string.hardware_memory_title),
            subtitle = stringResource(R.string.hardware_memory_subtitle),
            onClick = onMemoryClick,
        )
        HardwareEntry(
            title = stringResource(R.string.hardware_storage_title),
            subtitle = stringResource(R.string.hardware_storage_subtitle),
            onClick = onStorageClick,
        )
        HardwareEntry(
            title = stringResource(R.string.hardware_display_title),
            subtitle = stringResource(R.string.hardware_display_subtitle),
            onClick = onDisplayClick,
        )
        HardwareEntry(
            title = stringResource(R.string.hardware_battery_title),
            subtitle = stringResource(R.string.hardware_battery_subtitle),
            onClick = onBatteryClick,
        )
        HardwareEntry(
            title = stringResource(R.string.hardware_thermal_title),
            subtitle = stringResource(R.string.hardware_thermal_subtitle),
            onClick = onThermalClick,
        )
        HardwareEntry(
            title = stringResource(R.string.hardware_sensors_title),
            subtitle = stringResource(R.string.hardware_sensors_subtitle),
            onClick = onSensorsClick,
        )
        HardwareEntry(
            title = stringResource(R.string.hardware_camera_title),
            subtitle = stringResource(R.string.hardware_camera_subtitle),
            onClick = onCameraClick,
        )
        HardwareEntry(
            title = stringResource(R.string.hardware_connectivity_title),
            subtitle = stringResource(R.string.hardware_connectivity_subtitle),
            onClick = onConnectivityClick,
        )
    }
}

@Composable
private fun HardwareEntry(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
