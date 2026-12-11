package dev.kholid.deviceinfo.ui.tools

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.ExportFormat
import dev.kholid.deviceinfo.domain.model.LogLevel
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox

@Composable
fun LogcatRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: LogcatViewModel = viewModel(factory = LogcatViewModel.factory(repository))
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.refresh() }

    DetailScaffold(title = stringResource(R.string.tool_logcat_title), onBack = onBack, modifier = modifier) { pad ->
        Column(
            modifier = Modifier.padding(pad).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LogLevel.entries.forEach { level ->
                    FilterChip(
                        selected = state.filter.minLevel == level,
                        onClick = { vm.setLevel(level) },
                        label = { Text(level.code) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = state.filter.tagQuery,
                    onValueChange = vm::setTagQuery,
                    label = { Text(stringResource(R.string.logcat_tag_filter)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = vm::refresh) {
                    Text(stringResource(R.string.action_refresh))
                }
            }
            if (state.loading) {
                LoadingStateBox()
            } else if (state.entries.isEmpty()) {
                Text(stringResource(R.string.logcat_empty), style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(state.entries) { entry ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    "${entry.timestamp} [${entry.level.code}] ${entry.tag}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (entry.level.ordinal >= LogLevel.ERROR.ordinal) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                )
                                Text(entry.message, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ManifestExplorerRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: ManifestExplorerViewModel = viewModel(factory = ManifestExplorerViewModel.factory(repository))
    val state by vm.state.collectAsStateWithLifecycle()
    LifecycleStartStop(onStart = vm::start, onStop = vm::stop)

    DetailScaffold(title = stringResource(R.string.tool_manifest_title), onBack = onBack, modifier = modifier) { pad ->
        val contentMod = Modifier.padding(pad)
        if (state.loading) {
            LoadingStateBox(contentMod)
        } else {
            val selected = state.manifests.firstOrNull { it.packageName == state.selectedPackage }
            Column(
                modifier = contentMod.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (selected != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(selected.appName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${selected.packageName} (v${selected.versionName ?: "-"})",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                "Activities: ${selected.activities.size} · Services: ${selected.services.size} · Receivers: ${selected.receivers.size} · Izin: ${selected.permissions.size}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.manifests, key = { it.packageName }) { app ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { vm.selectPackage(app.packageName) },
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(app.appName, style = MaterialTheme.typography.titleSmall)
                                Text(app.packageName, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExportDataRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: ExportViewModel = viewModel(factory = ExportViewModel.factory(repository))
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(Unit) { vm.generatePreview() }

    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(state.format.mimeType),
    ) { uri ->
        val doc = state.document ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(doc.content.toByteArray(Charsets.UTF_8))
                }
                vm.markSaved()
            }
        }
    }

    DetailScaffold(title = stringResource(R.string.tool_export_title), onBack = onBack, modifier = modifier) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val formats = ExportFormat.entries
                formats.forEachIndexed { idx, fmt ->
                    SegmentedButton(
                        selected = state.format == fmt,
                        onClick = { vm.selectFormat(fmt) },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = formats.size),
                    ) {
                        Text(fmt.name)
                    }
                }
            }
            Button(
                onClick = {
                    val name = state.document?.fileName ?: "deviceinfo_snapshot.${state.format.extension}"
                    saveLauncher.launch(name)
                },
                enabled = state.document != null,
            ) {
                Text(stringResource(R.string.export_save_button))
            }
            if (state.savedNotice) {
                Text(
                    text = stringResource(R.string.export_saved_notice),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            state.document?.let { doc ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Text(
                        text = doc.content,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
    }
}
