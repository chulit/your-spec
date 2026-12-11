package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.DisplayDetail
import dev.kholid.deviceinfo.domain.model.DisplayModeInfo
import dev.kholid.deviceinfo.domain.model.Metric
import kotlin.math.hypot
import kotlin.math.roundToInt

data class RawDisplayMode(
    val widthPx: Int,
    val heightPx: Int,
    val refreshRateHz: Float,
)

data class RawDisplay(
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int,
    val densityScale: Float,
    val xdpi: Float,
    val ydpi: Float,
    val activeRefreshRateHz: Float,
    val supportedModes: List<RawDisplayMode>,
    val hdrTypes: List<String>,
    val cutoutCount: Int,
    val cutoutSummary: String?,
)

fun mapRawDisplay(raw: RawDisplay): DisplayDetail {
    val widthMetric = if (raw.widthPx > 0) Metric.available(raw.widthPx) else Metric.missing()
    val heightMetric = if (raw.heightPx > 0) Metric.available(raw.heightPx) else Metric.missing()
    val dpiMetric = if (raw.densityDpi > 0) Metric.available(raw.densityDpi) else Metric.missing()
    val scaleMetric = if (raw.densityScale > 0f) Metric.available(raw.densityScale) else Metric.missing()
    val refreshMetric = if (raw.activeRefreshRateHz > 0f) {
        Metric.available(raw.activeRefreshRateHz)
    } else {
        Metric.missing()
    }

    val sizeInches = if (raw.widthPx > 0 && raw.heightPx > 0 && raw.xdpi > 0f && raw.ydpi > 0f) {
        val wIn = raw.widthPx / raw.xdpi
        val hIn = raw.heightPx / raw.ydpi
        Metric.available(((hypot(wIn, hIn) * 100.0).roundToInt() / 100.0).toFloat())
    } else {
        Metric.missing()
    }

    val modes = raw.supportedModes.map { mode ->
        DisplayModeInfo(
            widthPx = mode.widthPx,
            heightPx = mode.heightPx,
            refreshRateHz = mode.refreshRateHz,
            active = mode.widthPx == raw.widthPx &&
                mode.heightPx == raw.heightPx &&
                kotlin.math.abs(mode.refreshRateHz - raw.activeRefreshRateHz) < 0.5f,
        )
    }

    return DisplayDetail(
        widthPx = widthMetric,
        heightPx = heightMetric,
        densityDpi = dpiMetric,
        densityScale = scaleMetric,
        sizeInches = sizeInches,
        activeRefreshRateHz = refreshMetric,
        supportedModes = modes,
        hdrSupported = raw.hdrTypes.isNotEmpty(),
        hdrTypes = raw.hdrTypes,
        hasCutout = raw.cutoutCount > 0,
        cutoutSummary = raw.cutoutSummary?.takeIf { it.isNotBlank() }?.let { Metric.available(it) }
            ?: Metric.missing(),
    )
}
