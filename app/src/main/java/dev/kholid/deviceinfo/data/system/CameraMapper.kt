package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.CameraFacing
import dev.kholid.deviceinfo.domain.model.CameraInfo
import dev.kholid.deviceinfo.domain.model.Metric
import kotlin.math.roundToInt

data class RawCamera(
    val id: String,
    val lensFacing: Int?,
    val pixelWidth: Int?,
    val pixelHeight: Int?,
    val aperture: Float?,
    val focalLengthMm: Float?,
    val maxZoom: Float?,
    val flashAvailable: Boolean?,
    val oisSupported: Boolean?,
    val afModes: List<String>,
)

fun mapRawCamera(raw: RawCamera): CameraInfo {
    val facing = when (raw.lensFacing) {
        0 -> CameraFacing.FRONT
        1 -> CameraFacing.BACK
        2 -> CameraFacing.EXTERNAL
        else -> CameraFacing.UNKNOWN
    }
    val hasPixels = raw.pixelWidth != null && raw.pixelWidth > 0 && raw.pixelHeight != null && raw.pixelHeight > 0
    val mp = if (hasPixels) {
        val rawMp = (raw.pixelWidth!!.toLong() * raw.pixelHeight!!.toLong()) / 1_000_000f
        Metric.available((rawMp * 10f).roundToInt() / 10f)
    } else {
        Metric.missing()
    }
    val res = if (hasPixels) {
        Metric.available("${raw.pixelWidth} × ${raw.pixelHeight}")
    } else {
        Metric.missing()
    }
    return CameraInfo(
        id = raw.id,
        facing = facing,
        megapixel = mp,
        resolutionPx = res,
        aperture = raw.aperture?.takeIf { it > 0f }?.let { Metric.available(it) } ?: Metric.missing(),
        focalLengthMm = raw.focalLengthMm?.takeIf { it > 0f }?.let { Metric.available(it) } ?: Metric.missing(),
        maxZoom = raw.maxZoom?.takeIf { it >= 1f }?.let { Metric.available(it) } ?: Metric.missing(),
        hasFlash = raw.flashAvailable?.let { Metric.available(it) } ?: Metric.missing(),
        hasOis = raw.oisSupported?.let { Metric.available(it) } ?: Metric.missing(),
        afModes = raw.afModes.takeIf { it.isNotEmpty() }?.let { Metric.available(it) } ?: Metric.missing(),
    )
}
