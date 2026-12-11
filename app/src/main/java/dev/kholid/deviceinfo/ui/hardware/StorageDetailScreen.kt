package dev.kholid.deviceinfo.ui.hardware

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.StorageDetail
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.MetricRow
import dev.kholid.deviceinfo.ui.components.SectionTitle
import dev.kholid.deviceinfo.ui.components.UnavailableStateBox
import dev.kholid.deviceinfo.ui.components.formatBytes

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
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        detail.volumes.forEach { volume ->
            SectionTitle(volume.name)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val total = volume.totalBytes.value
                    val used = volume.usedBytes.value
                    if (total != null && total > 0 && used != null) {
                        LinearProgressIndicator(
                            progress = { (used.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    MetricRow(stringResource(R.string.storage_total), volume.totalBytes.map(::formatBytes))
                    MetricRow(stringResource(R.string.storage_used), volume.usedBytes.map(::formatBytes))
                    MetricRow(stringResource(R.string.storage_available), volume.availableBytes.map(::formatBytes))
                    MetricRow(stringResource(R.string.storage_fs), volume.fsType)
                    MetricRow(stringResource(R.string.storage_path), volume.path)
                    Text(
                        text = if (volume.removable) {
                            stringResource(R.string.storage_removable_yes)
                        } else {
                            stringResource(R.string.storage_removable_no)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
