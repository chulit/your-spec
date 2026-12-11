package dev.kholid.deviceinfo.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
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

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                TopLevelDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route ||
                            (destination == TopLevelDestination.HARDWARE &&
                                currentRoute?.startsWith("hardware/") == true) ||
                            (destination == TopLevelDestination.TOOLS &&
                                currentRoute?.startsWith("tools/") == true),
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(destination.labelRes),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.DASHBOARD.route,
            modifier = Modifier.padding(innerPadding),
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
                DashboardRoute(repository = repository)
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
