package com.ehsaan.play.core.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.ehsaan.play.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseUpdateInfo(
    val versionTag: String,
    val apkDownloadUrl: String,
    val releaseNotes: String,
    val releasePageUrl: String = "https://github.com/ehsaanullah0/ehsaanplay-native/releases/latest"
)

object AppUpdater {
    private const val RELEASES_API =
        "https://api.github.com/repos/ehsaanullah0/ehsaanplay-native/releases/latest"

    val showUpdateScreen = androidx.compose.runtime.mutableStateOf(false)

    suspend fun checkForUpdate(): ReleaseUpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(RELEASES_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                connectTimeout = 8000
                readTimeout = 8000
            }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return@runCatching null
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val json = JSONObject(body)
            val tag = json.optString("tag_name", "").trim()
            val notes = json.optString("body", "").trim()
            if (tag.isBlank() || !isNewerVersion(tag, BuildConfig.VERSION_NAME)) {
                return@runCatching null
            }

            val assets = json.optJSONArray("assets") ?: return@runCatching null
            var apkUrl: String? = null
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.optString("name", "")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url", "")
                    break
                }
            }
            if (apkUrl.isNullOrBlank()) return@runCatching null
            val htmlUrl = json.optString(
                "html_url",
                "https://github.com/ehsaanullah0/ehsaanplay-native/releases/latest"
            )
            ReleaseUpdateInfo(
                versionTag = tag,
                apkDownloadUrl = apkUrl,
                releaseNotes = notes,
                releasePageUrl = htmlUrl
            )
        }.getOrNull()
    }

    suspend fun downloadAndInstall(
        context: Context,
        downloadUrl: String,
        onProgress: (Float) -> Unit = {},
        onError: (String) -> Unit
    ) = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val apkFile = File(updatesDir, "ehsaanplay-update.apk")
            if (apkFile.exists()) apkFile.delete()

            val conn = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15000
                readTimeout = 30000
            }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                throw IllegalStateException("Download failed (HTTP ${conn.responseCode})")
            }
            val totalBytes = conn.contentLengthLong.coerceAtLeast(1L)
            var downloaded = 0L
            conn.inputStream.use { input ->
                FileOutputStream(apkFile).use { output ->
                    val buffer = ByteArray(8192)
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        downloaded += read
                        val progress = (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                        withContext(Dispatchers.Main) {
                            onProgress(progress)
                        }
                    }
                }
            }
            conn.disconnect()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            withContext(Dispatchers.Main) {
                context.startActivity(intent)
            }
        }.onFailure { err ->
            withContext(Dispatchers.Main) {
                onError(err.message ?: "Update failed")
            }
        }
    }

    private fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
        val remote = remoteTag.removePrefix("v").removePrefix("V").split(".").map { it.toIntOrNull() ?: 0 }
        val local = currentVersion.removePrefix("v").removePrefix("V").split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(remote.size, local.size)
        for (i in 0 until maxLen) {
            val r = remote.getOrElse(i) { 0 }
            val l = local.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }
}
