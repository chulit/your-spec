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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.StorageDetail
import dev.kholid.deviceinfo.domain.model.StorageVolumeInfo
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.BigValue
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LabelValueGrid
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.MonoBox
import dev.kholid.deviceinfo.ui.components.PercentBar
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.SpecChip
import dev.kholid.deviceinfo.ui.components.UnavailableStateBox
import dev.kholid.deviceinfo.ui.components.formatBytes
import kotlin.math.roundToInt

@Composable
fun StorageRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: StorageViewModel = viewModel(factory = StorageViewModel.factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleStartStop(onStart = viewModel::start, onStop = viewModel::stop)
    StorageScreen(state = state, onBack = onBack, modifier = modifier)
}

@Composable
fun StorageScreen(
    state: StorageUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DetailScaffold(
        title = stringResource(R.string.storage_title),
        onBack = onBack,
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (state) {
            StorageUiState.Loading -> LoadingStateBox(contentModifier)
            is StorageUiState.Unavailable -> UnavailableStateBox(state.status, contentModifier)
            is StorageUiState.Content -> StorageContent(state.detail, contentModifier)
        }
    }
}

@Composable
private fun StorageContent(
    detail: StorageDetail,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (detail.volumes.isEmpty()) {
            SectionCard(title = stringResource(R.string.storage_title)) {
                Text(
                    text = "—",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            detail.volumes.forEach { volume ->
                VolumeCard(volume)
            }
        }
    }
}

@Composable
private fun VolumeCard(volume: StorageVolumeInfo) {
    val total = volume.totalBytes.value
    val used = volume.usedBytes.value
    val usedPercent = if (total != null && total > 0 && used != null) {
        used.toFloat() / total.toFloat() * 100f
    } else {
        null
    }

    SectionCard(title = volume.name) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.storage_used),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = used?.let { formatBytes(it) } ?: "—",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            BigValue(
                text = usedPercent?.let {
                    stringResource(R.string.gauge_percent, it.roundToInt())
                } ?: "—",
            )
        }
        PercentBar(percent = usedPercent)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "${stringResource(R.string.storage_available)} " +
                    (volume.availableBytes.value?.let { formatBytes(it) } ?: "—"),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "${stringResource(R.string.storage_total)} " +
                    (total?.let { formatBytes(it) } ?: "—"),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            volume.fsType.value?.let { fsType ->
                SpecChip(label = fsType)
            }
            SpecChip(
                label = stringResource(
                    if (volume.removable) {
                        R.string.storage_removable_yes
                    } else {
                        R.string.storage_removable_no
                    },
                ),
            )
        }
        LabelValueGrid(
            items = listOf(
                stringResource(R.string.storage_total) to total?.let { formatBytes(it) },
                stringResource(R.string.storage_used) to used?.let { formatBytes(it) },
                stringResource(R.string.storage_available) to
                    volume.availableBytes.value?.let { formatBytes(it) },
                stringResource(R.string.storage_fs) to volume.fsType.value,
            ),
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(R.string.storage_path),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            MonoBox(text = volume.path.value)
        }
    }
}
