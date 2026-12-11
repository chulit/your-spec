package dev.kholid.deviceinfo.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import dev.kholid.deviceinfo.R

enum class TopLevelDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    DASHBOARD("dashboard", R.string.tab_dashboard, Icons.Filled.Home),
    HARDWARE("hardware", R.string.tab_hardware, Icons.Filled.Info),
    TOOLS("tools", R.string.tab_tools, Icons.Filled.Build),
    BENCHMARK("benchmark", R.string.tab_benchmark, Icons.Filled.PlayArrow),
    SETTINGS("settings", R.string.tab_settings, Icons.Filled.Settings),
}
