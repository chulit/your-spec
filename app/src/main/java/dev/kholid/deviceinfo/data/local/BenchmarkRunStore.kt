package dev.kholid.deviceinfo.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import dev.kholid.deviceinfo.domain.model.BenchmarkCategory
import dev.kholid.deviceinfo.domain.model.BenchmarkRun
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

interface BenchmarkRunStore {
    suspend fun insert(run: BenchmarkRun)
    fun observeHistory(): Flow<List<BenchmarkRun>>
}

class InMemoryBenchmarkRunStore : BenchmarkRunStore {
    private val runs = MutableStateFlow<List<BenchmarkRun>>(emptyList())
    private var nextId = 1L

    override suspend fun insert(run: BenchmarkRun) {
        val saved = if (run.id == 0L) run.copy(id = nextId++) else run
        runs.value = (listOf(saved) + runs.value).sortedByDescending { it.timestampMs }
    }

    override fun observeHistory(): Flow<List<BenchmarkRun>> = runs
}

class SqliteBenchmarkRunStore(context: Context) : BenchmarkRunStore {
    private val helper = BenchDbHelper(context.applicationContext)
    private val revision = MutableStateFlow(0L)

    override suspend fun insert(run: BenchmarkRun) {
        val scoresText = run.categoryScores.entries.joinToString(",") { "${it.key.name}:${it.value}" }
        val values = ContentValues().apply {
            put("timestamp_ms", run.timestampMs)
            put("total_score", run.totalScore)
            put("scores_csv", scoresText)
            put("duration_ms", run.durationMs)
            put("max_temp_c", run.maxTempC ?: -1f)
        }
        helper.writableDatabase.insert("bench_run", null, values)
        revision.value += 1
    }

    override fun observeHistory(): Flow<List<BenchmarkRun>> = revision.map { queryAll() }

    private fun queryAll(): List<BenchmarkRun> {
        val result = mutableListOf<BenchmarkRun>()
        helper.readableDatabase.query(
            "bench_run",
            arrayOf("id", "timestamp_ms", "total_score", "scores_csv", "duration_ms", "max_temp_c"),
            null,
            null,
            null,
            null,
            "timestamp_ms DESC",
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val scores = cursor.getString(3)
                    .split(',')
                    .mapNotNull { entry ->
                        val parts = entry.split(':')
                        if (parts.size == 2) {
                            val cat = runCatching { BenchmarkCategory.valueOf(parts[0]) }.getOrNull()
                            val score = parts[1].toIntOrNull()
                            if (cat != null && score != null) cat to score else null
                        } else {
                            null
                        }
                    }.toMap()
                val rawTemp = cursor.getFloat(5)
                result.add(
                    BenchmarkRun(
                        id = cursor.getLong(0),
                        timestampMs = cursor.getLong(1),
                        totalScore = cursor.getInt(2),
                        categoryScores = scores,
                        durationMs = cursor.getLong(4),
                        maxTempC = if (rawTemp >= 0f) rawTemp else null,
                    ),
                )
            }
        }
        return result
    }

    private class BenchDbHelper(context: Context) :
        SQLiteOpenHelper(context, "deviceinfo_bench.db", null, 1) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE bench_run (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    timestamp_ms INTEGER NOT NULL,
                    total_score INTEGER NOT NULL,
                    scores_csv TEXT NOT NULL,
                    duration_ms INTEGER NOT NULL,
                    max_temp_c REAL NOT NULL
                )
                """.trimIndent(),
            )
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    }
}
