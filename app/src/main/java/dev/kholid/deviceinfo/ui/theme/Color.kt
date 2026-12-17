package dev.kholid.deviceinfo.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Palet tech modern: latar nyaris hitam kehijauan, permukaan glass
// semi-transparan, satu aksen hijau neon untuk angka dan status aktif.
val AccentGreen = Color(0xFF3DFF7A)
val AccentGreenDark = Color(0xFF0E7A34)

val LightColors = lightColorScheme(
    primary = AccentGreenDark,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD8F0CF),
    onPrimaryContainer = Color(0xFF0B2E12),
    secondary = Color(0xFF55624F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE7D4),
    onSecondaryContainer = Color(0xFF141E10),
    tertiary = Color(0xFF4E6355),
    onTertiary = Color(0xFFFFFFFF),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    background = Color(0xFFF0F6F0),
    onBackground = Color(0xFF171B16),
    surface = Color(0xFFF0F6F0),
    onSurface = Color(0xFF171B16),
    surfaceVariant = Color(0xFFDFE5DC),
    onSurfaceVariant = Color(0xFF444B42),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xE6FFFFFF),
    surfaceContainer = Color(0xE6F4FAF3),
    surfaceContainerHigh = Color(0xFFE4EAE0),
    surfaceContainerHighest = Color(0xFFD9E1D4),
    outline = Color(0xFF73796F),
    outlineVariant = Color(0xFFC3CABD),
)

val DarkColors = darkColorScheme(
    primary = AccentGreen,
    onPrimary = Color(0xFF03130A),
    primaryContainer = Color(0xFF06351A),
    onPrimaryContainer = Color(0xFFB9FFD2),
    secondary = Color(0xFF9FE8B4),
    onSecondary = Color(0xFF26331F),
    secondaryContainer = Color(0xFF12351F),
    onSecondaryContainer = Color(0xFFC9F5D8),
    tertiary = Color(0xFF7DE8C3),
    onTertiary = Color(0xFF21352A),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    background = Color(0xFF040705),
    onBackground = Color(0xFFF2F7F2),
    surface = Color(0xFF040705),
    onSurface = Color(0xFFF2F7F2),
    surfaceVariant = Color(0xFF1A211C),
    onSurfaceVariant = Color(0xFF9DB3A4),
    surfaceContainerLowest = Color(0xB3080D09),
    surfaceContainerLow = Color(0xB3131A15),
    surfaceContainer = Color(0xCC18211A),
    surfaceContainerHigh = Color(0xD91F2A21),
    surfaceContainerHighest = Color(0xE62A382C),
    outline = Color(0xFF5F7A66),
    outlineVariant = Color(0x33B9FFD2),
)
