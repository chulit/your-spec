package dev.kholid.deviceinfo.ui.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.SectionTitle
import dev.kholid.deviceinfo.ui.components.UnavailableStateBox
import dev.kholid.deviceinfo.ui.components.formatBytes

@Composable
fun TaskManagerRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: TaskManagerViewModel = viewModel(factory = TaskManagerViewModel.factory(repository))
    val state by vm.uiState.collectAsStateWithLifecycle()
    LifecycleStartStop(onStart = vm::start, onStop = vm::stop)

    DetailScaffold(title = stringResource(R.string.tool_tasks_title), onBack = onBack, modifier = modifier) { pad ->
        val contentMod = Modifier.padding(pad)
        when (val s = state) {
            TaskManagerUiState.Loading -> LoadingStateBox(contentMod)
            is TaskManagerUiState.Unavailable -> UnavailableStateBox(s.status, contentMod)
            is TaskManagerUiState.Content -> Column(
                modifier = contentMod
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (s.snapshot.limitedWithoutPrivilege) {
                    PrivilegeNoticeCard(stringResource(R.string.privilege_limited_tasks_notice))
                }
                SectionTitle(stringResource(R.string.tasks_processes_title))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (s.snapshot.processes.isEmpty()) {
                            Text(stringResource(R.string.status_unavailable), style = MaterialTheme.typography.bodyMedium)
                        } else {
                            s.snapshot.processes.forEach { proc ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${proc.name} (${proc.pid})", style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            proc.importance,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(formatBytes(proc.rssBytes), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                SectionTitle(stringResource(R.string.tasks_services_title))
                val services = s.snapshot.services.value
                if (services == null) {
                    if (s.snapshot.services.status == DataStatus.PrivilegeRequired) {
                        PrivilegeNoticeCard(stringResource(R.string.privilege_required_guide))
                    } else {
                        Text(stringResource(R.string.status_unavailable))
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            services.forEach { svc ->
                                Text("${svc.packageName}${svc.className}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WakelocksRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: WakelocksViewModel = viewModel(factory = WakelocksViewModel.factory(repository))
    val state by vm.uiState.collectAsStateWithLifecycle()
    LifecycleStartStop(onStart = vm::start, onStop = vm::stop)

    DetailScaffold(title = stringResource(R.string.tool_wakelocks_title), onBack = onBack, modifier = modifier) { pad ->
        val contentMod = Modifier.padding(pad)
        when (val s = state) {
            WakelocksUiState.Loading -> LoadingStateBox(contentMod)
            is WakelocksUiState.Unavailable -> UnavailableStateBox(s.status, contentMod)
            is WakelocksUiState.Content -> Column(
                modifier = contentMod
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionTitle(stringResource(R.string.wakelocks_section_title))
                val wakelocks = s.snapshot.wakelocks.value
                if (wakelocks == null) {
                    PrivilegeNoticeCard(stringResource(R.string.privilege_required_guide))
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (wakelocks.isEmpty()) {
                                Text(stringResource(R.string.wakelocks_empty), style = MaterialTheme.typography.bodyMedium)
                            } else {
                                wakelocks.forEach { wl ->
                                    Text("${wl.tag} · ${wl.type}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

                SectionTitle(stringResource(R.string.alarms_section_title))
                val alarms = s.snapshot.alarms.value
                if (alarms == null) {
                    PrivilegeNoticeCard(stringResource(R.string.privilege_required_guide))
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (alarms.isEmpty()) {
                                Text(stringResource(R.string.alarms_empty), style = MaterialTheme.typography.bodyMedium)
                            } else {
                                alarms.forEach { alarm ->
                                    Text("${alarm.packageName} · ${alarm.type}", style = MaterialTheme.typography.bodySmall)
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
private fun PrivilegeNoticeCard(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(16.dp),
        )
    }
}
