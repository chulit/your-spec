package dev.kholid.deviceinfo.domain.model

enum class CameraFacing {
    BACK,
    FRONT,
    EXTERNAL,
    UNKNOWN,
}

data class CameraInfo(
    val id: String,
    val facing: CameraFacing,
    val megapixel: Metric<Float>,
    val resolutionPx: Metric<String>,
    val aperture: Metric<Float>,
    val focalLengthMm: Metric<Float>,
    val maxZoom: Metric<Float>,
    val hasFlash: Metric<Boolean>,
    val hasOis: Metric<Boolean>,
    val afModes: Metric<List<String>>,
)
