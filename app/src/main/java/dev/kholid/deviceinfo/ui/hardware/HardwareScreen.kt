package dev.kholid.deviceinfo.ui.hardware

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import dev.kholid.deviceinfo.ui.components.CompactTileCard
import dev.kholid.deviceinfo.ui.components.SectionTitle

private data class HardwareTileSpec(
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
        HardwareTileSpec("CPU", R.string.hardware_cpu_title, R.string.hardware_cpu_subtitle, onCpuClick),
        HardwareTileSpec("GPU", R.string.hardware_gpu_title, R.string.hardware_gpu_subtitle, onGpuClick),
        HardwareTileSpec("RAM", R.string.hardware_memory_title, R.string.hardware_memory_subtitle, onMemoryClick),
        HardwareTileSpec("DSK", R.string.hardware_storage_title, R.string.hardware_storage_subtitle, onStorageClick),
    )
    val panelAndPower = listOf(
        HardwareTileSpec("DSP", R.string.hardware_display_title, R.string.hardware_display_subtitle, onDisplayClick),
        HardwareTileSpec("BAT", R.string.hardware_battery_title, R.string.hardware_battery_subtitle, onBatteryClick),
        HardwareTileSpec("THM", R.string.hardware_thermal_title, R.string.hardware_thermal_subtitle, onThermalClick),
        HardwareTileSpec("SNS", R.string.hardware_sensors_title, R.string.hardware_sensors_subtitle, onSensorsClick),
    )
    val ioAndOptics = listOf(
        HardwareTileSpec("CAM", R.string.hardware_camera_title, R.string.hardware_camera_subtitle, onCameraClick),
        HardwareTileSpec("NET", R.string.hardware_connectivity_title, R.string.hardware_connectivity_subtitle, onConnectivityClick),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.hardware_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )

        SectionTitle(stringResource(R.string.hardware_group_compute))
        TileGrid(compute)

        SectionTitle(stringResource(R.string.hardware_group_power_panel))
        TileGrid(panelAndPower)

        SectionTitle(stringResource(R.string.hardware_group_io))
        TileGrid(ioAndOptics)
    }
}

@Composable
private fun TileGrid(items: List<HardwareTileSpec>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { item ->
                    CompactTileCard(
                        badge = item.badge,
                        title = stringResource(item.titleRes),
                        subtitle = stringResource(item.subtitleRes),
                        onClick = item.onClick,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
