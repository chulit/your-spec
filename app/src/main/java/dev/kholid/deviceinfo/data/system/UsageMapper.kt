package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.AppNetworkUsage
import dev.kholid.deviceinfo.domain.model.AppUsage
import dev.kholid.deviceinfo.domain.model.UsageTimeRange

data class RawAppUsage(
    val packageName: String,
    val appName: String,
    val foregroundTimeMs: Long,
)

data class RawNetworkBucket(
    val packageName: String,
    val appName: String,
    val rxBytes: Long,
    val txBytes: Long,
)

fun usageWindowMillis(nowMs: Long, range: UsageTimeRange): Pair<Long, Long> {
    val startMs = nowMs - range.days.toLong() * 24L * 60L * 60L * 1000L
    return startMs to nowMs
}

fun aggregateAppUsage(raw: List<RawAppUsage>): List<AppUsage> = raw
    .filter { it.foregroundTimeMs > 0L }
    .groupBy { it.packageName }
    .map { (pkg, entries) ->
        AppUsage(
            packageName = pkg,
            appName = entries.first().appName,
            foregroundTimeMs = entries.sumOf { it.foregroundTimeMs },
        )
    }
    .sortedByDescending { it.foregroundTimeMs }

fun aggregateNetworkUsage(raw: List<RawNetworkBucket>): List<AppNetworkUsage> = raw
    .filter { it.rxBytes + it.txBytes > 0L }
    .groupBy { it.packageName }
    .map { (pkg, entries) ->
        AppNetworkUsage(
            packageName = pkg,
            appName = entries.first().appName,
            rxBytes = entries.sumOf { it.rxBytes },
            txBytes = entries.sumOf { it.txBytes },
        )
    }
    .sortedByDescending { it.totalBytes }
