package dev.kholid.deviceinfo.ui.hardware

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import dev.kholid.deviceinfo.domain.model.DisplayDetail
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.BigValue
import dev.kholid.deviceinfo.ui.components.CheckRow
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LabelValueGrid
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.MonoBox
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.SpecChip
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
    val resolution = if (detail.widthPx.value != null && detail.heightPx.value != null) {
        "${detail.widthPx.value} × ${detail.heightPx.value}"
    } else {
        null
    }
    val refreshText = detail.activeRefreshRateHz.value?.let {
        String.format(Locale.US, "%.0f Hz", it)
    }
    val densityText = detail.densityDpi.value?.let { "$it dpi" }
    val sizeText = detail.sizeInches.value?.let {
        String.format(Locale.US, "%.2f\"", it)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionCard(title = stringResource(R.string.display_panel_title)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                BigValue(text = resolution ?: "—")
                Text(
                    text = listOfNotNull(
                        stringResource(R.string.display_resolution),
                        refreshText,
                        densityText,
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            val chips = listOfNotNull(refreshText, densityText, sizeText)
            if (chips.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    chips.forEach { chip -> SpecChip(label = chip) }
                }
            }
            LabelValueGrid(
                items = listOf(
                    stringResource(R.string.display_resolution) to
                        resolution?.let { "$it px" },
                    stringResource(R.string.display_density) to densityText,
                    stringResource(R.string.display_size) to sizeText,
                    stringResource(R.string.display_refresh) to refreshText,
                ),
            )
            CheckRow(
                label = stringResource(R.string.display_hdr),
                supported = detail.hdrSupported,
            )
            if (detail.hdrSupported && detail.hdrTypes.isNotEmpty()) {
                detail.hdrTypes.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { type -> SpecChip(label = type) }
                    }
                }
            } else if (!detail.hdrSupported) {
                Text(
                    text = stringResource(R.string.display_hdr_none),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            CheckRow(
                label = stringResource(R.string.display_cutout),
                supported = detail.hasCutout,
            )
            if (detail.hasCutout) {
                MonoBox(text = detail.cutoutSummary.value)
            } else {
                Text(
                    text = stringResource(R.string.display_cutout_none),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        SectionCard(title = stringResource(R.string.display_modes_title)) {
            if (detail.supportedModes.isEmpty()) {
                Text(
                    text = "—",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                detail.supportedModes.forEach { mode ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = String.format(
                                Locale.US,
                                "%d × %d @ %.0f Hz",
                                mode.widthPx,
                                mode.heightPx,
                                mode.refreshRateHz,
                            ),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (mode.active) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                        if (mode.active) {
                            SpecChip(label = stringResource(R.string.display_mode_active))
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
