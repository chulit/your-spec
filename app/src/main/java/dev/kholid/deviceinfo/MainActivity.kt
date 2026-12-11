package dev.kholid.deviceinfo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kholid.deviceinfo.data.local.AppSettings
import dev.kholid.deviceinfo.data.local.ThemeMode
import dev.kholid.deviceinfo.ui.MainScreen
import dev.kholid.deviceinfo.ui.theme.DeviceInfoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val container = (application as DeviceInfoApp).container

        setContent {
            val settings by container.preferencesStore.settings.collectAsStateWithLifecycle(
                initialValue = AppSettings(),
            )
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            DeviceInfoTheme(
                darkTheme = darkTheme,
                dynamicColor = settings.dynamicColor,
                accentIndex = settings.accentIndex,
            ) {
                MainScreen(
                    repository = container.deviceRepository,
                    preferencesStore = container.preferencesStore,
                    appUpdater = container.appUpdater,
                )
            }
        }
    }
}
