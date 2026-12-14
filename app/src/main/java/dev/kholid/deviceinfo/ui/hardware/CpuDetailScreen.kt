package dev.kholid.deviceinfo.ui.hardware

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.CpuCluster
import dev.kholid.deviceinfo.domain.model.CpuClusterType
import dev.kholid.deviceinfo.domain.model.CpuCore
import dev.kholid.deviceinfo.domain.model.CpuDetail
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.BigValue
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LabelValueGrid
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.MonoBox
import dev.kholid.deviceinfo.ui.components.PercentBar
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.SpecChip
import dev.kholid.deviceinfo.ui.components.UnavailableStateBox
import kotlin.math.roundToInt

@Composable
fun CpuRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: CpuViewModel = viewModel(factory = CpuViewModel.factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.start()
                Lifecycle.Event.ON_STOP -> viewModel.stop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stop()
        }
    }

    CpuScreen(state = state, onBack = onBack, modifier = modifier)
}

@Composable
fun CpuScreen(
    state: CpuUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DetailScaffold(
        title = stringResource(R.string.cpu_title),
        onBack = onBack,
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (state) {
            CpuUiState.Loading -> LoadingStateBox(contentModifier)
            is CpuUiState.Unavailable -> UnavailableStateBox(state.status, contentModifier)
            is CpuUiState.Content -> CpuContent(detail = state.detail, modifier = contentModifier)
        }
    }
}

@Composable
private fun CpuContent(
    detail: CpuDetail,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionCard(title = stringResource(R.string.cpu_specs_title)) {
            Text(
                text = detail.hardware.value ?: "—",
                style = MaterialTheme.typography.headlineSmall,
                color = if (detail.hardware.value != null) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            val chips = listOfNotNull(
                detail.architecture.value,
                detail.abi.value,
                detail.cores.size.takeIf { it > 0 }?.let { "$it core" },
            )
            if (chips.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    chips.forEach { chip -> SpecChip(label = chip) }
                }
            }
            LabelValueGrid(
                items = listOf(
                    stringResource(R.string.cpu_architecture) to detail.architecture.value,
                    stringResource(R.string.cpu_abi) to detail.abi.value,
                    stringResource(R.string.cpu_bogomips) to detail.bogomips.value,
                    stringResource(R.string.cpu_hardware) to detail.hardware.value,
                ),
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.cpu_features),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                MonoBox(
                    text = detail.features.value
                        ?.takeIf { it.isNotEmpty() }
                        ?.joinToString(" "),
                )
            }
        }

        SectionCard(title = stringResource(R.string.cpu_topology_title)) {
            if (detail.clusters.isEmpty()) {
                Text(
                    text = "—",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                detail.clusters.forEachIndexed { index, cluster ->
                    if (index > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHighest)
                    }
                    ClusterRow(cluster)
                }
            }
        }

        SectionCard(title = stringResource(R.string.cpu_cores_title)) {
            val loads = detail.cores.mapNotNull { it.load.value }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = stringResource(R.string.cpu_cores_title),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                BigValue(
                    text = if (loads.isEmpty()) {
                        "—"
                    } else {
                        stringResource(
                            R.string.cpu_load_percent,
                            (loads.average() * 100).roundToInt(),
                        )
                    },
                )
            }
            if (detail.cores.isEmpty()) {
                Text(
                    text = "—",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                detail.cores.forEach { core -> CoreRow(core) }
            }
        }
    }
}

@Composable
private fun ClusterRow(cluster: CpuCluster) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(cluster.type.labelRes()),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = frequencyRangeText(cluster.minFreqKHz, cluster.maxFreqKHz),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = stringResource(
                R.string.cpu_cluster_cores,
                cluster.coreIds.size,
                cluster.coreIds.joinToString(", "),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SpecChip(label = "${cluster.coreIds.size} core")
            cluster.governor.value?.let { governor ->
                SpecChip(label = governor)
            }
        }
        if (cluster.governor.value == null) {
            Text(
                text = "${stringResource(R.string.cpu_governor)}: —",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CoreRow(core: CpuCore) {
    val load = core.load
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.cpu_core_name, core.id),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = core.currentFreqKHz.value?.let { frequencyText(it) } ?: "—",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = load.value?.let {
                    stringResource(R.string.cpu_load_percent, (it * 100).roundToInt())
                } ?: "—",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        PercentBar(percent = load.value?.times(100f))
    }
}

@Composable
private fun frequencyText(khz: Long): String =
    if (khz >= 1_000_000L) {
        stringResource(R.string.cpu_freq_ghz, khz / 1_000_000f)
    } else {
        stringResource(R.string.cpu_freq_mhz, (khz / 1_000L).toInt())
    }

@Composable
private fun frequencyRangeText(min: Metric<Long>, max: Metric<Long>): String {
    val minText = min.value?.let { frequencyText(it) }
    val maxText = max.value?.let { frequencyText(it) }
    return if (minText != null && maxText != null) {
        stringResource(R.string.cpu_freq_range, minText, maxText)
    } else {
        "—"
    }
}

private fun CpuClusterType.labelRes(): Int = when (this) {
    CpuClusterType.ALL -> R.string.cpu_cluster_all
    CpuClusterType.LITTLE -> R.string.cpu_cluster_little
    CpuClusterType.BIG -> R.string.cpu_cluster_big
    CpuClusterType.PRIME -> R.string.cpu_cluster_prime
}
