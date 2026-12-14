package dev.kholid.deviceinfo.ui.hardware

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.MemoryDetail
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.BigValue
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LabelValueGrid
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.PercentBar
import dev.kholid.deviceinfo.ui.components.PercentRing
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.UnavailableStateBox
import dev.kholid.deviceinfo.ui.components.formatBytes

@Composable
fun MemoryRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: MemoryViewModel = viewModel(factory = MemoryViewModel.factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleStartStop(onStart = viewModel::start, onStop = viewModel::stop)
    MemoryScreen(state = state, onBack = onBack, modifier = modifier)
}

@Composable
fun MemoryScreen(
    state: MemoryUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DetailScaffold(
        title = stringResource(R.string.memory_title),
        onBack = onBack,
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (state) {
            MemoryUiState.Loading -> LoadingStateBox(contentModifier)
            is MemoryUiState.Unavailable -> UnavailableStateBox(state.status, contentModifier)
            is MemoryUiState.Content -> MemoryContent(state.detail, contentModifier)
        }
    }
}

@Composable
private fun MemoryContent(
    detail: MemoryDetail,
    modifier: Modifier = Modifier,
) {
    val total = detail.totalBytes.value
    val used = detail.usedBytes.value
    val usedPercent = if (total != null && total > 0 && used != null) {
        used.toFloat() / total.toFloat() * 100f
    } else {
        null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionCard(title = stringResource(R.string.memory_ram_title)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.memory_total),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    BigValue(text = total?.let { formatBytes(it) } ?: "—")
                }
                PercentRing(percent = usedPercent)
            }
            PercentBar(percent = usedPercent)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${stringResource(R.string.memory_used)} " +
                        (used?.let { formatBytes(it) } ?: "—"),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${stringResource(R.string.memory_available)} " +
                        (detail.availableBytes.value?.let { formatBytes(it) } ?: "—"),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            val lowMemTrue = stringResource(R.string.status_yes)
            val lowMemFalse = stringResource(R.string.status_no)
            LabelValueGrid(
                items = listOf(
                    stringResource(R.string.memory_total) to total?.let { formatBytes(it) },
                    stringResource(R.string.memory_used) to used?.let { formatBytes(it) },
                    stringResource(R.string.memory_available) to
                        detail.availableBytes.value?.let { formatBytes(it) },
                    stringResource(R.string.memory_cached) to
                        detail.cachedBytes.value?.let { formatBytes(it) },
                    stringResource(R.string.memory_swap_total) to
                        detail.swapTotalBytes.value?.let { formatBytes(it) },
                    stringResource(R.string.memory_swap_free) to
                        detail.swapFreeBytes.value?.let { formatBytes(it) },
                    stringResource(R.string.memory_low) to
                        detail.lowMemory.value?.let { if (it) lowMemTrue else lowMemFalse },
                ),
            )
        }

        SectionCard(title = stringResource(R.string.memory_processes_title)) {
            if (detail.topProcesses.isEmpty()) {
                Text(
                    text = "—",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                detail.topProcesses.forEach { proc ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${proc.name} (${proc.pid})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = formatBytes(proc.rssBytes),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (total != null && total > 0) {
                            PercentBar(
                                percent = proc.rssBytes.toFloat() / total.toFloat() * 100f,
                            )
                        }
                    }
                }
            }
        }
    }
}
