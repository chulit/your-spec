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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.DataStatus
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LabelValueGrid
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.MonoBox
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.SpecChip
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
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (s.snapshot.limitedWithoutPrivilege) {
                    PrivilegeNoticeCard(stringResource(R.string.privilege_limited_tasks_notice))
                }
                SectionCard(
                    title = stringResource(R.string.tasks_processes_title),
                    trailing = { SpecChip(label = s.snapshot.processes.size.toString()) },
                ) {
                    if (s.snapshot.processes.isEmpty()) {
                        Text(
                            stringResource(R.string.status_unavailable),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            s.snapshot.processes.forEach { proc ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            "${proc.name} (${proc.pid})",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            proc.importance,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        formatBytes(proc.rssBytes),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }

                val services = s.snapshot.services.value
                if (services == null) {
                    SectionCard(title = stringResource(R.string.tasks_services_title)) {
                        if (s.snapshot.services.status == DataStatus.PrivilegeRequired) {
                            Text(
                                stringResource(R.string.privilege_required_guide),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            Text(
                                stringResource(R.string.status_unavailable),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    SectionCard(
                        title = stringResource(R.string.tasks_services_title),
                        trailing = { SpecChip(label = services.size.toString()) },
                    ) {
                        if (services.isEmpty()) {
                            Text(
                                stringResource(R.string.status_unavailable),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            MonoBox(
                                text = services.joinToString(separator = "\n") { svc ->
                                    "${svc.packageName}${svc.className}"
                                },
                            )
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
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val wakelocks = s.snapshot.wakelocks.value
                if (wakelocks == null) {
                    SectionCard(title = stringResource(R.string.wakelocks_section_title)) {
                        Text(
                            stringResource(R.string.privilege_required_guide),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    SectionCard(
                        title = stringResource(R.string.wakelocks_section_title),
                        trailing = { SpecChip(label = wakelocks.size.toString()) },
                    ) {
                        if (wakelocks.isEmpty()) {
                            Text(
                                stringResource(R.string.wakelocks_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            LabelValueGrid(
                                items = wakelocks.map { wl -> wl.type to wl.tag },
                            )
                        }
                    }
                }

                val alarms = s.snapshot.alarms.value
                if (alarms == null) {
                    SectionCard(title = stringResource(R.string.alarms_section_title)) {
                        Text(
                            stringResource(R.string.privilege_required_guide),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    SectionCard(
                        title = stringResource(R.string.alarms_section_title),
                        trailing = { SpecChip(label = alarms.size.toString()) },
                    ) {
                        if (alarms.isEmpty()) {
                            Text(
                                stringResource(R.string.alarms_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            LabelValueGrid(
                                items = alarms.map { alarm -> alarm.type to alarm.packageName },
                            )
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
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
        )
    }
}
