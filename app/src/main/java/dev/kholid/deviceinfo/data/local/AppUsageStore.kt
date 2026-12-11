package dev.kholid.deviceinfo.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class DailyAppUsageRecord(
    val dateKey: String,
    val packageName: String,
    val appName: String,
    val foregroundTimeMs: Long,
)

interface AppUsageStore {
    suspend fun upsertAll(records: List<DailyAppUsageRecord>)
    suspend fun listForDate(dateKey: String): List<DailyAppUsageRecord>
}

class InMemoryAppUsageStore : AppUsageStore {
    private val map = linkedMapOf<Pair<String, String>, DailyAppUsageRecord>()

    override suspend fun upsertAll(records: List<DailyAppUsageRecord>) {
        records.forEach { rec ->
            map[rec.dateKey to rec.packageName] = rec
        }
    }

    override suspend fun listForDate(dateKey: String): List<DailyAppUsageRecord> =
        map.values.filter { it.dateKey == dateKey }.sortedByDescending { it.foregroundTimeMs }
}

class SqliteAppUsageStore(context: Context) : AppUsageStore {
    private val helper = UsageDbHelper(context.applicationContext)

    override suspend fun upsertAll(records: List<DailyAppUsageRecord>) {
        if (records.isEmpty()) return
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            records.forEach { rec ->
                val values = ContentValues().apply {
                    put("date_key", rec.dateKey)
                    put("package_name", rec.packageName)
                    put("app_name", rec.appName)
                    put("foreground_ms", rec.foregroundTimeMs)
                }
                db.insertWithOnConflict(
                    "app_usage_daily",
                    null,
                    values,
                    SQLiteDatabase.CONFLICT_REPLACE,
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override suspend fun listForDate(dateKey: String): List<DailyAppUsageRecord> {
        val result = mutableListOf<DailyAppUsageRecord>()
        helper.readableDatabase.query(
            "app_usage_daily",
            arrayOf("date_key", "package_name", "app_name", "foreground_ms"),
            "date_key = ?",
            arrayOf(dateKey),
            null,
            null,
            "foreground_ms DESC",
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    DailyAppUsageRecord(
                        dateKey = cursor.getString(0),
                        packageName = cursor.getString(1),
                        appName = cursor.getString(2),
                        foregroundTimeMs = cursor.getLong(3),
                    ),
                )
            }
        }
        return result
    }

    private class UsageDbHelper(context: Context) :
        SQLiteOpenHelper(context, "deviceinfo_usage.db", null, 1) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE app_usage_daily (
                    date_key TEXT NOT NULL,
                    package_name TEXT NOT NULL,
                    app_name TEXT NOT NULL,
                    foreground_ms INTEGER NOT NULL,
                    PRIMARY KEY (date_key, package_name)
                )
                """.trimIndent(),
            )
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    }
}
