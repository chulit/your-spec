package dev.kholid.deviceinfo.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.kholid.deviceinfo.R
import dev.kholid.deviceinfo.data.local.AppPreferencesStore
import dev.kholid.deviceinfo.data.local.InMemoryAppPreferencesStore
import dev.kholid.deviceinfo.data.update.AppUpdater
import dev.kholid.deviceinfo.domain.repository.DeviceRepository
import dev.kholid.deviceinfo.ui.benchmark.BenchmarkRoute
import dev.kholid.deviceinfo.ui.components.AppMotion
import dev.kholid.deviceinfo.ui.components.rememberReducedMotion
import dev.kholid.deviceinfo.ui.dashboard.DashboardRoute
import dev.kholid.deviceinfo.ui.settings.SettingsRoute
import dev.kholid.deviceinfo.ui.hardware.BatteryRoute
import dev.kholid.deviceinfo.ui.hardware.CameraRoute
import dev.kholid.deviceinfo.ui.hardware.ConnectivityRoute
import dev.kholid.deviceinfo.ui.hardware.CpuRoute
import dev.kholid.deviceinfo.ui.hardware.DisplayRoute
import dev.kholid.deviceinfo.ui.hardware.GpuRoute
import dev.kholid.deviceinfo.ui.hardware.HardwareRoute
import dev.kholid.deviceinfo.ui.hardware.MemoryRoute
import dev.kholid.deviceinfo.ui.hardware.SensorsRoute
import dev.kholid.deviceinfo.ui.hardware.StorageRoute
import dev.kholid.deviceinfo.ui.hardware.ThermalRoute
import dev.kholid.deviceinfo.ui.navigation.TopLevelDestination
import dev.kholid.deviceinfo.ui.tools.ExportDataRoute
import dev.kholid.deviceinfo.ui.tools.GpsStatusRoute
import dev.kholid.deviceinfo.ui.tools.LogcatRoute
import dev.kholid.deviceinfo.ui.tools.ManifestExplorerRoute
import dev.kholid.deviceinfo.ui.tools.NetworkMapperRoute
import dev.kholid.deviceinfo.ui.tools.NetworkUsageRoute
import dev.kholid.deviceinfo.ui.tools.NetworkUtilitiesRoute
import dev.kholid.deviceinfo.ui.tools.PermissionsExplorerRoute
import dev.kholid.deviceinfo.ui.tools.ScreenTimeRoute
import dev.kholid.deviceinfo.ui.tools.TaskManagerRoute
import dev.kholid.deviceinfo.ui.tools.ToolEntry
import dev.kholid.deviceinfo.ui.tools.ToolsRoute
import dev.kholid.deviceinfo.ui.tools.WakelocksRoute
import dev.kholid.deviceinfo.ui.tools.WifiScannerRoute

