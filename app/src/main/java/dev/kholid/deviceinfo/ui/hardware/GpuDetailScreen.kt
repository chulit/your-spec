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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.GpuDetail
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.BigValue
import dev.kholid.deviceinfo.ui.components.CheckRow
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LabelValue
import dev.kholid.deviceinfo.ui.components.LabelValueGrid
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.MonoBox
import dev.kholid.deviceinfo.ui.components.PercentBar
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.SpecChip
import dev.kholid.deviceinfo.ui.components.UnavailableStateBox
import kotlin.math.roundToInt

@Composable
fun GpuRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: GpuViewModel = viewModel(factory = GpuViewModel.factory(repository))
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

    GpuScreen(state = state, onBack = onBack, modifier = modifier)
}

@Composable
fun GpuScreen(
    state: GpuUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DetailScaffold(
        title = stringResource(R.string.gpu_title),
        onBack = onBack,
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (state) {
            GpuUiState.Loading -> LoadingStateBox(contentModifier)
            is GpuUiState.Unavailable -> UnavailableStateBox(state.status, contentModifier)
            is GpuUiState.Content -> GpuContent(detail = state.detail, modifier = contentModifier)
        }
    }
}

@Composable
private fun GpuContent(
    detail: GpuDetail,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionCard(title = stringResource(R.string.gpu_gl_title)) {
            Text(
                text = detail.renderer.value ?: "—",
                style = MaterialTheme.typography.headlineSmall,
                color = if (detail.renderer.value != null) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            // Versi GL bisa panjang (string driver), cukup tampil di grid.
            val chips = listOfNotNull(detail.vendor.value)
            if (chips.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    chips.forEach { chip -> SpecChip(label = chip) }
                }
            }
            LabelValueGrid(
                items = listOf(
                    stringResource(R.string.gpu_vendor) to detail.vendor.value,
                    stringResource(R.string.gpu_renderer) to detail.renderer.value,
                    stringResource(R.string.gpu_version) to detail.glVersion.value,
                    stringResource(R.string.gpu_shading) to detail.shadingLanguageVersion.value,
                    stringResource(R.string.gpu_extensions) to detail.extensions.value?.let {
                        stringResource(R.string.gpu_extensions_count, it.size)
                    },
                ),
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.gpu_extensions),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                MonoBox(
                    text = detail.extensions.value
                        ?.takeIf { it.isNotEmpty() }
                        ?.joinToString(" "),
                )
            }
        }

        SectionCard(title = stringResource(R.string.gpu_vulkan_title)) {
            CheckRow(
                label = stringResource(
                    if (detail.vulkanSupported) {
                        R.string.gpu_vulkan_supported
                    } else {
                        R.string.gpu_vulkan_unsupported
                    },
                ),
                supported = detail.vulkanSupported,
            )
            if (detail.vulkanSupported) {
                LabelValueGrid(
                    items = listOf(
                        stringResource(R.string.gpu_vulkan_api) to detail.vulkanApiVersion.value,
                        stringResource(R.string.gpu_vulkan_devices) to
                            detail.vulkanDevices.value?.size?.toString(),
                    ),
                )
                val devices = detail.vulkanDevices.value.orEmpty()
                if (devices.isEmpty()) {
                    LabelValue(
                        label = stringResource(R.string.gpu_vulkan_devices),
                        value = null,
                    )
                } else {
                    devices.forEach { device ->
                        LabelValue(
                            label = stringResource(R.string.gpu_vulkan_devices),
                            value = "${device.name} · ${device.apiVersion}",
                        )
                    }
                }
            }
        }

        SectionCard(title = stringResource(R.string.gpu_freq_title)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = stringResource(R.string.gpu_current_freq),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                BigValue(
                    text = detail.currentFreqHz.value?.let { frequencyText(it) } ?: "—",
                )
            }
            LabelValueGrid(
                items = listOf(
                    stringResource(R.string.gpu_min_freq) to
                        detail.minFreqHz.value?.let { frequencyText(it) },
                    stringResource(R.string.gpu_max_freq) to
                        detail.maxFreqHz.value?.let { frequencyText(it) },
                ),
            )
            UtilizationRow(detail.utilization)
        }
    }
}

@Composable
private fun UtilizationRow(utilization: Metric<Float>) {
    val value = utilization.value
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.gpu_utilization),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = value?.let {
                    stringResource(R.string.gauge_percent, (it * 100).roundToInt())
                } ?: "—",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        PercentBar(percent = value?.times(100f))
    }
}

@Composable
private fun frequencyText(hz: Long): String =
    if (hz >= 1_000_000_000L) {
        stringResource(R.string.gpu_freq_ghz, hz / 1_000_000_000f)
    } else {
        stringResource(R.string.gpu_freq_mhz, (hz / 1_000_000L).toInt())
    }
