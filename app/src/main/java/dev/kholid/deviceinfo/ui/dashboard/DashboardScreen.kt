package dev.kholid.deviceinfo.ui.dashboard

import androidx.compose.animation.Crossfade
import kotlin.math.roundToInt
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.CpuCore
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.model.DeviceIdentity
import dev.kholid.deviceinfo.domain.model.HealthSummary
import dev.kholid.deviceinfo.domain.model.ThermalStatus
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.AreaChart
import dev.kholid.deviceinfo.ui.components.BigValue
import dev.kholid.deviceinfo.ui.components.LabelValue
import dev.kholid.deviceinfo.ui.components.PercentBar
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.ShortcutTile
import dev.kholid.deviceinfo.ui.components.SpecChip
import dev.kholid.deviceinfo.ui.components.statusText
import dev.kholid.deviceinfo.ui.theme.DeviceInfoTheme
import kotlinx.coroutines.delay

@Composable
fun DashboardRoute(
    repository: DeviceRepository,
    modifier: Modifier = Modifier,
    onOpen: (String) -> Unit = {},
) {
    val viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val cpuDetail by repository.cpuDetail().collectAsStateWithLifecycle(initialValue = null)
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
    DashboardScreen(
        state = state,
        onRetry = viewModel::refresh,
        modifier = modifier,
        cores = cpuDetail?.cores.orEmpty(),
        onOpen = onOpen,
    )
}

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    cores: List<CpuCore> = emptyList(),
    onOpen: (String) -> Unit = {},
) {
    Crossfade(
        targetState = state,
        animationSpec = tween(durationMillis = 220),
        modifier = modifier,
        label = "dashboardStateCrossfade",
    ) { current ->
        when (current) {
            DashboardUiState.Loading -> LoadingState()
            is DashboardUiState.Unavailable -> UnavailableState(
                status = current.status,
                onRetry = onRetry,
            )
            is DashboardUiState.Content -> DashboardContent(
                state = current,
                cores = cores,
                onOpen = onOpen,
            )
        }
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Text(
            text = stringResource(R.string.status_loading),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun UnavailableState(
    status: DataStatus,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.dashboard_unavailable),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (status != DataStatus.Unavailable) {
            Text(
                text = statusText(status),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        FilledTonalButton(onClick = onRetry) {
            Text(stringResource(R.string.action_retry))
        }
    }
}

@Composable
private fun animatedPercent(value: Float?): String {
    val target = value?.times(100)?.roundToInt()
    val animated by animateIntAsState(
        targetValue = target ?: 0,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 160f),
        label = "animatedPercent",
    )
    return if (target == null) "—" else "$animated%"
}

@Composable
private fun DashboardContent(
    state: DashboardUiState.Content,
    cores: List<CpuCore>,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val live = state.live
    // Sampel beban CPU nyata selama layar terbuka, untuk grafik area.
    val cpuSamples = remember { mutableStateListOf<Float>() }
    LaunchedEffect(live.cpuLoad.value) {
        live.cpuLoad.value?.let { value ->
            cpuSamples.add(value)
            while (cpuSamples.size > 60) cpuSamples.removeAt(0)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionCard(
            title = stringResource(R.string.gauge_cpu),
            onClick = { onOpen("hardware/cpu") },
            enterDelayMillis = 0,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = live.cpuLoad.value?.let {
                        stringResource(R.string.dashboard_cpu_load, (it * 100).roundToInt())
                    } ?: statusText(live.cpuLoad.status),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                BigValue(text = animatedPercent(live.cpuLoad.value))
            }
            if (cores.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    cores.chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            row.forEach { core ->
                                Text(
                                    text = core.currentFreqKHz.value?.let { khz ->
                                        stringResource(R.string.cpu_freq_mhz, (khz / 1000).toInt())
                                    } ?: "—",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (row.size == 1) {
                                Box(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            if (cpuSamples.size >= 2) {
                AreaChart(samples = cpuSamples)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionCard(
                title = stringResource(R.string.gauge_battery),
                modifier = Modifier.weight(1.25f),
                onClick = { onOpen("hardware/battery") },
                enterDelayMillis = 60,
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BigValue(text = animatedPercent(live.batteryLevel.value))
                    Text(
                        text = live.batteryTemperatureC.value?.let {
                            stringResource(R.string.gauge_temperature_value, it)
                        } ?: "—",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            SectionCard(
                title = stringResource(R.string.hardware_thermal_title),
                modifier = Modifier.weight(0.85f),
                onClick = { onOpen("hardware/thermal") },
                enterDelayMillis = 110,
            ) {
                LabelValue(
                    label = stringResource(R.string.health_thermal),
                    value = live.thermalStatus.value?.let { thermalLabel(it) },
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionCard(
                title = stringResource(R.string.gauge_memory),
                modifier = Modifier.weight(1f),
                onClick = { onOpen("hardware/memory") },
                enterDelayMillis = 160,
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    val metric = live.memoryUsed
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BigValue(text = animatedPercent(metric.value))
                        metric.value?.let { PercentBar(percent = it * 100) }
                            ?: Text(statusText(metric.status))
                    }
                }
            }
            SectionCard(
                title = stringResource(R.string.hardware_storage_title),
                modifier = Modifier.weight(1f),
                onClick = { onOpen("hardware/storage") },
                enterDelayMillis = 210,
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    val metric = live.storageUsed
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BigValue(text = animatedPercent(metric.value))
                        metric.value?.let { PercentBar(percent = it * 100) }
                            ?: Text(statusText(metric.status))
                    }
                }
            }
        }

        val shortcuts = listOf(
            Triple(Icons.Filled.Build, R.string.tab_tools, "tools"),
            Triple(Icons.Filled.PlayArrow, R.string.tab_benchmark, "benchmark"),
            Triple(Icons.Filled.Info, R.string.tab_hardware, "hardware"),
            Triple(Icons.Filled.Favorite, R.string.battery_title, "hardware/battery"),
            Triple(Icons.Filled.Star, R.string.sensors_title, "hardware/sensors"),
            Triple(Icons.Filled.Settings, R.string.tab_settings, "settings"),
        )
        shortcuts.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { (icon, labelRes, route) ->
                    ShortcutTile(
                        icon = icon,
                        label = stringResource(labelRes),
                        onClick = { onOpen(route) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        val health = remember(live) { HealthSummary.from(live) }
        HealthCard(health = health)

        IdentityCard(identity = state.identity)
    }
}

private fun thermalLabel(status: ThermalStatus): String = when (status) {
    ThermalStatus.NONE -> "Normal"
    ThermalStatus.LIGHT -> "Ringan"
    ThermalStatus.MODERATE -> "Sedang"
    ThermalStatus.SEVERE -> "Berat"
    ThermalStatus.CRITICAL -> "Kritis"
    ThermalStatus.EMERGENCY -> "Darurat"
    ThermalStatus.SHUTDOWN -> "Mati"
}

@Suppress("DEPRECATION")
@Composable
private fun IdentityCard(
    identity: DeviceIdentity,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1_800L)
            copied = false
        }
    }

    SectionCard(title = null, modifier = modifier, enterDelayMillis = 260) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            identity.manufacturer.value?.let { manufacturer ->
                Box(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = manufacturer.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1,
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = listOfNotNull(
                        identity.manufacturer.value,
                        identity.model.value,
                    ).joinToString(" ").ifBlank { statusText(identity.model.status) },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                identity.soc.value?.let { soc ->
                    Text(
                        text = soc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                identity.androidVersion.value?.let { version ->
                    Text(
                        text = "Android $version",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                identity.securityPatch.value?.let { patch ->
                    Text(
                        text = stringResource(R.string.label_security_patch) + " $patch",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                identity.androidVersion.value?.let { version ->
                    SpecChip(label = "Android $version")
                }
                identity.soc.value?.let { soc ->
                    SpecChip(label = soc)
                }
            }
            TextButton(
                onClick = {
                    val summary = listOfNotNull(
                        identity.manufacturer.value,
                        identity.model.value,
                        identity.soc.value,
                        identity.androidVersion.value?.let { "Android $it" },
                    ).joinToString(" · ")
                    if (summary.isNotBlank()) {
                        clipboard.setText(AnnotatedString(summary))
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        copied = true
                    }
                },
            ) {
                Text(
                    text = if (copied) {
                        stringResource(R.string.action_copied)
                    } else {
                        stringResource(R.string.action_copy_summary)
                    },
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardContentPreview() {
    val live = FakeDeviceRepository.sampleLiveMetrics()
    DeviceInfoTheme(dynamicColor = false) {
        DashboardScreen(
            state = DashboardUiState.Content(
                identity = FakeDeviceRepository.sampleIdentity(),
                live = live,
            ),
            onRetry = {},
        )
    }
}
