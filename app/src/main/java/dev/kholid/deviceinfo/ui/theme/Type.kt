package dev.kholid.deviceinfo.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

private val base = Typography()
val AppTypography = Typography(
    headlineSmall = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
)

val MetricNumberStyle: TextStyle
    get() = TextStyle(
        fontFeatureSettings = "tnum",
        fontWeight = FontWeight.SemiBold,
    )
