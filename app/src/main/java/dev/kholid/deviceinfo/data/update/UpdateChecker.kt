package dev.kholid.deviceinfo.data.update

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.FileProvider
import dev.kholid.deviceinfo.data.local.AppErrorLog
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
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

fun parseGitHubReleaseJson(
    json: String,
    supportedAbis: List<String> = emptyList(),
): ReleaseInfo? {
    val tag = extractJsonString(json, "tag_name")?.trim().orEmpty()
    if (tag.isEmpty()) return null
    val body = extractJsonString(json, "body")?.trim().orEmpty()
    val htmlUrl = extractJsonString(json, "html_url").orEmpty()
    val apkUrlRegex = Regex(""""browser_download_url"\s*:\s*"([^"]+\.apk)"""", RegexOption.IGNORE_CASE)
    val allApkUrls = apkUrlRegex.findAll(json).map { it.groupValues[1] }.toList()
    val apkUrl = selectBestApkUrl(allApkUrls, supportedAbis)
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

fun selectBestApkUrl(urls: List<String>, supportedAbis: List<String>): String? {
    if (urls.isEmpty()) return null
    for (abi in supportedAbis) {
        val match = urls.firstOrNull { it.contains(abi, ignoreCase = true) }
        if (match != null) return match
    }
    return urls.firstOrNull { it.contains("universal", ignoreCase = true) } ?: urls.first()
}

interface AppUpdater {
    suspend fun checkLatestRelease(currentVersion: String): UpdateCheckResult
    suspend fun downloadApk(
        url: String,
        fileName: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> },
    ): Result<File>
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
                    val msg = "HTTP $code dari GitHub"
                    AppErrorLog.record("Updater", msg, extra = "URL: $url")
                    return@withContext UpdateCheckResult.Error(msg)
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val release = parseGitHubReleaseJson(body, Build.SUPPORTED_ABIS.toList())
                    ?: run {
                        val msg = "Format rilis GitHub tidak valid"
                        AppErrorLog.record("Updater", msg, extra = "URL: $url")
                        return@withContext UpdateCheckResult.Error(msg)
                    }
                if (isNewerVersion(currentVersion, release.versionName)) {
                    UpdateCheckResult.UpdateAvailable(release)
                } else {
                    UpdateCheckResult.UpToDate(currentVersion)
                }
            }.getOrElse { err ->
                val msg = err.message ?: "Gagal memeriksa pembaruan"
                AppErrorLog.record("Updater", msg, error = err)
                UpdateCheckResult.Error(msg)
            }
        }

    override suspend fun downloadApk(
        url: String,
        fileName: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): Result<File> =
        withContext(ioDispatcher) {
            runCatching {
                val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
                val outFile = File(updatesDir, fileName.ifBlank { "yourspec-update.apk" })
                val conn = openWithRedirects(url)
                val code = conn.responseCode
                if (code !in 200..299) {
                    error("HTTP $code saat mengunduh APK")
                }
                val totalBytes = conn.contentLengthLong
                onProgress(0L, totalBytes)
                try {
                    conn.inputStream.use { input ->
                        outFile.outputStream().use { output ->
                            val buffer = ByteArray(16 * 1024)
                            var downloaded = 0L
                            var lastReported = 0L
                            while (currentCoroutineContext().isActive) {
                                val read = input.read(buffer)
                                if (read <= 0) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                if (downloaded - lastReported >= 64 * 1024L || (totalBytes > 0 && downloaded >= totalBytes)) {
                                    onProgress(downloaded, totalBytes)
                                    lastReported = downloaded
                                }
                            }
                            onProgress(downloaded, totalBytes)
                        }
                    }
                } catch (err: Throwable) {
                    outFile.delete()
                    throw err
                } finally {
                    conn.disconnect()
                }
                outFile
            }.onFailure { err ->
                AppErrorLog.record(
                    tag = "UpdaterDownload",
                    message = err.message ?: err.javaClass.simpleName,
                    error = err,
                    extra = "URL: $url",
                )
            }
        }

    private fun openWithRedirects(initialUrl: String): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(5) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 120_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "YourSpec-Android")
                setRequestProperty("Accept-Encoding", "identity")
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) return conn
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return conn
            }
        }
        error("Terlalu banyak redirect saat mengunduh APK")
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
