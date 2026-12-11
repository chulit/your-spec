package dev.kholid.deviceinfo.data.system

import dev.kholid.deviceinfo.data.fake.FakeDeviceRepository
import dev.kholid.deviceinfo.domain.model.ExportFormat
import dev.kholid.deviceinfo.domain.model.LogLevel
import dev.kholid.deviceinfo.domain.model.LogcatFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiagnosticsMapperTest {
    @Test
    fun filtersLogcatByLevelTagAndMaxLines() {
        val raw = """
            12-11 10:00:00.123  1000  1001 D ActivityManager: debug line
            12-11 10:00:01.456  1000  1002 I DeviceInfo: info line
            12-11 10:00:02.789  1000  1003 E DeviceInfo: error line
        """.trimIndent()

        val filtered = parseLogcatLines(
            raw,
            LogcatFilter(minLevel = LogLevel.INFO, tagQuery = "DeviceInfo", maxLines = 1),
        )
        assertEquals(1, filtered.size)
        assertEquals(LogLevel.INFO, filtered[0].level)
        assertEquals("info line", filtered[0].message)
    }

    @Test
    fun buildsValidJsonAndCsvExportDocuments() {
        val identity = FakeDeviceRepository.sampleIdentity()
        val metrics = FakeDeviceRepository.sampleLiveMetrics()

        val json = buildExportDocument(ExportFormat.JSON, identity, metrics)
        assertEquals("deviceinfo_snapshot.json", json.fileName)
        assertTrue(json.content.startsWith("{"))
        assertTrue(json.content.contains("\"model\": \"Pixel 8 Pro\""))

        val csv = buildExportDocument(ExportFormat.CSV, identity, metrics)
        assertEquals("deviceinfo_snapshot.csv", csv.fileName)
        assertTrue(csv.content.startsWith("key,value"))
        assertTrue(csv.content.contains("model,Pixel 8 Pro"))
    }
}
