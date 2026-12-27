package dev.kholid.deviceinfo.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import dev.kholid.deviceinfo.domain.model.BatterySample
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

interface BatterySampleStore {
    suspend fun insert(sample: BatterySample)
    fun observeSince(sinceMs: Long): Flow<List<BatterySample>>
    suspend fun deleteOlderThan(cutoffMs: Long)
}

class InMemoryBatterySampleStore : BatterySampleStore {
    private val samples = MutableStateFlow<List<BatterySample>>(emptyList())

    override suspend fun insert(sample: BatterySample) {
        samples.value = (samples.value + sample).sortedBy { it.timestampMs }
    }

    override fun observeSince(sinceMs: Long): Flow<List<BatterySample>> =
        samples.map { list -> list.filter { it.timestampMs >= sinceMs } }

    override suspend fun deleteOlderThan(cutoffMs: Long) {
        samples.value = samples.value.filter { it.timestampMs >= cutoffMs }
    }
}

class SqliteBatterySampleStore(context: Context) : BatterySampleStore {
    private val helper = BatteryDbHelper(context.applicationContext)
    private val revision = MutableStateFlow(0L)

    override suspend fun insert(sample: BatterySample) {
        val values = ContentValues().apply {
            put("timestamp_ms", sample.timestampMs)
            put("level_percent", sample.levelPercent)
            put("temperature_c", sample.temperatureC)
            put("current_ua", sample.currentUa)
        }
        helper.writableDatabase.insert("battery_sample", null, values)
        revision.value += 1
    }

    override fun observeSince(sinceMs: Long): Flow<List<BatterySample>> =
        revision.map { querySince(sinceMs) }

    override suspend fun deleteOlderThan(cutoffMs: Long) {
        helper.writableDatabase.delete(
            "battery_sample",
            "timestamp_ms < ?",
            arrayOf(cutoffMs.toString()),
        )
        revision.value += 1
    }

    /** Baca sinkron untuk widget (tanpa Flow). */
    fun querySinceSync(sinceMs: Long): List<BatterySample> = querySince(sinceMs)

    /** Tulis sinkron untuk worker berkala (sampling histori latar). */
    fun insertSync(sample: BatterySample) {
        val values = ContentValues().apply {
            put("timestamp_ms", sample.timestampMs)
            put("level_percent", sample.levelPercent)
            put("temperature_c", sample.temperatureC)
            put("current_ua", sample.currentUa)
        }
        helper.writableDatabase.insert("battery_sample", null, values)
        revision.value += 1
    }

    fun deleteOlderThanSync(cutoffMs: Long) {
        helper.writableDatabase.delete(
            "battery_sample",
            "timestamp_ms < ?",
            arrayOf(cutoffMs.toString()),
        )
        revision.value += 1
    }

    private fun querySince(sinceMs: Long): List<BatterySample> {
        val result = mutableListOf<BatterySample>()
        helper.readableDatabase.query(
            "battery_sample",
            arrayOf("timestamp_ms", "level_percent", "temperature_c", "current_ua"),
            "timestamp_ms >= ?",
            arrayOf(sinceMs.toString()),
            null,
            null,
            "timestamp_ms ASC",
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    BatterySample(
                        timestampMs = cursor.getLong(0),
                        levelPercent = cursor.getInt(1),
                        temperatureC = cursor.getFloat(2),
                        currentUa = cursor.getInt(3),
                    ),
                )
            }
        }
        return result
    }

    private class BatteryDbHelper(context: Context) :
        SQLiteOpenHelper(context, "deviceinfo_battery.db", null, 1) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE battery_sample (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    timestamp_ms INTEGER NOT NULL,
                    level_percent INTEGER NOT NULL,
                    temperature_c REAL NOT NULL,
                    current_ua INTEGER NOT NULL
                )
                """.trimIndent(),
            )
            db.execSQL("CREATE INDEX idx_battery_ts ON battery_sample(timestamp_ms)")
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    }
}
