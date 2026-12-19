package dev.kholid.deviceinfo.ui.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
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
import dev.kholid.deviceinfo.ui.components.BigValue
import dev.kholid.deviceinfo.ui.components.BlockBar
import dev.kholid.deviceinfo.ui.components.CpuLoadChart
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.ShortcutTile
import dev.kholid.deviceinfo.ui.components.statusText
import dev.kholid.deviceinfo.ui.theme.DeviceInfoTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun DashboardRoute(
    repository: DeviceRepository,
    modifier: Modifier = Modifier,
    onOpen: (String) -> Unit = {},
) {
    val viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Flow harus di-remember: cpuDetail() membuat Flow baru tiap panggilan,
    // dan collectAsStateWithLifecycle me-restart koleksi bila instance Flow
    // berubah. Tanpa remember, tiap recomposition (tiap detik) koleksi
    // mulai dari nol dan emisi pertamanya tidak pernah sampai — panel CPU
    // kosong permanen.
    val cpuDetailFlow = remember(repository) { repository.cpuDetail() }
    val cpuDetail by cpuDetailFlow.collectAsStateWithLifecycle(initialValue = null)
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
    // Kunci konten per fase, bukan per instance state: emisi live tiap
    // detik harus memperbarui isi di tempat, bukan memicu transisi dan
    // animasi masuk ulang yang membuat halaman berkedip.
    AnimatedContent(
        targetState = state,
        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(220)) },
        contentKey = { current ->
            when (current) {
                DashboardUiState.Loading -> "loading"
                is DashboardUiState.Unavailable -> "unavailable"
                is DashboardUiState.Content -> "content"
            }
        },
        modifier = modifier,
        label = "dashboardState",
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

/** Nilai live di model berupa fraksi 0..1; tampilkan sebagai persen. */
@Composable
private fun animatedPercent(value: Float?): String {
    val target = value?.let { (it * 100f).roundToInt() }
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
    // Sampel beban CPU nyata selama layar terbuka, untuk grafik garis.
    val cpuSamples = remember { mutableStateListOf<Float>() }
    LaunchedEffect(live.cpuLoad.value) {
        live.cpuLoad.value?.let { value ->
            cpuSamples.add(value * 100f)
            while (cpuSamples.size > 60) cpuSamples.removeAt(0)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Panel CPU meniru kartu DevCheck: "CPU load: X%" di atas,
        // grid 2 kolom frekuensi core besar di tengah, grafik area
        // beban live bergelombang di latar bawah panel.
        SectionCard(
            title = stringResource(R.string.gauge_cpu),
            onClick = { onOpen("hardware/cpu") },
            enterDelayMillis = 0,
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (live.cpuLoadEstimated) "load~: " else "load: ",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = animatedPercent(live.cpuLoad.value),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            },
        ) {
            state.identity.soc.value?.let { soc ->
                Text(
                    text = soc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(modifier = Modifier.fillMaxWidth()) {
                if (cpuSamples.size >= 2) {
                    CpuLoadChart(
                        samples = cpuSamples,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(150.dp),
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    if (cores.isEmpty()) {
                        Text(
                            text = "frekuensi core tidak terbaca",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        cores.chunked(2).forEach { rowCores ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                rowCores.forEach { core ->
                                    val freq = core.currentFreqKHz.value
                                    Text(
                                        text = freq?.let { khz ->
                                            stringResource(
                                                R.string.cpu_freq_mhz,
                                                (khz / 1000).toInt(),
                                            )
                                        } ?: "—",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = if (freq == null) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (rowCores.size == 1) {
                                    Box(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
            Text(
                text = "└─ " + stringResource(R.string.health_thermal) + ": " +
                    (live.thermalStatus.value?.let { thermalLabel(it) } ?: "—"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        // Panel baterai lebar penuh: angka besar + bar blok.
        SectionCard(
            title = stringResource(R.string.gauge_battery),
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
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            BlockBar(percent = live.batteryLevel.value?.times(100f))
        }

        // RAM dan penyimpanan berdampingan.
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionCard(
                title = stringResource(R.string.gauge_memory),
                modifier = Modifier.weight(1f),
                onClick = { onOpen("hardware/memory") },
                enterDelayMillis = 110,
            ) {
                BigValue(text = animatedPercent(live.memoryUsed.value))
                BlockBar(percent = live.memoryUsed.value?.times(100f), blocks = 10)
            }
            SectionCard(
                title = stringResource(R.string.hardware_storage_title),
                modifier = Modifier.weight(1f),
                onClick = { onOpen("hardware/storage") },
                enterDelayMillis = 160,
            ) {
                BigValue(text = animatedPercent(live.storageUsed.value))
                BlockBar(percent = live.storageUsed.value?.times(100f), blocks = 10)
            }
        }

        IdentityCard(identity = state.identity)

        val health = remember(live) { HealthSummary.from(live) }
        HealthCard(health = health)

        Text(
            text = "$ ls pintasan/",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        val shortcuts = listOf(
            Triple(Icons.Filled.Info, R.string.tab_hardware, "hardware"),
            Triple(Icons.Filled.Favorite, R.string.battery_title, "hardware/battery"),
            Triple(Icons.Filled.Star, R.string.sensors_title, "hardware/sensors"),
            Triple(Icons.Filled.Build, R.string.tab_tools, "tools"),
            Triple(Icons.Filled.PlayArrow, R.string.tab_benchmark, "benchmark"),
            Triple(Icons.Filled.Settings, R.string.tab_settings, "settings"),
        )
        shortcuts.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

    SectionCard(
        title = stringResource(R.string.tab_hardware),
        modifier = modifier,
        enterDelayMillis = 210,
    ) {
        IdentityRow(
            label = "model",
            value = listOfNotNull(
                identity.manufacturer.value,
                identity.model.value,
            ).joinToString(" ").ifBlank { null },
        )
        IdentityRow(
            label = "android",
            value = identity.androidVersion.value?.let { version -> "Android $version" },
        )
        IdentityRow(label = "soc", value = identity.soc.value)
        IdentityRow(
            label = stringResource(R.string.label_security_patch).lowercase(),
            value = identity.securityPatch.value,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "└─",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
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

@Composable
private fun IdentityRow(label: String, value: String?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.35f),
        )
        Text(
            text = value ?: "—",
            style = MaterialTheme.typography.bodyMedium,
            color = if (value == null) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            modifier = Modifier.weight(0.65f),
        )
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
