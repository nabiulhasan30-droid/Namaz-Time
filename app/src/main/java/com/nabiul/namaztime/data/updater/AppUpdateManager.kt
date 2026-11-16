package com.nabiul.namaztime.data.updater

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class GitHubAsset(
    @SerializedName("name") val name: String = "",
    @SerializedName("browser_download_url") val browserDownloadUrl: String = "",
    @SerializedName("size") val size: Long = 0L
)

data class GitHubReleaseResponse(
    @SerializedName("tag_name") val tagName: String = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("body") val body: String = "",
    @SerializedName("published_at") val publishedAt: String = "",
    @SerializedName("assets") val assets: List<GitHubAsset> = emptyList()
)

data class UpdateInfo(
    val hasUpdate: Boolean,
    val latestVersion: String,
    val currentVersion: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val downloadUrl: String,
    val fileSize: Long,
    val publishedAt: String
)

class AppUpdateManager(private val context: Context) {
    private val gson = Gson()

    fun getCurrentVersionName(): String {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            pInfo.versionName ?: "v56"
        } catch (_: Exception) {
            "v56"
        }
    }

    fun getCurrentVersionCode(): Long {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode.toLong()
            }
        } catch (_: Exception) {
            1056L
        }
    }

    suspend fun checkForUpdates(): Result<UpdateInfo> = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val currentVer = getCurrentVersionName()
            val currentCode = getCurrentVersionCode()
            val url = URL(LATEST_RELEASE_API_URL)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10000
                readTimeout = 10000
                useCaches = false
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "NamazTime-Android-App")
            }

            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_OK) {
                val json = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                val release = gson.fromJson(json, GitHubReleaseResponse::class.java)

                val latestTag = release.tagName.trim()
                val apkAsset = release.assets.find { it.name.endsWith(".apk", ignoreCase = true) }
                    ?: release.assets.firstOrNull()

                val downloadUrl = apkAsset?.browserDownloadUrl ?: ""
                val fileSize = apkAsset?.size ?: 0L

                val isNewer = isNewerVersion(currentVer, currentCode, latestTag)

                val displayCurrent = if (currentVer.startsWith("v", ignoreCase = true)) currentVer else "v$currentVer"
                val info = UpdateInfo(
                    hasUpdate = isNewer && downloadUrl.isNotBlank(),
                    latestVersion = latestTag,
                    currentVersion = displayCurrent,
                    releaseTitle = if (release.name.isNotBlank()) release.name else latestTag,
                    releaseNotes = release.body,
                    downloadUrl = downloadUrl,
                    fileSize = fileSize,
                    publishedAt = release.publishedAt
                )

                Result.success(info)
            } else if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                Result.failure(Exception("এখনও কোনো প্রকাশিত আপডেট পাওয়া যায়নি (HTTP 404)"))
            } else {
                Result.failure(Exception("GitHub API এর ত্রুটি: কোড $code"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun downloadApk(
        downloadUrl: String,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        var currentConn: HttpURLConnection? = null
        try {
            val destDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.cacheDir
            if (!destDir.exists()) {
                destDir.mkdirs()
            }
            val destFile = File(destDir, "NamazTime_Update.apk")
            if (destFile.exists()) {
                destFile.delete()
            }

            var currentUrl = downloadUrl
            var responseCode = 0
            var redirects = 0

            while (redirects < 5) {
                currentConn?.disconnect()
                val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = 15000
                    readTimeout = 30000
                    useCaches = false
                    setRequestProperty("User-Agent", "NamazTime-Android-App")
                }
                currentConn = conn
                responseCode = conn.responseCode

                if (responseCode == HttpURLConnection.HTTP_MOVED_PERM ||
                    responseCode == HttpURLConnection.HTTP_MOVED_TEMP ||
                    responseCode == HttpURLConnection.HTTP_SEE_OTHER ||
                    responseCode == 307 ||
                    responseCode == 308
                ) {
                    val location = conn.getHeaderField("Location")
                    if (location.isNullOrBlank()) break
                    currentUrl = URL(URL(currentUrl), location).toString()
                    redirects++
                } else {
                    break
                }
            }

            val finalConn = currentConn ?: return@withContext Result.failure(Exception("কানেকশন ব্যর্থ হয়েছে"))
            if (responseCode !in 200..299) {
                return@withContext Result.failure(Exception("ডাউনলোড ব্যর্থ হয়েছে (HTTP $responseCode)"))
            }

            val totalBytes = finalConn.contentLengthLong
            var downloadedBytes = 0L
            var lastReportedProgress = -1f

            finalConn.inputStream.use { input ->
                FileOutputStream(destFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var bytesRead: Int
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        downloadedBytes += bytesRead
                        if (totalBytes > 0) {
                            val progress = (downloadedBytes.toFloat() / totalBytes).coerceIn(0f, 1f)
                            if (progress - lastReportedProgress >= 0.02f || progress >= 1f) {
                                lastReportedProgress = progress
                                withContext(Dispatchers.Main) {
                                    onProgress(progress)
                                }
                            }
                        }
                    }
                    output.flush()
                }
            }

            if (downloadedBytes <= 0L || !destFile.exists()) {
                return@withContext Result.failure(Exception("ডাউনলোড করা APK ফাইলটি খালি"))
            }

            withContext(Dispatchers.Main) {
                onProgress(1f)
            }
            Result.success(destFile)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            currentConn?.disconnect()
        }
    }

    fun installApk(file: File) {
        if (!file.exists()) {
            Toast.makeText(context, "ত্রুটি: ডাউনলোড করা APK ফাইল পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
            return
        }

        // On Android 8.0+ (Oreo), check unknown source install permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!context.packageManager.canRequestPackageInstalls()) {
                Toast.makeText(context, "অ্যাপ আপডেট দিতে Namaz Time-কে পারমিশন দিন", Toast.LENGTH_LONG).show()
                val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return
            }
        }

        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "ইনস্টলার চালু করতে ব্যর্থ: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    companion object {
        const val LATEST_RELEASE_API_URL =
            "https://api.github.com/repos/nabiulhasan30-droid/Namaz-Time-Releases/releases/latest"

        fun formatFileSize(bytes: Long): String {
            if (bytes <= 0) return "আকার অজানা"
            val mb = bytes.toDouble() / (1024 * 1024)
            return String.format("%.2f MB", mb)
        }

        fun parseVersion(versionStr: String): List<Int> {
            val clean = versionStr.trim()
                .removePrefix("v")
                .removePrefix("V")
            return clean.split(".", "-", "_", " ").mapNotNull { segment ->
                segment.filter { it.isDigit() }.toIntOrNull()
            }
        }

        fun isNewerVersion(currentStr: String, currentCode: Long, latestStr: String): Boolean {
            val cleanCurrent = currentStr.trim().removePrefix("v").removePrefix("V")
            val cleanLatest = latestStr.trim().removePrefix("v").removePrefix("V")

            // Exact match (e.g. "56" == "56" or "1.2.7" == "1.2.7")
            if (cleanCurrent.equals(cleanLatest, ignoreCase = true)) {
                return false
            }

            val currentParts = parseVersion(currentStr)
            val latestParts = parseVersion(latestStr)

            if (latestParts.isEmpty()) return false
            if (currentParts.isEmpty()) return true

            // If latest release tag is a run number like "v55" or "v56" (single number)
            if (latestParts.size == 1) {
                val latestRunNum = latestParts[0]

                // If current app is also a single number like "v56"
                if (currentParts.size == 1) {
                    return latestRunNum > currentParts[0]
                }

                // If current app has semantic version like "1.2.7" or "1.2.6":
                // In Namaz Time, v55 was the build for version 1.2.7 (code 118).
                // Any tag <= 55 is already installed!
                if (latestRunNum <= 55) {
                    return false
                }

                // If currentCode is 1000 + runNum, compare run numbers directly:
                if (currentCode >= 1000) {
                    val currentRunNum = (currentCode - 1000).toInt()
                    return latestRunNum > currentRunNum
                }

                // Otherwise compare against base 55
                return latestRunNum > 55
            }

            // If both are semantic versions (e.g. [1, 2, 7] vs [1, 2, 8])
            val maxLen = maxOf(currentParts.size, latestParts.size)
            for (i in 0 until maxLen) {
                val c = currentParts.getOrElse(i) { 0 }
                val l = latestParts.getOrElse(i) { 0 }
                if (l > c) return true
                if (l < c) return false
            }

            return false
        }
    }
}
