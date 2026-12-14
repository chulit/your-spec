package dev.kholid.deviceinfo.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Palet hijau di atas abu netral, mengikuti rasa aplikasi monitor
// perangkat klasik: latar nyaris hitam, kartu abu gelap, satu aksen hijau.
val AccentGreen = Color(0xFF74C365)
val AccentGreenDark = Color(0xFF2E7D32)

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
    background = Color(0xFFF4F6F3),
    onBackground = Color(0xFF171B16),
    surface = Color(0xFFF4F6F3),
    onSurface = Color(0xFF171B16),
    surfaceVariant = Color(0xFFDFE5DC),
    onSurfaceVariant = Color(0xFF444B42),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFEDF1EA),
    surfaceContainerHigh = Color(0xFFE4EAE0),
    surfaceContainerHighest = Color(0xFFD9E1D4),
    outline = Color(0xFF73796F),
    outlineVariant = Color(0xFFC3CABD),
)

val DarkColors = darkColorScheme(
    primary = AccentGreen,
    onPrimary = Color(0xFF0B2E12),
    primaryContainer = Color(0xFF1E4622),
    onPrimaryContainer = Color(0xFFD8F0CF),
    secondary = Color(0xFFB9C9B0),
    onSecondary = Color(0xFF26331F),
    secondaryContainer = Color(0xFF39462F),
    onSecondaryContainer = Color(0xFFDCE7D4),
    tertiary = Color(0xFFA9CBB6),
    onTertiary = Color(0xFF21352A),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    background = Color(0xFF0C0F0D),
    onBackground = Color(0xFFE4E8E3),
    surface = Color(0xFF0C0F0D),
    onSurface = Color(0xFFE4E8E3),
    surfaceVariant = Color(0xFF2A2F2B),
    onSurfaceVariant = Color(0xFFA9B0A7),
    surfaceContainerLowest = Color(0xFF080A09),
    surfaceContainerLow = Color(0xFF1B1F1C),
    surfaceContainer = Color(0xFF20241F),
    surfaceContainerHigh = Color(0xFF272C27),
    surfaceContainerHighest = Color(0xFF313631),
    outline = Color(0xFF8A9187),
    outlineVariant = Color(0xFF3A403A),
)
