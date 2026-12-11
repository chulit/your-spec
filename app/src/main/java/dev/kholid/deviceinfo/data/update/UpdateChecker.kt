package dev.kholid.deviceinfo.data.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseNotes: String,
    val apkDownloadUrl: String?,
    val apkFileName: String?,
    val htmlUrl: String,
)

sealed interface UpdateCheckResult {
    data class UpToDate(val currentVersion: String) : UpdateCheckResult
    data class UpdateAvailable(val release: ReleaseInfo) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

fun normalizeVersion(raw: String): String =
    raw.trim().removePrefix("v").removePrefix("V").substringBefore('-').substringBefore('+')

fun isNewerVersion(currentVersion: String, latestVersion: String): Boolean {
    val curParts = normalizeVersion(currentVersion).split('.').mapNotNull { it.toIntOrNull() }
    val latParts = normalizeVersion(latestVersion).split('.').mapNotNull { it.toIntOrNull() }
    if (curParts.isEmpty() || latParts.isEmpty()) return false
    val maxLen = maxOf(curParts.size, latParts.size)
    for (i in 0 until maxLen) {
        val c = curParts.getOrElse(i) { 0 }
        val l = latParts.getOrElse(i) { 0 }
        if (l > c) return true
        if (l < c) return false
    }
    return false
}

private fun extractJsonString(json: String, key: String): String? {
    val pattern = Regex(""""${Regex.escape(key)}"\s*:\s*"((?:\\.|[^"\\])*)"""")
    val raw = pattern.find(json)?.groupValues?.getOrNull(1) ?: return null
    return raw
        .replace("\\n", "\n")
        .replace("\\r", "\r")
        .replace("\\\"", "\"")
        .replace("\\\\", "\\")
        .replace("\\/", "/")
}

fun parseGitHubReleaseJson(json: String): ReleaseInfo? {
    val tag = extractJsonString(json, "tag_name")?.trim().orEmpty()
    if (tag.isEmpty()) return null
    val body = extractJsonString(json, "body")?.trim().orEmpty()
    val htmlUrl = extractJsonString(json, "html_url").orEmpty()
    val apkUrlRegex = Regex(""""browser_download_url"\s*:\s*"([^"]+\.apk)"""", RegexOption.IGNORE_CASE)
    val apkUrl = apkUrlRegex.find(json)?.groupValues?.getOrNull(1)
    val apkName = apkUrl?.substringAfterLast('/')
    return ReleaseInfo(
        tagName = tag,
        versionName = normalizeVersion(tag),
        releaseNotes = body,
        apkDownloadUrl = apkUrl,
        apkFileName = apkName,
        htmlUrl = htmlUrl,
    )
}

interface AppUpdater {
    suspend fun checkLatestRelease(currentVersion: String): UpdateCheckResult
    suspend fun downloadApk(url: String, fileName: String): Result<File>
    fun installApk(apkFile: File)
}

class GitHubAppUpdater(
    private val context: Context,
    private val repoOwner: String = "chulit",
    private val repoName: String = "your-spec",
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : AppUpdater {

    override suspend fun checkLatestRelease(currentVersion: String): UpdateCheckResult =
        withContext(ioDispatcher) {
            runCatching {
                val url = URL("https://api.github.com/repos/$repoOwner/$repoName/releases/latest")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "YourSpec-Android")
                }
                val code = conn.responseCode
                if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                    return@withContext UpdateCheckResult.UpToDate(currentVersion)
                }
                if (code !in 200..299) {
                    return@withContext UpdateCheckResult.Error("HTTP $code dari GitHub")
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val release = parseGitHubReleaseJson(body)
                    ?: return@withContext UpdateCheckResult.Error("Format rilis GitHub tidak valid")
                if (isNewerVersion(currentVersion, release.versionName)) {
                    UpdateCheckResult.UpdateAvailable(release)
                } else {
                    UpdateCheckResult.UpToDate(currentVersion)
                }
            }.getOrElse { err ->
                UpdateCheckResult.Error(err.message ?: "Gagal memeriksa pembaruan")
            }
        }

    override suspend fun downloadApk(url: String, fileName: String): Result<File> =
        withContext(ioDispatcher) {
            runCatching {
                val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
                val outFile = File(updatesDir, fileName.ifBlank { "yourspec-update.apk" })
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 30_000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "YourSpec-Android")
                }
                conn.inputStream.use { input ->
                    outFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                outFile
            }
        }

    override fun installApk(apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
