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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.CameraFacing
import dev.kholid.deviceinfo.domain.model.CameraInfo
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.MetricRow
import dev.kholid.deviceinfo.ui.components.SectionTitle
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
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val yesText = stringResource(R.string.status_yes)
        val noText = stringResource(R.string.status_no)
        cameras.forEach { cam ->
            val facingLabel = when (cam.facing) {
                CameraFacing.BACK -> stringResource(R.string.camera_facing_back)
                CameraFacing.FRONT -> stringResource(R.string.camera_facing_front)
                CameraFacing.EXTERNAL -> stringResource(R.string.camera_facing_external)
                CameraFacing.UNKNOWN -> stringResource(R.string.camera_facing_unknown)
            }
            SectionTitle("$facingLabel (#${cam.id})")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                    MetricRow(
                        stringResource(R.string.camera_megapixel),
                        cam.megapixel.map { String.format(Locale.US, "%.1f MP", it) },
                    )
                    MetricRow(stringResource(R.string.camera_resolution), cam.resolutionPx)
                    MetricRow(
                        stringResource(R.string.camera_aperture),
                        cam.aperture.map { String.format(Locale.US, "f/%.2f", it) },
                    )
                    MetricRow(
                        stringResource(R.string.camera_focal),
                        cam.focalLengthMm.map { String.format(Locale.US, "%.1f mm", it) },
                    )
                    MetricRow(
                        stringResource(R.string.camera_zoom),
                        cam.maxZoom.map { String.format(Locale.US, "%.1fx", it) },
                    )
                    MetricRow(
                        stringResource(R.string.camera_ois),
                        cam.hasOis.map { if (it) yesText else noText },
                    )
                    MetricRow(
                        stringResource(R.string.camera_flash),
                        cam.hasFlash.map { if (it) yesText else noText },
                    )
                    MetricRow(
                        stringResource(R.string.camera_af),
                        cam.afModes.map { it.joinToString(", ") },
                    )
                }
            }
        }
    }
}
