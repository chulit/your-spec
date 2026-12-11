package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.data.local.DailyAppUsageRecord
import dev.kholid.deviceinfo.data.local.InMemoryAppUsageStore
import dev.kholid.deviceinfo.domain.model.UsageTimeRange
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class UsageMapperTest {
    @Test
    fun aggregatesUsageAndNetworkAndComputesWindow() {
        val (start, end) = usageWindowMillis(1_000_000_000L, UsageTimeRange.SEVEN_DAYS)
        assertEquals(7L * 24L * 3600L * 1000L, end - start)

        val apps = aggregateAppUsage(
            listOf(
                RawAppUsage("a.b", "App B", 120_000L),
                RawAppUsage("a.b", "App B", 80_000L),
                RawAppUsage("a.c", "App C", 0L),
            ),
        )
        assertEquals(1, apps.size)
        assertEquals(200_000L, apps[0].foregroundTimeMs)

        val net = aggregateNetworkUsage(
            listOf(
                RawNetworkBucket("a.b", "App B", 1000L, 500L),
                RawNetworkBucket("a.b", "App B", 2000L, 500L),
            ),
        )
        assertEquals(1, net.size)
        assertEquals(4000L, net[0].totalBytes)
    }

    @Test
    fun dailyStoreUpsertDoesNotDuplicatePackages() = runTest {
        val store = InMemoryAppUsageStore()
        store.upsertAll(listOf(DailyAppUsageRecord("2026-12-11", "a.b", "App B", 10_000L)))
        store.upsertAll(listOf(DailyAppUsageRecord("2026-12-11", "a.b", "App B", 25_000L)))

        val rows = store.listForDate("2026-12-11")
        assertEquals(1, rows.size)
        assertEquals(25_000L, rows[0].foregroundTimeMs)
    }
}
