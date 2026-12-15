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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.SpecChip

private data class HardwareEntrySpec(
    val badge: String,
    val titleRes: Int,
    val subtitleRes: Int,
    val onClick: () -> Unit,
)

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
    val compute = listOf(
        HardwareEntrySpec("CPU", R.string.hardware_cpu_title, R.string.hardware_cpu_subtitle, onCpuClick),
        HardwareEntrySpec("GPU", R.string.hardware_gpu_title, R.string.hardware_gpu_subtitle, onGpuClick),
        HardwareEntrySpec("RAM", R.string.hardware_memory_title, R.string.hardware_memory_subtitle, onMemoryClick),
        HardwareEntrySpec("DSK", R.string.hardware_storage_title, R.string.hardware_storage_subtitle, onStorageClick),
    )
    val panelAndPower = listOf(
        HardwareEntrySpec("DSP", R.string.hardware_display_title, R.string.hardware_display_subtitle, onDisplayClick),
        HardwareEntrySpec("BAT", R.string.hardware_battery_title, R.string.hardware_battery_subtitle, onBatteryClick),
        HardwareEntrySpec("THM", R.string.hardware_thermal_title, R.string.hardware_thermal_subtitle, onThermalClick),
        HardwareEntrySpec("SNS", R.string.hardware_sensors_title, R.string.hardware_sensors_subtitle, onSensorsClick),
    )
    val ioAndOptics = listOf(
        HardwareEntrySpec("CAM", R.string.hardware_camera_title, R.string.hardware_camera_subtitle, onCameraClick),
        HardwareEntrySpec("NET", R.string.hardware_connectivity_title, R.string.hardware_connectivity_subtitle, onConnectivityClick),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.hardware_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
        )

        HardwareGroup(
            title = stringResource(R.string.hardware_group_compute),
            items = compute,
        )
        HardwareGroup(
            title = stringResource(R.string.hardware_group_power_panel),
            items = panelAndPower,
        )
        HardwareGroup(
            title = stringResource(R.string.hardware_group_io),
            items = ioAndOptics,
        )
    }
}

@Composable
private fun HardwareGroup(
    title: String,
    items: List<HardwareEntrySpec>,
) {
    SectionCard(title = title) {
        items.forEachIndexed { index, item ->
            if (index > 0) {
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHighest)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = item.onClick)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                SpecChip(label = item.badge)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(item.titleRes),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(item.subtitleRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