@Composable
fun MainScreen(
    repository: DeviceRepository,
    modifier: Modifier = Modifier,
    preferencesStore: AppPreferencesStore = InMemoryAppPreferencesStore(),
    appUpdater: AppUpdater? = null,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val reducedMotion = rememberReducedMotion()

    val tabs = listOf(
        TopTab(TopLevelDestination.DASHBOARD.route, R.string.tab_dashboard),
        TopTab(TopLevelDestination.HARDWARE.route, R.string.tab_hardware),
        TopTab("hardware/battery", R.string.battery_title),
        TopTab("hardware/connectivity", R.string.tab_network),
        TopTab("hardware/camera", R.string.camera_title),
        TopTab("hardware/sensors", R.string.sensors_title),
        TopTab(TopLevelDestination.TOOLS.route, R.string.tab_tools),
        TopTab(TopLevelDestination.BENCHMARK.route, R.string.tab_benchmark),
        TopTab(TopLevelDestination.SETTINGS.route, R.string.tab_settings),
    )
    val selectedTabRoute = when {
        currentRoute == null -> TopLevelDestination.DASHBOARD.route
        tabs.any { it.route == currentRoute } -> currentRoute
        currentRoute.startsWith("hardware/") -> TopLevelDestination.HARDWARE.route
        currentRoute.startsWith("tools/") -> TopLevelDestination.TOOLS.route
        else -> currentRoute
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding(),
            ) {
                if (currentRoute == TopLevelDestination.DASHBOARD.route) Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.tertiary,
                                    ),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                    )
                    IconButton(
                        onClick = {
                            navController.navigate(TopLevelDestination.SETTINGS.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.tab_settings),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    tabs.forEach { tab ->
                        val selected = tab.route == selectedTabRoute
                        val pillColor by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            animationSpec = spring(stiffness = 300f),
                            label = "tabPill",
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(pillColor)
                                .border(
                                    1.dp,
                                    if (selected) {
                                        Color.Transparent
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                    RoundedCornerShape(50),
                                )
                                .clickable {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                        ) {
                            Text(
                                text = stringResource(tab.labelRes),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        val glow = MaterialTheme.colorScheme.primary
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.radialGradient(
                        colors = listOf(glow.copy(alpha = 0.14f), Color.Transparent),
                        radius = 900f,
                    ),
                ),
        ) {
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.DASHBOARD.route,
            modifier = Modifier.fillMaxSize(),
            enterTransition = {
                val target = targetState.destination.route.orEmpty()
                if (target.startsWith("hardware/") || target.startsWith("tools/")) {
                    AppMotion.detailEnter(reducedMotion)
                } else {
                    AppMotion.topLevelEnter(reducedMotion)
                }
            },
            exitTransition = {
                val target = targetState.destination.route.orEmpty()
                if (target.startsWith("hardware/") || target.startsWith("tools/")) {
                    AppMotion.detailExit(reducedMotion)
                } else {
                    AppMotion.topLevelExit(reducedMotion)
                }
            },
            popEnterTransition = {
                val initial = initialState.destination.route.orEmpty()
                if (initial.startsWith("hardware/") || initial.startsWith("tools/")) {
                    AppMotion.detailPopEnter(reducedMotion)
                } else {
                    AppMotion.topLevelEnter(reducedMotion)
                }
            },
            popExitTransition = {
                val initial = initialState.destination.route.orEmpty()
                if (initial.startsWith("hardware/") || initial.startsWith("tools/")) {
                    AppMotion.detailPopExit(reducedMotion)
                } else {
                    AppMotion.topLevelExit(reducedMotion)
                }
            },
        ) {
            composable(TopLevelDestination.DASHBOARD.route) {
                DashboardRoute(
                    repository = repository,
                    onOpen = { route -> navController.navigate(route) },
                )
            }
            composable(TopLevelDestination.HARDWARE.route) {
                HardwareRoute(
                    onCpuClick = { navController.navigate("hardware/cpu") },
                    onGpuClick = { navController.navigate("hardware/gpu") },
                    onMemoryClick = { navController.navigate("hardware/memory") },
                    onStorageClick = { navController.navigate("hardware/storage") },
                    onDisplayClick = { navController.navigate("hardware/display") },
                    onBatteryClick = { navController.navigate("hardware/battery") },
                    onThermalClick = { navController.navigate("hardware/thermal") },
                    onSensorsClick = { navController.navigate("hardware/sensors") },
                    onCameraClick = { navController.navigate("hardware/camera") },
                    onConnectivityClick = { navController.navigate("hardware/connectivity") },
                )
            }
            composable("hardware/cpu") {
                CpuRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("hardware/gpu") {
                GpuRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("hardware/memory") {
                MemoryRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("hardware/storage") {
                StorageRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("hardware/display") {
                DisplayRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("hardware/battery") {
                BatteryRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("hardware/thermal") {
                ThermalRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("hardware/sensors") {
                SensorsRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("hardware/camera") {
                CameraRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("hardware/connectivity") {
                ConnectivityRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(TopLevelDestination.TOOLS.route) {
                ToolsRoute(
                    onOpenTool = { route -> navController.navigate(route) },
                )
            }
            composable(ToolEntry.TASK_MANAGER.route) {
                TaskManagerRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(ToolEntry.WAKELOCKS.route) {
                WakelocksRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(ToolEntry.NETWORK_MAPPER.route) {
                NetworkMapperRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(ToolEntry.NETWORK_UTILITIES.route) {
                NetworkUtilitiesRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(ToolEntry.WIFI_SCANNER.route) {
                WifiScannerRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(ToolEntry.GPS_STATUS.route) {
                GpsStatusRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(ToolEntry.PERMISSIONS_EXPLORER.route) {
                PermissionsExplorerRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(ToolEntry.SCREEN_TIME.route) {
                ScreenTimeRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(ToolEntry.NETWORK_USAGE.route) {
                NetworkUsageRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(ToolEntry.LOGCAT.route) {
                LogcatRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(ToolEntry.MANIFEST_EXPLORER.route) {
                ManifestExplorerRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(ToolEntry.EXPORT_DATA.route) {
                ExportDataRoute(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(TopLevelDestination.BENCHMARK.route) {
                BenchmarkRoute(repository = repository)
            }
            composable(TopLevelDestination.SETTINGS.route) {
                SettingsRoute(
                    preferencesStore = preferencesStore,
                    repository = repository,
                    appUpdater = appUpdater,
                )
            }
        }
        }
    }
}

private data class TopTab(
    val route: String,
    val labelRes: Int,
)
