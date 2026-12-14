package dev.kholid.deviceinfo.ui.tools

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.ui.components.SectionTitle
import dev.kholid.deviceinfo.ui.components.ShortcutTile

enum class ToolGroup(@param:StringRes val titleRes: Int) {
    SYSTEM(R.string.tools_group_system),
    NETWORK(R.string.tools_group_network),
    DIAGNOSTICS(R.string.tools_group_diagnostics),
}

enum class ToolEntry(
    val route: String,
    val badge: String,
    val group: ToolGroup,
    @param:StringRes val titleRes: Int,
    @param:StringRes val subtitleRes: Int,
) {
    TASK_MANAGER("tools/tasks", "PROC", ToolGroup.SYSTEM, R.string.tool_tasks_title, R.string.tool_tasks_subtitle),
    WAKELOCKS("tools/wakelocks", "WAKE", ToolGroup.SYSTEM, R.string.tool_wakelocks_title, R.string.tool_wakelocks_subtitle),
    SCREEN_TIME("tools/screentime", "TIME", ToolGroup.SYSTEM, R.string.tool_screentime_title, R.string.tool_screentime_subtitle),
    NETWORK_USAGE("tools/netusage", "DATA", ToolGroup.SYSTEM, R.string.tool_netusage_title, R.string.tool_netusage_subtitle),
    NETWORK_MAPPER("tools/lan", "LAN", ToolGroup.NETWORK, R.string.tool_lan_title, R.string.tool_lan_subtitle),
    NETWORK_UTILITIES("tools/netutils", "PING", ToolGroup.NETWORK, R.string.tool_netutils_title, R.string.tool_netutils_subtitle),
    WIFI_SCANNER("tools/wifi", "WIFI", ToolGroup.NETWORK, R.string.tool_wifi_title, R.string.tool_wifi_subtitle),
    GPS_STATUS("tools/gps", "GNSS", ToolGroup.NETWORK, R.string.tool_gps_title, R.string.tool_gps_subtitle),
    PERMISSIONS_EXPLORER("tools/permissions", "PERM", ToolGroup.DIAGNOSTICS, R.string.tool_permissions_title, R.string.tool_permissions_subtitle),
    LOGCAT("tools/logcat", "LOG", ToolGroup.DIAGNOSTICS, R.string.tool_logcat_title, R.string.tool_logcat_subtitle),
    MANIFEST_EXPLORER("tools/manifest", "PKG", ToolGroup.DIAGNOSTICS, R.string.tool_manifest_title, R.string.tool_manifest_subtitle),
    EXPORT_DATA("tools/export", "EXP", ToolGroup.DIAGNOSTICS, R.string.tool_export_title, R.string.tool_export_subtitle),
}

/** Ikon pintasan per alat; hanya ikon material-icons-core yang sudah terpasang. */
private val ToolEntry.icon: ImageVector
    get() = when (this) {
        ToolEntry.TASK_MANAGER -> Icons.Filled.List
        ToolEntry.WAKELOCKS -> Icons.Filled.Notifications
        ToolEntry.SCREEN_TIME -> Icons.Filled.DateRange
        ToolEntry.NETWORK_USAGE -> Icons.Filled.Refresh
        ToolEntry.NETWORK_MAPPER -> Icons.Filled.Place
        ToolEntry.NETWORK_UTILITIES -> Icons.Filled.Build
        ToolEntry.WIFI_SCANNER -> Icons.Filled.Search
        ToolEntry.GPS_STATUS -> Icons.Filled.LocationOn
        ToolEntry.PERMISSIONS_EXPLORER -> Icons.Filled.Lock
        ToolEntry.LOGCAT -> Icons.Filled.Info
        ToolEntry.MANIFEST_EXPLORER -> Icons.Filled.Star
        ToolEntry.EXPORT_DATA -> Icons.Filled.Share
    }

@Composable
fun ToolsRoute(
    onOpenTool: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    ToolsHubScreen(
        tools = ToolEntry.entries,
        onOpenTool = onOpenTool,
        modifier = modifier,
    )
}

@Composable
fun ToolsHubScreen(
    tools: List<ToolEntry>,
    onOpenTool: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val grouped = tools.groupBy { it.group }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.tools_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
        )
        ToolGroup.entries.forEach { group ->
            val items = grouped[group].orEmpty()
            if (items.isNotEmpty()) {
                // Judul grup hijau + grid pintasan 3 kolom langsung di latar,
                // sama seperti grid pintasan dashboard fase 1.
                SectionTitle(
                    stringResource(group.titleRes),
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items.chunked(3).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            row.forEach { tool ->
                                ShortcutTile(
                                    icon = tool.icon,
                                    label = stringResource(tool.titleRes),
                                    onClick = { onOpenTool(tool.route) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(3 - row.size) {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
