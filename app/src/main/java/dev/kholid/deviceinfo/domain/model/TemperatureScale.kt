package dev.kholid.deviceinfo.domain.model

object TemperatureScale {
    private const val MIN_C = 20f
    private const val MAX_C = 80f

    fun fraction(celsius: Float): Float =
        ((celsius - MIN_C) / (MAX_C - MIN_C)).coerceIn(0f, 1f)
}
