package dev.kholid.deviceinfo.ui.tools

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.ExportFormat
import dev.kholid.deviceinfo.domain.model.LogLevel
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.CheckRow
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LabelValueGrid
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.MonoBox
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.SpecChip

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
            modifier = Modifier.padding(pad).fillMaxSize().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionCard(
                title = stringResource(R.string.tool_logcat_title),
                trailing = { SpecChip(label = state.entries.size.toString()) },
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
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
            }
            if (state.loading) {
                LoadingStateBox()
            } else if (state.entries.isEmpty()) {
                SectionCard(title = null) {
                    Text(
                        stringResource(R.string.logcat_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.entries) { entry ->
                        SectionCard(title = null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "${entry.timestamp} [${entry.level.code}] ${entry.tag}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (entry.level.ordinal >= LogLevel.ERROR.ordinal) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                SpecChip(label = entry.level.code)
                            }
                            Text(
                                entry.message,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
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
                modifier = contentMod.fillMaxSize().padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (selected != null) {
                    SectionCard(
                        title = selected.appName,
                        trailing = { SpecChip(label = "v${selected.versionName ?: "—"}") },
                    ) {
                        MonoBox(text = selected.packageName)
                        LabelValueGrid(
                            items = listOf(
                                "Activities" to selected.activities.size.toString(),
                                "Services" to selected.services.size.toString(),
                                "Receivers" to selected.receivers.size.toString(),
                                "Izin" to selected.permissions.size.toString(),
                            ),
                        )
                    }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.manifests, key = { it.packageName }) { app ->
                        SectionCard(
                            title = null,
                            onClick = { vm.selectPackage(app.packageName) },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = app.appName.firstOrNull()?.uppercase() ?: "—",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        app.appName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        app.packageName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (app.packageName == state.selectedPackage) {
                                    SpecChip(label = "Dipilih")
                                }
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
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionCard(
                title = stringResource(R.string.tool_export_title),
                trailing = { SpecChip(label = state.format.name) },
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
                    CheckRow(
                        label = stringResource(R.string.export_saved_notice),
                        supported = true,
                    )
                }
            }
            state.document?.let { doc ->
                SectionCard(title = doc.fileName) {
                    MonoBox(text = doc.content)
                }
            }
        }
    }
}
