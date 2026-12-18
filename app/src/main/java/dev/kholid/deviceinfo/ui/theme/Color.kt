package dev.kholid.deviceinfo.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Palet Terminal Pro (mockup A): hitam pekat, hijau fosfor, panel
// berbingkai garis tipis. Mode terang adalah terminal kertas: latar
// terang kehijauan, tinta hijau tua.
val AccentGreen = Color(0xFF4ADE80)
val AccentGreenDark = Color(0xFF166534)

val LightColors = lightColorScheme(
    primary = AccentGreenDark,
    onPrimary = Color(0xFFF4F7F0),
    primaryContainer = Color(0xFFDCEBDD),
    onPrimaryContainer = Color(0xFF14532D),
    secondary = Color(0xFF3F6212),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3EFD8),
    onSecondaryContainer = Color(0xFF1A2E05),
    tertiary = Color(0xFF0F766E),
    onTertiary = Color(0xFFFFFFFF),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    background = Color(0xFFF4F7F0),
    onBackground = Color(0xFF1C2B1E),
    surface = Color(0xFFF4F7F0),
    onSurface = Color(0xFF1C2B1E),
    surfaceVariant = Color(0xFFE2EBDD),
    onSurfaceVariant = Color(0xFF4A5D4C),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFF4EA),
    surfaceContainer = Color(0xFFE8F0E2),
    surfaceContainerHigh = Color(0xFFDEE9D6),
    surfaceContainerHighest = Color(0xFFD2E0C8),
    outline = Color(0xFF5F7A63),
    outlineVariant = Color(0xFF9DB8A2),
)

val DarkColors = darkColorScheme(
    primary = AccentGreen,
    onPrimary = Color(0xFF04120A),
    primaryContainer = Color(0xFF14532D),
    onPrimaryContainer = Color(0xFFB8F5C8),
    secondary = Color(0xFF6EE7A0),
    onSecondary = Color(0xFF04120A),
    secondaryContainer = Color(0xFF0E3A20),
    onSecondaryContainer = Color(0xFFB8F5C8),
    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF04211C),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    background = Color(0xFF050807),
    onBackground = Color(0xFFB8F5C8),
    surface = Color(0xFF050807),
    onSurface = Color(0xFFE7F9EC),
    surfaceVariant = Color(0xFF0B120D),
    onSurfaceVariant = Color(0xFF86C79A),
    surfaceContainerLowest = Color(0xFF050807),
    surfaceContainerLow = Color(0xFF070B08),
    surfaceContainer = Color(0xFF0A100C),
    surfaceContainerHigh = Color(0xFF0E1710),
    surfaceContainerHighest = Color(0xFF14532D),
    outline = Color(0xFF2E7D4F),
    outlineVariant = Color(0xFF14532D),
)
