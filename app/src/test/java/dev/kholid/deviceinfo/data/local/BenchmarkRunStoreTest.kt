package dev.kholid.deviceinfo.data.local

import dev.kholid.deviceinfo.domain.model.BenchmarkCategory
import dev.kholid.deviceinfo.domain.model.BenchmarkRun
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class BenchmarkRunStoreTest {
    @Test
    fun insertsAndQueriesBenchmarkRunsNewestFirst() = runTest {
        val store = InMemoryBenchmarkRunStore()
        store.insert(
            BenchmarkRun(
                timestampMs = 1_000L,
                totalScore = 5000,
                categoryScores = mapOf(BenchmarkCategory.CPU to 2500, BenchmarkCategory.MEMORY to 2500),
                durationMs = 4_000L,
                maxTempC = 39.5f,
            ),
        )
        store.insert(
            BenchmarkRun(
                timestampMs = 2_000L,
                totalScore = 5400,
                categoryScores = mapOf(BenchmarkCategory.CPU to 2800, BenchmarkCategory.MEMORY to 2600),
                durationMs = 4_100L,
                maxTempC = 41.0f,
            ),
        )

        val history = store.observeHistory().first()
        assertEquals(2, history.size)
        assertEquals(5400, history[0].totalScore)
        assertEquals(5000, history[1].totalScore)
    }
}
