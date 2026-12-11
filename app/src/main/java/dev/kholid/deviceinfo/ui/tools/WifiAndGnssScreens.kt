package dev.kholid.deviceinfo.ui.tools

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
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
import dev.kholid.deviceinfo.domain.model.Metric
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.MetricRow
import dev.kholid.deviceinfo.ui.components.SectionTitle
import dev.kholid.deviceinfo.ui.components.UnavailableStateBox
import java.util.Locale

@Composable
fun WifiScannerRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: WifiScannerViewModel = viewModel(factory = WifiScannerViewModel.factory(repository))
    val state by vm.uiState.collectAsStateWithLifecycle()
    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> if (granted) vm.scan() }
    LifecycleStartStop(onStart = vm::start, onStop = vm::stop)

    DetailScaffold(title = stringResource(R.string.tool_wifi_title), onBack = onBack, modifier = modifier) { pad ->
        val contentMod = Modifier.padding(pad)
        when (val s = state) {
            WifiScannerUiState.Loading -> LoadingStateBox(contentMod)
            is WifiScannerUiState.Unavailable -> LocationPermissionUnavailable(
                status = s.status,
                onRequest = { permLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
                modifier = contentMod,
            )
            is WifiScannerUiState.Content -> Column(
                modifier = contentMod.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(onClick = vm::scan) {
                    Text(stringResource(R.string.wifi_scan_now))
                }
                if (s.networks.isEmpty()) {
                    Text(stringResource(R.string.wifi_scan_empty), style = MaterialTheme.typography.bodyMedium)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(s.networks, key = { "${it.bssid}_${it.frequencyMhz}" }) { net ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(net.ssid, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${net.band.label} · Ch ${net.channel} · ${net.security}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        "${net.rssiDbm} dBm",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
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
fun GpsStatusRoute(
    repository: DeviceRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: GpsStatusViewModel = viewModel(factory = GpsStatusViewModel.factory(repository))
    val state by vm.uiState.collectAsStateWithLifecycle()
    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> if (granted) vm.refresh() }
    LifecycleStartStop(onStart = vm::start, onStop = vm::stop)

    DetailScaffold(title = stringResource(R.string.tool_gps_title), onBack = onBack, modifier = modifier) { pad ->
        val contentMod = Modifier.padding(pad)
        when (val s = state) {
            GpsStatusUiState.Loading -> LoadingStateBox(contentMod)
            is GpsStatusUiState.Unavailable -> LocationPermissionUnavailable(
                status = s.status,
                onRequest = { permLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
                modifier = contentMod,
            )
            is GpsStatusUiState.Content -> Column(
                modifier = contentMod.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionTitle(stringResource(R.string.gps_summary_title))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                        MetricRow(
                            stringResource(R.string.gps_satellites),
                            Metric.available("${s.info.satellitesUsed} / ${s.info.satellitesVisible}"),
                        )
                        MetricRow(
                            stringResource(R.string.gps_accuracy),
                            s.info.accuracyMeters.map { String.format(Locale.US, "%.1f m", it) },
                        )
                        MetricRow(
                            stringResource(R.string.gps_ttff),
                            s.info.ttffSeconds.map { String.format(Locale.US, "%.1f dtk", it) },
                        )
                    }
                }
                SectionTitle(stringResource(R.string.gps_list_title))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(s.info.satellites, key = { "${it.constellation}_${it.svid}" }) { sat ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("${sat.constellation} #${sat.svid}", style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    String.format(Locale.US, "%.1f dB-Hz", sat.cn0DbHz),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (sat.usedInFix) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationPermissionUnavailable(
    status: DataStatus,
    onRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (status == DataStatus.PermissionRequired) {
        Column(
            modifier = modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.location_permission_guide), style = MaterialTheme.typography.bodyLarge)
            Button(onClick = onRequest) {
                Text(stringResource(R.string.connectivity_grant_permission))
            }
        }
    } else {
        UnavailableStateBox(status, modifier)
    }
}
