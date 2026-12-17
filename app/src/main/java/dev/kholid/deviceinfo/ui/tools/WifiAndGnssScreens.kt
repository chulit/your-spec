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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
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
import dev.kholid.deviceinfo.ui.components.BigValue
import dev.kholid.deviceinfo.ui.components.CheckRow
import dev.kholid.deviceinfo.ui.components.DetailScaffold
import dev.kholid.deviceinfo.ui.components.LabelValue
import dev.kholid.deviceinfo.ui.components.LabelValueGrid
import dev.kholid.deviceinfo.ui.components.LifecycleStartStop
import dev.kholid.deviceinfo.ui.components.LoadingStateBox
import dev.kholid.deviceinfo.ui.components.PercentBar
import dev.kholid.deviceinfo.ui.components.SectionCard
import dev.kholid.deviceinfo.ui.components.SpecChip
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
                modifier = contentMod.fillMaxSize().padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SectionCard(
                    title = stringResource(R.string.tool_wifi_title),
                    trailing = { SpecChip(label = "${s.networks.size} jaringan") },
                ) {
                    Button(onClick = vm::scan) {
                        Text(stringResource(R.string.wifi_scan_now))
                    }
                }
                if (s.networks.isEmpty()) {
                    SectionCard(title = null) {
                        Text(
                            stringResource(R.string.wifi_scan_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(s.networks, key = { "${it.bssid}_${it.frequencyMhz}" }) { net ->
                            SectionCard(title = null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        net.ssid.ifBlank { "—" },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    SpecChip(label = net.band.label)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        "${net.rssiDbm} dBm",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        "Ch ${net.channel} · ${net.security}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                // Bar kekuatan sinyal dari RSSI nyata (-100..-30 dBm).
                                PercentBar(
                                    percent = ((net.rssiDbm + 100) * 100f / 70f)
                                        .coerceIn(0f, 100f),
                                )
                                LabelValueGrid(
                                    items = listOf(
                                        "BSSID" to net.bssid,
                                        stringResource(R.string.connectivity_wifi_freq) to
                                            "${net.frequencyMhz} MHz",
                                    ),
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
                modifier = contentMod
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SectionCard(title = stringResource(R.string.gps_summary_title)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        BigValue(text = "${s.info.satellitesUsed} / ${s.info.satellitesVisible}")
                        LabelValue(
                            label = stringResource(R.string.gps_satellites),
                            value = "${s.info.satellitesUsed} / ${s.info.satellitesVisible}",
                        )
                    }
                    LabelValueGrid(
                        items = listOf(
                            stringResource(R.string.gps_accuracy) to
                                s.info.accuracyMeters.value?.let {
                                    String.format(Locale.US, "%.1f m", it)
                                },
                            stringResource(R.string.gps_ttff) to
                                s.info.ttffSeconds.value?.let {
                                    String.format(Locale.US, "%.1f dtk", it)
                                },
                        ),
                    )
                }
                SectionCard(
                    title = stringResource(R.string.gps_list_title),
                    trailing = { SpecChip(label = s.info.satellites.size.toString()) },
                ) {
                    if (s.info.satellites.isEmpty()) {
                        Text(
                            stringResource(R.string.status_unavailable),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            s.info.satellites.forEach { sat ->
                                CheckRow(
                                    label = "${sat.constellation} #${sat.svid} · " +
                                        String.format(Locale.US, "%.1f dB-Hz", sat.cn0DbHz),
                                    supported = sat.usedInFix,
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
            modifier = modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionCard(title = null) {
                Text(
                    stringResource(R.string.location_permission_guide),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Button(onClick = onRequest) {
                    Text(stringResource(R.string.connectivity_grant_permission))
                }
            }
        }
    } else {
        UnavailableStateBox(status, modifier)
    }
}
