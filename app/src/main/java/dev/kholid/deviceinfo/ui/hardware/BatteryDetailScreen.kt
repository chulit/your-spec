package dev.kholid.deviceinfo.ui.hardware

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import dev.kholid.deviceinfo.ui.components.AreaChart
import dev.kholid.deviceinfo.ui.components.BigValue
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LabelValueGrid
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.PercentBar
import dev.kholid.deviceinfo.ui.components.SectionCard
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
        showBack = false,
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
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionCard(title = stringResource(R.string.battery_status_title)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BigValue(text = detail.levelPercent.value?.let { "$it%" } ?: "—")
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.battery_state),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = detail.status.value ?: "—",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (detail.status.value != null) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
            PercentBar(percent = detail.levelPercent.value?.toFloat())
            // Daya diturunkan dari tegangan × arus yang sama-sama nyata;
            // salah satu tidak tersedia berarti daya ikut "—".
            val voltageMv = detail.voltageMv.value
            val currentUa = detail.currentUa.value
            val powerW = if (voltageMv != null && currentUa != null) {
                voltageMv.toDouble() * currentUa / 1_000_000_000.0
            } else {
                null
            }
            LabelValueGrid(
                items = listOf(
                    stringResource(R.string.battery_temp) to
                        detail.temperatureC.value?.let {
                            String.format(Locale.US, "%.1f °C", it)
                        },
                    stringResource(R.string.battery_voltage) to
                        detail.voltageMv.value?.let {
                            String.format(Locale.US, "%.3f V", it / 1000.0)
                        },
                    stringResource(R.string.battery_current) to
                        detail.currentUa.value?.let { "${it / 1000} mA" },
                    "Daya" to powerW?.let { String.format(Locale.US, "%.2f W", it) },
                ),
            )
        }

        SectionCard(title = "Info") {
            LabelValueGrid(
                items = listOf(
                    stringResource(R.string.battery_tech) to detail.technology.value,
                    stringResource(R.string.battery_health) to detail.health.value,
                ),
            )
            // Bar kapasitas: terukur terhadap desain, hanya bila keduanya ada.
            val designMah = detail.designCapacityMah.value
            val measuredMah = detail.measuredCapacityMah.value
            val capacityPercent = if (designMah != null && measuredMah != null && designMah > 0) {
                measuredMah * 100f / designMah
            } else {
                null
            }
            PercentBar(percent = capacityPercent)
            LabelValueGrid(
                items = listOf(
                    stringResource(R.string.battery_design_cap) to
                        designMah?.let { "$it mAh" },
                    stringResource(R.string.battery_measured_cap) to
                        measuredMah?.let { measured ->
                            if (capacityPercent != null) {
                                "$measured mAh (${capacityPercent.toInt()}%)"
                            } else {
                                "$measured mAh"
                            }
                        },
                    stringResource(R.string.battery_cycles) to
                        detail.cycleCount.value?.toString(),
                ),
            )
        }

        SectionCard(title = stringResource(R.string.battery_history_title)) {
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
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = ranges.size,
                        ),
                    ) {
                        Text(label)
                    }
                }
            }
            if (history.size < 2) {
                Text(
                    text = stringResource(R.string.battery_history_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val chartDesc = stringResource(R.string.battery_history_title)
                Box(
                    modifier = Modifier.semantics { contentDescription = chartDesc },
                ) {
                    AreaChart(samples = history.map { it.levelPercent.toFloat() })
                }
            }
        }
    }
}
