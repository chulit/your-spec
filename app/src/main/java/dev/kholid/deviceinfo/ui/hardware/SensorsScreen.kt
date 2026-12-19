package dev.kholid.deviceinfo.ui.hardware

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.SensorCategory
import dev.kholid.deviceinfo.domain.model.SensorInfo
import dev.kholid.deviceinfo.domain.model.SensorReading
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LabelValueGrid
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.MonoBox
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.SpecChip
import dev.kholid.deviceinfo.ui.components.UnavailableStateBox
import java.util.Locale

@Composable
fun SensorsRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: SensorsViewModel = viewModel(factory = SensorsViewModel.factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleStartStop(onStart = viewModel::start, onStop = viewModel::stop)
    SensorsScreen(
        state = state,
        onSelectSensor = viewModel::selectSensor,
        onTogglePause = viewModel::togglePause,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun SensorsScreen(
    state: SensorsUiState,
    onSelectSensor: (Int) -> Unit,
    onTogglePause: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DetailScaffold(
        title = stringResource(R.string.sensors_title),
        onBack = onBack,
        modifier = modifier,
        showBack = false,
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (state) {
            SensorsUiState.Loading -> LoadingStateBox(contentModifier)
            is SensorsUiState.Unavailable -> UnavailableStateBox(state.status, contentModifier)
            is SensorsUiState.Content -> SensorsContent(
                sensors = state.sensors,
                selectedType = state.selectedType,
                reading = state.reading,
                paused = state.paused,
                onSelectSensor = onSelectSensor,
                onTogglePause = onTogglePause,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun SensorsContent(
    sensors: List<SensorInfo>,
    selectedType: Int?,
    reading: SensorReading?,
    paused: Boolean,
    onSelectSensor: (Int) -> Unit,
    onTogglePause: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedSensor = sensors.firstOrNull { it.type == selectedType }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (selectedSensor != null) {
            SectionCard(
                title = selectedSensor.name,
                trailing = {
                    Button(onClick = onTogglePause) {
                        Text(
                            text = if (paused) {
                                stringResource(R.string.sensors_resume)
                            } else {
                                stringResource(R.string.sensors_pause)
                            },
                        )
                    }
                },
            ) {
                Text(
                    text = "${selectedSensor.vendor} · ${selectedSensor.typeName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (paused) {
                    Text(
                        text = stringResource(R.string.sensors_paused_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else if (reading != null && reading.values.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        reading.values.take(3).forEachIndexed { index, value ->
                            val axis = when (index) {
                                0 -> "X"
                                1 -> "Y"
                                else -> "Z"
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = axis,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = String.format(Locale.US, "%.3f", value),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    MonoBox(text = "ts: ${reading.timestampNs} ns")
                } else {
                    Text(
                        text = "—",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                LabelValueGrid(
                    items = listOf(
                        "Rentang maksimum" to
                            String.format(Locale.US, "%.3f", selectedSensor.maxRange),
                        "Resolusi" to
                            String.format(Locale.US, "%.5f", selectedSensor.resolution),
                        "Daya" to
                            String.format(Locale.US, "%.2f mA", selectedSensor.powerMa),
                    ),
                )
            }
        }

        if (sensors.isEmpty()) {
            SectionCard(title = null) {
                Text(
                    text = stringResource(R.string.status_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        val grouped = sensors.groupBy { it.category }
        SensorCategory.entries.forEach { category ->
            val items = grouped[category].orEmpty()
            if (items.isNotEmpty()) {
                val categoryTitle = when (category) {
                    SensorCategory.MOTION -> stringResource(R.string.sensors_cat_motion)
                    SensorCategory.POSITION -> stringResource(R.string.sensors_cat_position)
                    SensorCategory.ENVIRONMENT -> stringResource(R.string.sensors_cat_environment)
                    SensorCategory.OTHER -> stringResource(R.string.sensors_cat_other)
                }
                SectionCard(
                    title = categoryTitle,
                    trailing = { SpecChip(label = items.size.toString()) },
                ) {
                    Column {
                        items.forEachIndexed { index, sensor ->
                            if (index > 0) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable { onSelectSensor(sensor.type) }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = sensor.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (sensor.type == selectedType) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                    )
                                    Text(
                                        text = "${sensor.vendor} · ${sensor.typeName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (sensor.type == selectedType) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
