package dev.kholid.deviceinfo.domain.model

data class DisplayDetail(
    val widthPx: Metric<Int>,
    val heightPx: Metric<Int>,
    val densityDpi: Metric<Int>,
    val densityScale: Metric<Float>,
    val sizeInches: Metric<Float>,
    val activeRefreshRateHz: Metric<Float>,
    val supportedModes: List<DisplayModeInfo>,
    val hdrSupported: Boolean,
    val hdrTypes: List<String>,
    val hasCutout: Boolean,
    val cutoutSummary: Metric<String>,
)

data class DisplayModeInfo(
    val widthPx: Int,
    val heightPx: Int,
    val refreshRateHz: Float,
    val active: Boolean = false,
)
