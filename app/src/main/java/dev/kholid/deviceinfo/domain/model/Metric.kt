package dev.kholid.deviceinfo.domain.model

data class Metric<out T>(
    val value: T?,
    val status: DataStatus,
) {
    init {
        require(value != null || status != DataStatus.Available) {
            "An available metric must carry a value"
        }
    }

    fun <R> map(transform: (T) -> R): Metric<R> = Metric(value?.let(transform), status)

    companion object {
        fun <T> available(value: T): Metric<T> = Metric(value, DataStatus.Available)

        fun <T> missing(status: DataStatus = DataStatus.Unavailable): Metric<T> = Metric(null, status)
    }
}

fun List<Metric<*>>.allUnavailable(): Boolean = all { it.value == null }
