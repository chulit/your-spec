package dev.kholid.deviceinfo.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Composable
fun DeviceInfoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    accentIndex: Int = 0,
    content: @Composable () -> Unit,
) {
    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    val colorScheme = if (!dynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        when (accentIndex) {
            1 -> baseScheme.copy(
                primary = if (darkTheme) Color(0xFF7FD0FF) else Color(0xFF006494),
                primaryContainer = if (darkTheme) Color(0xFF004B71) else Color(0xFFC9E6FF),
            )
            2 -> baseScheme.copy(
                primary = if (darkTheme) Color(0xFF8CD9A3) else Color(0xFF1B6B3A),
                primaryContainer = if (darkTheme) Color(0xFF005227) else Color(0xFFA7F5B9),
            )
            else -> baseScheme
        }
    } else {
        baseScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
