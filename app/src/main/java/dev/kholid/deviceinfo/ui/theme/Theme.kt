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
    val neutral = if (darkTheme) DarkColors else LightColors
    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            val dynamic =
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            // Warna dinamis hanya untuk aksen di mode terang; latar dan
            // kartu tetap netral agar rasa visualnya konsisten. Mode gelap
            // dikunci ke hijau neon di bawah.
            dynamic.copy(
                background = neutral.background,
                onBackground = neutral.onBackground,
                surface = neutral.surface,
                onSurface = neutral.onSurface,
                surfaceVariant = neutral.surfaceVariant,
                onSurfaceVariant = neutral.onSurfaceVariant,
                surfaceContainerLowest = neutral.surfaceContainerLowest,
                surfaceContainerLow = neutral.surfaceContainerLow,
                surfaceContainer = neutral.surfaceContainer,
                surfaceContainerHigh = neutral.surfaceContainerHigh,
                surfaceContainerHighest = neutral.surfaceContainerHighest,
                outline = neutral.outline,
                outlineVariant = neutral.outlineVariant,
            )
        }
        else -> neutral
    }

    val colorScheme = if (darkTheme) {
        // Mode gelap adalah identitas visual aplikasi: hijau neon tetap,
        // pilihan aksen manual tetap dihormati, warna wallpaper tidak
        // menggesernya.
        when (accentIndex) {
            1 -> baseScheme.copy(
                primary = Color(0xFF4DD8FF),
                onPrimary = Color(0xFF03131A),
                primaryContainer = Color(0xFF06303D),
            )
            2 -> baseScheme.copy(
                primary = Color(0xFF8CFFB0),
                onPrimary = Color(0xFF03130A),
                primaryContainer = Color(0xFF06351A),
            )
            else -> baseScheme.copy(
                primary = AccentGreen,
                onPrimary = Color(0xFF03130A),
                primaryContainer = Color(0xFF06351A),
            )
        }
    } else if (!dynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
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
