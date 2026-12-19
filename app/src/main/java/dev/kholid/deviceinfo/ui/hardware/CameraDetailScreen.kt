package dev.kholid.deviceinfo.ui.hardware

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import dev.kholid.deviceinfo.domain.model.CameraFacing
import dev.kholid.deviceinfo.domain.model.CameraInfo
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
fun CameraRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: CameraViewModel = viewModel(factory = CameraViewModel.factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleStartStop(onStart = viewModel::start, onStop = viewModel::stop)
    CameraScreen(state = state, onBack = onBack, modifier = modifier)
}

@Composable
fun CameraScreen(
    state: CameraUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DetailScaffold(
        title = stringResource(R.string.camera_title),
        onBack = onBack,
        modifier = modifier,
        showBack = false,
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (state) {
            CameraUiState.Loading -> LoadingStateBox(contentModifier)
            is CameraUiState.Unavailable -> UnavailableStateBox(state.status, contentModifier)
            is CameraUiState.Content -> CameraContent(state.cameras, contentModifier)
        }
    }
}

@Composable
private fun CameraContent(
    cameras: List<CameraInfo>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (cameras.isEmpty()) {
            SectionCard(title = null) {
                Text(
                    text = stringResource(R.string.status_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        cameras.forEach { cam ->
            val facingLabel = when (cam.facing) {
                CameraFacing.BACK -> stringResource(R.string.camera_facing_back)
                CameraFacing.FRONT -> stringResource(R.string.camera_facing_front)
                CameraFacing.EXTERNAL -> stringResource(R.string.camera_facing_external)
                CameraFacing.UNKNOWN -> stringResource(R.string.camera_facing_unknown)
            }
            SectionCard(title = "$facingLabel (#${cam.id})") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BigValue(
                        text = cam.megapixel.value?.let {
                            String.format(Locale.US, "%.1f MP", it)
                        } ?: "—",
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        val apertureFocal = listOfNotNull(
                            cam.aperture.value?.let {
                                String.format(Locale.US, "f/%.2f", it)
                            },
                            cam.focalLengthMm.value?.let {
                                String.format(Locale.US, "%.1f mm", it)
                            },
                        )
                        Text(
                            text = if (apertureFocal.isEmpty()) {
                                "—"
                            } else {
                                apertureFocal.joinToString(" · ")
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = cam.resolutionPx.value ?: "—",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                // Chip hanya untuk fitur yang benar-benar ada.
                if (cam.hasOis.value == true || cam.hasFlash.value == true) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (cam.hasOis.value == true) {
                            SpecChip(label = stringResource(R.string.camera_ois))
                        }
                        if (cam.hasFlash.value == true) {
                            SpecChip(label = stringResource(R.string.camera_flash))
                        }
                    }
                }
                LabelValueGrid(
                    items = listOf(
                        stringResource(R.string.camera_resolution) to cam.resolutionPx.value,
                        stringResource(R.string.camera_aperture) to
                            cam.aperture.value?.let {
                                String.format(Locale.US, "f/%.2f", it)
                            },
                        stringResource(R.string.camera_focal) to
                            cam.focalLengthMm.value?.let {
                                String.format(Locale.US, "%.1f mm", it)
                            },
                        stringResource(R.string.camera_zoom) to
                            cam.maxZoom.value?.let {
                                String.format(Locale.US, "%.1fx", it)
                            },
                    ),
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CheckRow(
                        label = stringResource(R.string.camera_ois),
                        supported = cam.hasOis.value,
                    )
                    CheckRow(
                        label = stringResource(R.string.camera_flash),
                        supported = cam.hasFlash.value,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.camera_af),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    MonoBox(
                        text = cam.afModes.value
                            ?.takeIf { it.isNotEmpty() }
                            ?.joinToString(", "),
                    )
                }
            }
        }
    }
}
