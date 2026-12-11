package dev.kholid.deviceinfo.ui.tools

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.ui.components.CompactTileCard
import dev.kholid.deviceinfo.ui.components.SectionTitle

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
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.tools_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        ToolGroup.entries.forEach { group ->
            val items = grouped[group].orEmpty()
            if (items.isNotEmpty()) {
                SectionTitle(stringResource(group.titleRes))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items.chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            row.forEach { tool ->
                                CompactTileCard(
                                    badge = tool.badge,
                                    title = stringResource(tool.titleRes),
                                    subtitle = stringResource(tool.subtitleRes),
                                    onClick = { onOpenTool(tool.route) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (row.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
