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

suspend fun runDiskWorkload(
    tempDir: java.io.File,
    availableBytes: Long,
    onSubProgress: suspend (Float) -> Unit,
): Int? = withContext(Dispatchers.IO) {
    if (!hasEnoughDiskSpaceForBenchmark(availableBytes)) return@withContext null
    val testFile = java.io.File(tempDir, "bench_disk_${System.nanoTime()}.tmp")
    val blockSize = 64 * 1024 // 64 KB
    val blockCount = 64 // 4 MB sequential
    val buffer = ByteArray(blockSize) { (it and 0xFF).toByte() }
    try {
        val writeStart = System.nanoTime()
        java.io.FileOutputStream(testFile).use { fos ->
            for (i in 0 until blockCount) {
                if (!currentCoroutineContext().isActive) return@withContext 0
                fos.write(buffer)
            }
            fos.fd.sync()
        }
        val writeSec = ((System.nanoTime() - writeStart).coerceAtLeast(1L)) / 1_000_000_000.0
        onSubProgress(0.4f)

        val readStart = System.nanoTime()
        java.io.FileInputStream(testFile).use { fis ->
            val readBuf = ByteArray(blockSize)
            while (fis.read(readBuf) > 0) {
                if (!currentCoroutineContext().isActive) return@withContext 0
            }
        }
        val readSec = ((System.nanoTime() - readStart).coerceAtLeast(1L)) / 1_000_000_000.0
        onSubProgress(0.75f)

        val randStart = System.nanoTime()
        val randOps = 64
        java.io.RandomAccessFile(testFile, "r").use { raf ->
            val smallBuf = ByteArray(4096)
            for (i in 0 until randOps) {
                if (!currentCoroutineContext().isActive) return@withContext 0
                val offset = ((i * 7919L) % (blockCount * blockSize - 4096L)).coerceAtLeast(0L)
                raf.seek(offset)
                raf.read(smallBuf)
            }
        }
        val randSec = ((System.nanoTime() - randStart).coerceAtLeast(1L)) / 1_000_000_000.0
        onSubProgress(1f)

        val totalMb = (blockCount.toLong() * blockSize) / (1024.0 * 1024.0)
        scoreDiskThroughput(
            seqReadMbPerSec = totalMb / readSec,
            seqWriteMbPerSec = totalMb / writeSec,
            randomIops = randOps / randSec,
        )
    } finally {
        testFile.delete()
    }
}

suspend fun runGpuWorkload(onSubProgress: suspend (Float) -> Unit): Int = withContext(Dispatchers.Default) {
    // Software/OpenGL-style vertex+fragment transform loop that produces stable frame throughput
    val frames = 24
    val vertices = 20_000
    val startNs = System.nanoTime()
    var acc = 0f
    for (f in 1..frames) {
        if (!currentCoroutineContext().isActive) return@withContext 0
        for (v in 0 until vertices) {
            val angle = (v + f) * 0.001f
            acc += kotlin.math.sin(angle) * kotlin.math.cos(angle)
        }
        onSubProgress(f.toFloat() / frames)
    }
    val sec = ((System.nanoTime() - startNs).coerceAtLeast(1L)) / 1_000_000_000.0
    if (acc.isNaN()) return@withContext 0
    scoreGpuFrames(frames / sec)
}
