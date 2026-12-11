package dev.kholid.deviceinfo.ui.hardware

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.BatteryDetail
import dev.kholid.deviceinfo.domain.model.BatterySample
import dev.kholid.deviceinfo.domain.model.BatteryTimeRange
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.MetricRow
import dev.kholid.deviceinfo.ui.components.SectionTitle
import dev.kholid.deviceinfo.ui.components.UnavailableStateBox
import java.util.Locale

@Composable
fun BatteryRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: BatteryViewModel = viewModel(factory = BatteryViewModel.factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleStartStop(onStart = viewModel::start, onStop = viewModel::stop)
    BatteryScreen(
        state = state,
        onSelectRange = viewModel::selectRange,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun BatteryScreen(
    state: BatteryUiState,
    onSelectRange: (BatteryTimeRange) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DetailScaffold(
        title = stringResource(R.string.battery_title),
        onBack = onBack,
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (state) {
            BatteryUiState.Loading -> LoadingStateBox(contentModifier)
            is BatteryUiState.Unavailable -> UnavailableStateBox(state.status, contentModifier)
            is BatteryUiState.Content -> BatteryContent(
                detail = state.detail,
                range = state.range,
                history = state.history,
                onSelectRange = onSelectRange,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun BatteryContent(
    detail: BatteryDetail,
    range: BatteryTimeRange,
    history: List<BatterySample>,
    onSelectRange: (BatteryTimeRange) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SectionTitle(stringResource(R.string.battery_status_title))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                MetricRow(stringResource(R.string.battery_level), detail.levelPercent.map { "$it%" })
                MetricRow(
                    stringResource(R.string.battery_temp),
                    detail.temperatureC.map { String.format(Locale.US, "%.1f °C", it) },
                )
                MetricRow(stringResource(R.string.battery_voltage), detail.voltageMv.map { "$it mV" })
                MetricRow(
                    stringResource(R.string.battery_current),
                    detail.currentUa.map { "${it / 1000} mA" },
                )
                MetricRow(stringResource(R.string.battery_state), detail.status)
                MetricRow(stringResource(R.string.battery_health), detail.health)
                MetricRow(stringResource(R.string.battery_tech), detail.technology)
                MetricRow(
                    stringResource(R.string.battery_design_cap),
                    detail.designCapacityMah.map { "$it mAh" },
                )
                MetricRow(
                    stringResource(R.string.battery_measured_cap),
                    detail.measuredCapacityMah.map { "$it mAh" },
                )
                MetricRow(stringResource(R.string.battery_cycles), detail.cycleCount.map { "$it" })
            }
        }

        SectionTitle(stringResource(R.string.battery_history_title))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val ranges = BatteryTimeRange.entries
            ranges.forEachIndexed { index, item ->
                val label = when (item) {
                    BatteryTimeRange.ONE_HOUR -> "1H"
                    BatteryTimeRange.TWENTY_FOUR_HOURS -> "24H"
                    BatteryTimeRange.SEVEN_DAYS -> "7D"
                }
                SegmentedButton(
                    selected = range == item,
                    onClick = { onSelectRange(item) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = ranges.size),
                ) {
                    Text(label)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                if (history.isEmpty()) {
                    Text(
                        text = stringResource(R.string.battery_history_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    val lineColor = MaterialTheme.colorScheme.primary
                    val gridColor = MaterialTheme.colorScheme.outlineVariant
                    val chartDesc = stringResource(R.string.battery_history_title)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .semantics { contentDescription = chartDesc },
                    ) {
                        val minTs = history.minOf { it.timestampMs }
                        val maxTs = history.maxOf { it.timestampMs }.coerceAtLeast(minTs + 1L)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 2f,
                        )
                        val path = Path()
                        history.forEachIndexed { idx, sample ->
                            val x = ((sample.timestampMs - minTs).toFloat() / (maxTs - minTs).toFloat()) * size.width
                            val y = size.height - (sample.levelPercent.coerceIn(0, 100) / 100f) * size.height
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(path = path, color = lineColor, style = Stroke(width = 4f))
                    }
                }
            }
        }
    }
}
