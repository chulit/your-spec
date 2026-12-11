package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.domain.model.BenchmarkCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BenchmarkEngineTest {
    @Test
    fun computesDeterministicScoresForSyntheticInputs() {
        val cpu1 = scoreCpuOps(500_000.0, 2_500_000.0)
        val cpu2 = scoreCpuOps(500_000.0, 2_500_000.0)
        assertEquals(cpu1, cpu2)
        assertEquals(1700, cpu1)

        assertEquals(1500, scoreMemoryBandwidth(1000.0))
        assertEquals(2000, scoreDiskThroughput(500.0, 300.0, 2500.0))
        assertEquals(3000, scoreGpuFrames(60.0))
        assertEquals(8200, computeTotalBenchmarkScore(mapOf(
            BenchmarkCategory.CPU to cpu1,
            BenchmarkCategory.MEMORY to 1500,
            BenchmarkCategory.DISK to 2000,
            BenchmarkCategory.GPU to 3000,
        )))
    }

    @Test
    fun enforces512MbDiskGuard() {
        assertFalse(hasEnoughDiskSpaceForBenchmark(500L * 1024L * 1024L))
        assertTrue(hasEnoughDiskSpaceForBenchmark(512L * 1024L * 1024L))
    }
}
