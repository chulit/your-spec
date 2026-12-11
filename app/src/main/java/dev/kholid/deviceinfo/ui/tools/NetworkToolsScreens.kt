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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.domain.model.NetworkProbeType
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.DetailScaffold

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
            modifier = Modifier.padding(pad).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.devices, key = { it.ip }) { dev ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(dev.hostname ?: dev.ip, style = MaterialTheme.typography.titleSmall)
                            Text("IP: ${dev.ip}", style = MaterialTheme.typography.bodySmall)
                            dev.mac?.let { Text("MAC: $it", style = MaterialTheme.typography.bodySmall) }
                            dev.vendor?.let {
                                Text("Vendor: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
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
            modifier = Modifier.padding(pad).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

            state.result?.let { res ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Text(
                        text = res.output,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (res.success) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
    }
}
