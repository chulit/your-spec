package dev.kholid.deviceinfo.ui.tools

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.UsageTimeRange
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.BigValue
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.PercentBar
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.SpecChip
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
                modifier = contentMod.fillMaxSize().padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SectionCard(title = stringResource(R.string.tool_screentime_title)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BigValue(
                            text = if (s.items.isEmpty()) {
                                "—"
                            } else {
                                formatDurationMs(s.items.sumOf { it.foregroundTimeMs })
                            },
                        )
                        SpecChip(label = "${s.items.size} aplikasi")
                    }
                    UsageRangeSelector(
                        ranges = UsageTimeRange.entries,
                        selected = s.range,
                        onSelect = vm::selectRange,
                    )
                }
                if (s.items.isEmpty()) {
                    SectionCard(title = null) {
                        Text(
                            text = stringResource(R.string.status_unavailable),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    val maxMs = s.items.maxOf { it.foregroundTimeMs }.coerceAtLeast(1L)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(s.items, key = { it.packageName }) { item ->
                            UsageRowCard(
                                title = item.appName,
                                subtitle = item.packageName,
                                value = formatDurationMs(item.foregroundTimeMs),
                                percent = item.foregroundTimeMs * 100f / maxMs,
                            )
                        }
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
                modifier = contentMod.fillMaxSize().padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SectionCard(title = stringResource(R.string.tool_netusage_title)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BigValue(
                            text = if (s.items.isEmpty()) {
                                "—"
                            } else {
                                formatBytes(s.items.sumOf { it.totalBytes })
                            },
                        )
                        SpecChip(label = "${s.items.size} aplikasi")
                    }
                    UsageRangeSelector(
                        ranges = listOf(UsageTimeRange.SEVEN_DAYS, UsageTimeRange.THIRTY_DAYS),
                        selected = s.range,
                        onSelect = vm::selectRange,
                    )
                }
                if (s.items.isEmpty()) {
                    SectionCard(title = null) {
                        Text(
                            text = stringResource(R.string.status_unavailable),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    val maxBytes = s.items.maxOf { it.totalBytes }.coerceAtLeast(1L)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(s.items, key = { it.packageName }) { item ->
                            UsageRowCard(
                                title = item.appName,
                                subtitle = "↓ ${formatBytes(item.rxBytes)} · ↑ ${formatBytes(item.txBytes)}",
                                value = formatBytes(item.totalBytes),
                                percent = item.totalBytes * 100f / maxBytes,
                            )
                        }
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

/** Baris aplikasi: avatar inisial, nama + package, nilai hijau, bar relatif. */
@Composable
private fun UsageRowCard(
    title: String,
    subtitle: String,
    value: String,
    percent: Float,
) {
    SectionCard(title = null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = title.firstOrNull()?.uppercase() ?: "—",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        PercentBar(percent = percent)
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
            modifier = modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionCard(title = null) {
                Text(
                    text = stringResource(R.string.usage_access_guide),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Button(onClick = onOpenSettings) {
                    Text(stringResource(R.string.usage_access_open))
                }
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
