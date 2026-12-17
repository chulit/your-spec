package dev.kholid.deviceinfo.ui.tools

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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.NetworkProbeType
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LabelValueGrid
import dev.kholid.deviceinfo.ui.components.MonoBox
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.SpecChip

@Composable
fun NetworkMapperRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: NetworkMapperViewModel = viewModel(factory = NetworkMapperViewModel.factory(repository))
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.startScan() }

    DetailScaffold(title = stringResource(R.string.tool_lan_title), onBack = onBack, modifier = modifier) { pad ->
        Column(
            modifier = Modifier.padding(pad).fillMaxSize().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionCard(
                title = stringResource(R.string.tool_lan_title),
                trailing = { SpecChip(label = "${state.devices.size} perangkat") },
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(onClick = vm::startScan, enabled = !state.scanning) {
                        Text(stringResource(R.string.lan_scan_start))
                    }
                    if (state.scanning) {
                        OutlinedButton(onClick = vm::cancelScan) {
                            Text(stringResource(R.string.action_cancel))
                        }
                    }
                }
                if (state.scanning) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                state.error?.let { err ->
                    Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.devices, key = { it.ip }) { dev ->
                    SectionCard(title = null) {
                        Text(
                            dev.hostname ?: dev.ip,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        LabelValueGrid(
                            items = listOf(
                                "IP" to dev.ip,
                                "MAC" to dev.mac,
                                "Vendor" to dev.vendor,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NetworkUtilitiesRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: NetworkUtilitiesViewModel = viewModel(factory = NetworkUtilitiesViewModel.factory(repository))
    val state by vm.state.collectAsStateWithLifecycle()

    DetailScaffold(title = stringResource(R.string.tool_netutils_title), onBack = onBack, modifier = modifier) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionCard(title = stringResource(R.string.tool_netutils_title)) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NetworkProbeType.entries.forEach { type ->
                        FilterChip(
                            selected = state.selectedType == type,
                            onClick = { vm.selectType(type) },
                            label = { Text(type.name.replace('_', ' ')) },
                        )
                    }
                }

                OutlinedTextField(
                    value = state.host,
                    onValueChange = vm::updateHost,
                    label = { Text(stringResource(R.string.netutils_host_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (state.selectedType == NetworkProbeType.TCP_PORT) {
                    OutlinedTextField(
                        value = state.port,
                        onValueChange = vm::updatePort,
                        label = { Text(stringResource(R.string.netutils_port_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(onClick = vm::runProbe, enabled = !state.running) {
                        Text(stringResource(R.string.netutils_run))
                    }
                    if (state.running) {
                        OutlinedButton(onClick = vm::cancelProbe) {
                            Text(stringResource(R.string.action_cancel))
                        }
                    }
                }

                if (state.running) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }

            state.result?.let { res ->
                SectionCard(
                    title = stringResource(R.string.tool_netutils_title),
                    trailing = {
                        SpecChip(label = state.selectedType.name.replace('_', ' '))
                    },
                ) {
                    if (res.success) {
                        MonoBox(text = res.output)
                    } else {
                        Text(
                            text = res.output,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                            ),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}
