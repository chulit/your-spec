package dev.kholid.deviceinfo.ui.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.BuildConfig
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.data.local.AppErrorLog
import dev.kholid.deviceinfo.data.local.AppPreferencesStore
import dev.kholid.deviceinfo.data.local.TemperatureUnit
import dev.kholid.deviceinfo.data.local.ThemeMode
import dev.kholid.deviceinfo.data.update.AppUpdater
import dev.kholid.deviceinfo.data.update.UpdateCheckResult
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.model.OverlayMetric
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.overlay.FloatingMonitorService
import dev.kholid.deviceinfo.ui.components.MetricRow
import dev.kholid.deviceinfo.ui.components.SectionTitle
import dev.kholid.deviceinfo.ui.components.formatBytes

@Composable
fun SettingsRoute(
    preferencesStore: AppPreferencesStore,
    repository: DeviceRepository,
    modifier: Modifier = Modifier,
    appUpdater: AppUpdater? = null,
) {
    val vm: SettingsViewModel = viewModel(
        factory = SettingsViewModel.factory(preferencesStore, repository, appUpdater),
    )
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val exportErrorLogLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri ->
        if (uri != null) {
            runCatching {
                val report = AppErrorLog.formatAll("v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(report.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )

        SectionTitle(stringResource(R.string.settings_theme_title))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.settings_dynamic_color), style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = state.settings.dynamicColor,
                        onCheckedChange = vm::setDynamicColor,
                    )
                }

                AnimatedVisibility(
                    visible = !state.settings.dynamicColor,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("Ungu", "Biru", "Hijau").forEachIndexed { idx, label ->
                            FilterChip(
                                selected = state.settings.accentIndex == idx,
                                onClick = { vm.setAccentIndex(idx) },
                                label = { Text(label) },
                            )
                        }
                    }
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val modes = ThemeMode.entries
                    modes.forEachIndexed { idx, mode ->
                        val label = when (mode) {
                            ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
                            ThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
                            ThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
                        }
                        SegmentedButton(
                            selected = state.settings.themeMode == mode,
                            onClick = { vm.setThemeMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = modes.size),
                        ) {
                            Text(label)
                        }
                    }
                }
            }
        }

        SectionTitle(stringResource(R.string.settings_units_title))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val units = TemperatureUnit.entries
                    units.forEachIndexed { idx, unit ->
                        SegmentedButton(
                            selected = state.settings.temperatureUnit == unit,
                            onClick = { vm.setTemperatureUnit(unit) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = units.size),
                        ) {
                            Text(if (unit == TemperatureUnit.CELSIUS) "°C" else "°F")
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(500L to "0.5s", 1000L to "1s", 2000L to "2s", 5000L to "5s").forEach { (ms, label) ->
                        FilterChip(
                            selected = state.settings.samplingIntervalMs == ms,
                            onClick = { vm.setSamplingIntervalMs(ms) },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }

        SectionTitle(stringResource(R.string.settings_overlay_title))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OverlayMetric.entries.forEach { m ->
                        FilterChip(
                            selected = m in state.settings.overlayMetrics,
                            onClick = { vm.toggleOverlayMetric(m) },
                            label = { Text(m.label) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        if (Settings.canDrawOverlays(context)) {
                            context.startForegroundService(Intent(context, FloatingMonitorService::class.java))
                        } else {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}"),
                            )
                            runCatching { context.startActivity(intent) }
                        }
                    }) {
                        Text(stringResource(R.string.settings_overlay_start))
                    }
                    OutlinedButton(onClick = {
                        context.stopService(Intent(context, FloatingMonitorService::class.java))
                    }) {
                        Text(stringResource(R.string.settings_overlay_stop))
                    }
                }
            }
        }

        SectionTitle(stringResource(R.string.settings_privilege_title))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricRow(
                    stringResource(R.string.settings_privilege_mode),
                    Metric.available(state.privilegeStatus.mode.name),
                )
                MetricRow(
                    "Shizuku",
                    Metric.available(if (state.privilegeStatus.shizukuAvailable) stringResource(R.string.status_yes) else stringResource(R.string.status_no)),
                )
                MetricRow(
                    "Root",
                    Metric.available(if (state.privilegeStatus.rootAvailable) stringResource(R.string.status_yes) else stringResource(R.string.status_no)),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        runCatching { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
                    }) {
                        Text(stringResource(R.string.usage_access_open))
                    }
                }
            }
        }

        SectionTitle(stringResource(R.string.settings_update_title))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricRow(
                    stringResource(R.string.settings_update_current),
                    Metric.available("v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"),
                )
                Button(
                    onClick = vm::checkForUpdate,
                    enabled = !state.checkingUpdate && !state.downloadingUpdate,
                ) {
                    Text(
                        if (state.checkingUpdate) {
                            stringResource(R.string.settings_update_checking)
                        } else {
                            stringResource(R.string.settings_update_check)
                        },
                    )
                }
                when (val res = state.updateResult) {
                    is UpdateCheckResult.UpToDate -> Text(
                        text = stringResource(R.string.settings_update_uptodate),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    is UpdateCheckResult.UpdateAvailable -> {
                        Text(
                            text = stringResource(R.string.settings_update_available, res.release.tagName),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (res.release.releaseNotes.isNotBlank()) {
                            Text(
                                text = res.release.releaseNotes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (res.release.apkDownloadUrl != null) {
                            Button(
                                onClick = { vm.downloadAndInstall(res.release) },
                                enabled = !state.downloadingUpdate,
                            ) {
                                Text(
                                    if (state.downloadingUpdate) {
                                        stringResource(R.string.settings_update_downloading)
                                    } else {
                                        stringResource(R.string.settings_update_install)
                                    },
                                )
                            }
                            if (state.downloadingUpdate) {
                                val progress = state.downloadProgress
                                if (progress != null) {
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    val pct = (progress * 100).toInt()
                                    Text(
                                        text = "$pct% · ${formatBytes(state.downloadedBytes)} / ${formatBytes(state.totalDownloadBytes)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                    Text(
                                        text = formatBytes(state.downloadedBytes),
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        } else if (res.release.htmlUrl.isNotBlank()) {
                            OutlinedButton(onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(res.release.htmlUrl)))
                                }
                            }) {
                                Text(stringResource(R.string.settings_update_open_github))
                            }
                        }
                    }
                    is UpdateCheckResult.Error -> Text(
                        text = res.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                    null -> Unit
                }
                state.updateError?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (state.updateError != null || state.updateResult is UpdateCheckResult.Error) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            val report = AppErrorLog.formatAll("v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                            @Suppress("DEPRECATION")
                            clipboard.setText(AnnotatedString(report))
                        }) {
                            Text(stringResource(R.string.settings_copy_error_log))
                        }
                        OutlinedButton(onClick = {
                            exportErrorLogLauncher.launch("yourspec-error-log.txt")
                        }) {
                            Text(stringResource(R.string.settings_export_error_log))
                        }
                    }
                }
            }
        }
    }
}
