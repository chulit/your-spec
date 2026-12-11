package dev.kholid.deviceinfo.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

val AppTypography = Typography()

val MetricNumberStyle: TextStyle
    get() = TextStyle(
        fontFeatureSettings = "tnum",
        fontWeight = FontWeight.SemiBold,
    )
