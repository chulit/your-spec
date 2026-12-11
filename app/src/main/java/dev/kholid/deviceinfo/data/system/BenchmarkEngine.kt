package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.BenchmarkCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

fun scoreCpuOps(singleCoreOpsPerSec: Double, multiCoreOpsPerSec: Double): Int {
    if (singleCoreOpsPerSec <= 0.0 && multiCoreOpsPerSec <= 0.0) return 0
    val singlePart = (singleCoreOpsPerSec / 1_000.0) * 0.4
    val multiPart = (multiCoreOpsPerSec / 1_000.0) * 0.6
    return (singlePart + multiPart).roundToInt().coerceAtLeast(1)
}

fun scoreMemoryBandwidth(mbPerSec: Double): Int {
    if (mbPerSec <= 0.0) return 0
    return (mbPerSec * 1.5).roundToInt().coerceAtLeast(1)
}

fun scoreDiskThroughput(seqReadMbPerSec: Double, seqWriteMbPerSec: Double, randomIops: Double): Int {
    if (seqReadMbPerSec <= 0.0 && seqWriteMbPerSec <= 0.0) return 0
    val seqScore = (seqReadMbPerSec * 2.0 + seqWriteMbPerSec * 2.5)
    val randScore = randomIops * 0.1
    return (seqScore + randScore).roundToInt().coerceAtLeast(1)
}

fun scoreGpuFrames(framesPerSec: Double): Int {
    if (framesPerSec <= 0.0) return 0
    return (framesPerSec * 50.0).roundToInt().coerceAtLeast(1)
}

fun computeTotalBenchmarkScore(scores: Map<BenchmarkCategory, Int>): Int {
    if (scores.isEmpty()) return 0
    return scores.values.sum()
}

const val MIN_DISK_BENCHMARK_FREE_BYTES = 512L * 1024L * 1024L

fun hasEnoughDiskSpaceForBenchmark(availableBytes: Long): Boolean =
    availableBytes >= MIN_DISK_BENCHMARK_FREE_BYTES

suspend fun runCpuWorkload(onSubProgress: suspend (Float) -> Unit): Int = withContext(Dispatchers.Default) {
    val startSingle = System.nanoTime()
    var singleOps = 0L
    val iterations = 150_000
    for (i in 1..iterations) {
        if (!currentCoroutineContext().isActive) return@withContext 0
        var x = i.toLong()
        x = (x * 6364136223846793005L + 1442695040888963407L) xor (x ushr 16)
        if (x != 0L) singleOps++
        if (i % 50_000 == 0) onSubProgress((i.toFloat() / iterations) * 0.5f)
    }
    val singleSec = ((System.nanoTime() - startSingle).coerceAtLeast(1L)) / 1_000_000_000.0
    val singleOpsPerSec = singleOps / singleSec

    val threads = Runtime.getRuntime().availableProcessors().coerceIn(1, 8)
    val startMulti = System.nanoTime()
    val multiOps = coroutineScope {
        (0 until threads).map {
            async {
                var ops = 0L
                for (i in 1..iterations) {
                    if (!isActive) break
                    val x = (i * 2654435761L) xor (i.toLong() shl 7)
                    if (x != 0L) ops++
                }
                ops
            }
        }.awaitAll().sum()
    }
    onSubProgress(1f)
    val multiSec = ((System.nanoTime() - startMulti).coerceAtLeast(1L)) / 1_000_000_000.0
    val multiOpsPerSec = multiOps / multiSec
    scoreCpuOps(singleOpsPerSec, multiOpsPerSec)
}

suspend fun runMemoryWorkload(onSubProgress: suspend (Float) -> Unit): Int = withContext(Dispatchers.Default) {
    val sizeInts = 2_000_000 // ~8 MB buffer
    val src = IntArray(sizeInts) { it }
    val dst = IntArray(sizeInts)
    val startNs = System.nanoTime()
    val passes = 6
    var totalBytes = 0L
    for (p in 1..passes) {
        if (!currentCoroutineContext().isActive) return@withContext 0
        System.arraycopy(src, 0, dst, 0, sizeInts)
        totalBytes += sizeInts.toLong() * 4L
        onSubProgress(p.toFloat() / passes)
    }
    val sec = ((System.nanoTime() - startNs).coerceAtLeast(1L)) / 1_000_000_000.0
    val mbPerSec = (totalBytes / (1024.0 * 1024.0)) / sec
    scoreMemoryBandwidth(mbPerSec)
}
