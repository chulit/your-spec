package dev.kholid.deviceinfo.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {
    @Test
    fun comparesSemanticVersionsCorrectly() {
        assertTrue(isNewerVersion("0.1.25", "v0.1.26"))
        assertTrue(isNewerVersion("0.1.25", "0.2.0"))
        assertTrue(isNewerVersion("0.1.25", "v1.0.0"))
        assertFalse(isNewerVersion("0.1.25", "v0.1.25"))
        assertFalse(isNewerVersion("0.1.26", "v0.1.25"))
    }

    @Test
    fun parsesGitHubReleaseJsonAndApkAsset() {
        val json = """
            {
              "tag_name": "v0.1.28",
              "html_url": "https://github.com/chulit/your-spec/releases/tag/v0.1.28",
              "body": "Perbaikan thermal & benchmark",
              "assets": [
                {
                  "name": "yourspec-v0.1.28-release.apk",
                  "browser_download_url": "https://github.com/chulit/your-spec/releases/download/v0.1.28/yourspec-v0.1.28-release.apk"
                }
              ]
            }
        """.trimIndent()

        val release = parseGitHubReleaseJson(json)
        assertNotNull(release)
        assertEquals("v0.1.28", release?.tagName)
        assertEquals("0.1.28", release?.versionName)
        assertEquals("yourspec-v0.1.28-release.apk", release?.apkFileName)
        assertTrue(release?.apkDownloadUrl?.endsWith(".apk") == true)
    }
}
