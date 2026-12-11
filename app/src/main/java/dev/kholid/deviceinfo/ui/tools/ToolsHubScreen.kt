package dev.kholid.deviceinfo.ui.tools

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import dev.kholid.deviceinfo.ui.components.MenuEntryCard

enum class ToolEntry(
    val route: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val subtitleRes: Int,
) {
    TASK_MANAGER("tools/tasks", R.string.tool_tasks_title, R.string.tool_tasks_subtitle),
    WAKELOCKS("tools/wakelocks", R.string.tool_wakelocks_title, R.string.tool_wakelocks_subtitle),
    SCREEN_TIME("tools/screentime", R.string.tool_screentime_title, R.string.tool_screentime_subtitle),
    NETWORK_USAGE("tools/netusage", R.string.tool_netusage_title, R.string.tool_netusage_subtitle),
    PERMISSIONS_EXPLORER("tools/permissions", R.string.tool_permissions_title, R.string.tool_permissions_subtitle),
    NETWORK_MAPPER("tools/lan", R.string.tool_lan_title, R.string.tool_lan_subtitle),
    NETWORK_UTILITIES("tools/netutils", R.string.tool_netutils_title, R.string.tool_netutils_subtitle),
    WIFI_SCANNER("tools/wifi", R.string.tool_wifi_title, R.string.tool_wifi_subtitle),
    GPS_STATUS("tools/gps", R.string.tool_gps_title, R.string.tool_gps_subtitle),
    LOGCAT("tools/logcat", R.string.tool_logcat_title, R.string.tool_logcat_subtitle),
    MANIFEST_EXPLORER("tools/manifest", R.string.tool_manifest_title, R.string.tool_manifest_subtitle),
    EXPORT_DATA("tools/export", R.string.tool_export_title, R.string.tool_export_subtitle),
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
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.tools_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        tools.forEach { tool ->
            MenuEntryCard(
                title = stringResource(tool.titleRes),
                subtitle = stringResource(tool.subtitleRes),
                onClick = { onOpenTool(tool.route) },
            )
        }
    }
}
