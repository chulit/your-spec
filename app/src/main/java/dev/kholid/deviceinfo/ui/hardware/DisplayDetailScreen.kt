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
import dev.kholid.deviceinfo.domain.model.DisplayDetail
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.MetricRow
import dev.kholid.deviceinfo.ui.components.SectionTitle
import dev.kholid.deviceinfo.ui.components.UnavailableStateBox
import java.util.Locale

@Composable
fun DisplayRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: DisplayViewModel = viewModel(factory = DisplayViewModel.factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleStartStop(onStart = viewModel::start, onStop = viewModel::stop)
    DisplayScreen(state = state, onBack = onBack, modifier = modifier)
}

@Composable
fun DisplayScreen(
    state: DisplayUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DetailScaffold(
        title = stringResource(R.string.display_title),
        onBack = onBack,
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (state) {
            DisplayUiState.Loading -> LoadingStateBox(contentModifier)
            is DisplayUiState.Unavailable -> UnavailableStateBox(state.status, contentModifier)
            is DisplayUiState.Content -> DisplayContent(state.detail, contentModifier)
        }
    }
}

@Composable
private fun DisplayContent(
    detail: DisplayDetail,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SectionTitle(stringResource(R.string.display_panel_title))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                val res = if (detail.widthPx.value != null && detail.heightPx.value != null) {
                    Metric.available("${detail.widthPx.value} × ${detail.heightPx.value} px")
                } else {
                    Metric.missing()
                }
                MetricRow(stringResource(R.string.display_resolution), res)
                MetricRow(
                    stringResource(R.string.display_density),
                    detail.densityDpi.map { "$it dpi" },
                )
                MetricRow(
                    stringResource(R.string.display_size),
                    detail.sizeInches.map { String.format(Locale.US, "%.2f\"", it) },
                )
                MetricRow(
                    stringResource(R.string.display_refresh),
                    detail.activeRefreshRateHz.map { String.format(Locale.US, "%.0f Hz", it) },
                )
                MetricRow(
                    stringResource(R.string.display_hdr),
                    if (detail.hdrSupported) {
                        Metric.available(detail.hdrTypes.joinToString(", "))
                    } else {
                        Metric.available(stringResource(R.string.display_hdr_none))
                    },
                )
                MetricRow(
                    stringResource(R.string.display_cutout),
                    if (detail.hasCutout) {
                        detail.cutoutSummary
                    } else {
                        Metric.available(stringResource(R.string.display_cutout_none))
                    },
                )
            }
        }

        SectionTitle(stringResource(R.string.display_modes_title))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (detail.supportedModes.isEmpty()) {
                    Text(
                        text = stringResource(R.string.status_unavailable),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    detail.supportedModes.forEach { mode ->
                        val suffix = if (mode.active) " · ${stringResource(R.string.display_mode_active)}" else ""
                        Text(
                            text = String.format(
                                Locale.US,
                                "%d × %d @ %.0f Hz%s",
                                mode.widthPx,
                                mode.heightPx,
                                mode.refreshRateHz,
                                suffix,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (mode.active) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                    }
                }
            }
        }
    }
}
