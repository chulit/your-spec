package dev.kholid.deviceinfo.ui.tools

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.UsageTimeRange
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.UnavailableStateBox
import dev.kholid.deviceinfo.ui.components.formatBytes

@Composable
fun ScreenTimeRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: ScreenTimeViewModel = viewModel(factory = ScreenTimeViewModel.factory(repository))
    val state by vm.uiState.collectAsStateWithLifecycle()
    LifecycleStartStop(onStart = vm::start, onStop = vm::stop)
    val context = LocalContext.current

    DetailScaffold(title = stringResource(R.string.tool_screentime_title), onBack = onBack, modifier = modifier) { pad ->
        val contentMod = Modifier.padding(pad)
        when (val s = state) {
            ScreenTimeUiState.Loading -> LoadingStateBox(contentMod)
            is ScreenTimeUiState.Unavailable -> UsageAccessUnavailable(
                status = s.status,
                onOpenSettings = {
                    runCatching { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
                },
                modifier = contentMod,
            )
            is ScreenTimeUiState.Content -> Column(
                modifier = contentMod.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                UsageRangeSelector(
                    ranges = UsageTimeRange.entries,
                    selected = s.range,
                    onSelect = vm::selectRange,
                )
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(s.items, key = { it.packageName }) { item ->
                        UsageRowCard(
                            title = item.appName,
                            subtitle = item.packageName,
                            value = formatDurationMs(item.foregroundTimeMs),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NetworkUsageRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: NetworkUsageViewModel = viewModel(factory = NetworkUsageViewModel.factory(repository))
    val state by vm.uiState.collectAsStateWithLifecycle()
    LifecycleStartStop(onStart = vm::start, onStop = vm::stop)
    val context = LocalContext.current

    DetailScaffold(title = stringResource(R.string.tool_netusage_title), onBack = onBack, modifier = modifier) { pad ->
        val contentMod = Modifier.padding(pad)
        when (val s = state) {
            NetworkUsageUiState.Loading -> LoadingStateBox(contentMod)
            is NetworkUsageUiState.Unavailable -> UsageAccessUnavailable(
                status = s.status,
                onOpenSettings = {
                    runCatching { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
                },
                modifier = contentMod,
            )
            is NetworkUsageUiState.Content -> Column(
                modifier = contentMod.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                UsageRangeSelector(
                    ranges = listOf(UsageTimeRange.SEVEN_DAYS, UsageTimeRange.THIRTY_DAYS),
                    selected = s.range,
                    onSelect = vm::selectRange,
                )
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(s.items, key = { it.packageName }) { item ->
                        UsageRowCard(
                            title = item.appName,
                            subtitle = "↓ ${formatBytes(item.rxBytes)} · ↑ ${formatBytes(item.txBytes)}",
                            value = formatBytes(item.totalBytes),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UsageRangeSelector(
    ranges: List<UsageTimeRange>,
    selected: UsageTimeRange,
    onSelect: (UsageTimeRange) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        ranges.forEachIndexed { index, range ->
            val label = when (range) {
                UsageTimeRange.TODAY -> stringResource(R.string.usage_range_today)
                UsageTimeRange.SEVEN_DAYS -> stringResource(R.string.usage_range_7d)
                UsageTimeRange.THIRTY_DAYS -> stringResource(R.string.usage_range_30d)
            }
            SegmentedButton(
                selected = range == selected,
                onClick = { onSelect(range) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = ranges.size),
            ) {
                Text(label)
            }
        }
    }
}

@Composable
private fun UsageRowCard(
    title: String,
    subtitle: String,
    value: String,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun UsageAccessUnavailable(
    status: DataStatus,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (status == DataStatus.PermissionRequired) {
        Column(
            modifier = modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.usage_access_guide),
                style = MaterialTheme.typography.bodyLarge,
            )
            Button(onClick = onOpenSettings) {
                Text(stringResource(R.string.usage_access_open))
            }
        }
    } else {
        UnavailableStateBox(status, modifier)
    }
}

private fun formatDurationMs(ms: Long): String {
    val totalMin = ms / 60_000L
    val hours = totalMin / 60L
    val mins = totalMin % 60L
    return if (hours > 0) "${hours}j ${mins}m" else "${mins}m"
}
