package dev.kholid.deviceinfo.data.local

import dev.kholid.deviceinfo.domain.model.BatterySample
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class BatterySampleStoreTest {
    @Test
    fun insertsQueriesSinceAndPrunesOldSamples() = runTest {
        val store = InMemoryBatterySampleStore()
        store.insert(BatterySample(1_000L, 80, 32.0f, -300_000))
        store.insert(BatterySample(5_000L, 79, 33.0f, -320_000))
        store.insert(BatterySample(10_000L, 78, 33.5f, -310_000))

        val recent = store.observeSince(4_000L).first()
        assertEquals(2, recent.size)
        assertEquals(5_000L, recent[0].timestampMs)

        store.deleteOlderThan(6_000L)
        val afterPrune = store.observeSince(0L).first()
        assertEquals(1, afterPrune.size)
        assertEquals(10_000L, afterPrune[0].timestampMs)
    }
}
