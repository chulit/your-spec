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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import dev.kholid.deviceinfo.domain.model.SensorCategory
import dev.kholid.deviceinfo.domain.model.SensorInfo
import dev.kholid.deviceinfo.domain.model.SensorReading
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.SectionTitle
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
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (selectedSensor != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedSensor.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Text(
                                text = selectedSensor.vendor,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        Button(onClick = onTogglePause) {
                            Text(
                                text = if (paused) {
                                    stringResource(R.string.sensors_resume)
                                } else {
                                    stringResource(R.string.sensors_pause)
                                },
                            )
                        }
                    }
                    if (paused) {
                        Text(
                            text = stringResource(R.string.sensors_paused_label),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    } else if (reading != null) {
                        val valuesText = reading.values.take(3).mapIndexed { index, value ->
                            val axis = when (index) {
                                0 -> "X"
                                1 -> "Y"
                                else -> "Z"
                            }
                            String.format(Locale.US, "%s: %.3f", axis, value)
                        }.joinToString("   ")
                        Text(
                            text = valuesText.ifEmpty { stringResource(R.string.status_unavailable) },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = "ts: ${reading.timestampNs} ns",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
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
                SectionTitle(categoryTitle)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items.forEach { sensor ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectSensor(sensor.type) }
                                    .padding(vertical = 4.dp),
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
                        }
                    }
                }
            }
        }
    }
}
