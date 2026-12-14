package com.mmdparsadev.cheghad.data.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.mmdparsadev.cheghad.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

@Serializable
data class GitHubRelease(
    @SerialName("tag_name") val tagName: String = "",
    @SerialName("name") val name: String? = null,
    @SerialName("body") val body: String? = null,
    @SerialName("prerelease") val prerelease: Boolean = false,
    @SerialName("html_url") val htmlUrl: String = "",
    @SerialName("assets") val assets: List<GitHubAsset> = emptyList()
)

@Serializable
data class GitHubAsset(
    @SerialName("name") val name: String = "",
    @SerialName("browser_download_url") val downloadUrl: String = ""
)

object UpdateManager {

    private val _pendingUpdateRelease = MutableStateFlow<GitHubRelease?>(null)
    val pendingUpdateRelease: StateFlow<GitHubRelease?> = _pendingUpdateRelease.asStateFlow()

    fun setPendingUpdate(release: GitHubRelease?) {
        _pendingUpdateRelease.value = release
    }

    private const val GITHUB_API_URL = "https://api.github.com/repos/mmdparsa-dev/Cheghad/releases"
    private val TRUSTED_DOWNLOAD_HOSTS = setOf(
        "github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
        "github-releases.githubusercontent.com"
    )

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun encodeRelease(release: GitHubRelease): String =
        json.encodeToString(GitHubRelease.serializer(), release)

    fun decodeRelease(jsonString: String): GitHubRelease? =
        runCatching { json.decodeFromString<GitHubRelease>(jsonString) }.getOrNull()

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun checkForUpdate(
        currentVersionName: String,
        downloadBeta: Boolean = false
    ): Result<GitHubRelease?> = withContext(Dispatchers.IO) {
        if (!BuildConfig.ENABLE_SELF_UPDATE) {
            return@withContext Result.success(null)
        }
        runCatching {
            val request = Request.Builder()
                .url(GITHUB_API_URL)
                .header("User-Agent", "Cheghad-App")
                .header("Accept", "application/vnd.github.v3+json")
                .build()

            val releases = client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@runCatching null
                val responseBody = response.body.string()
                if (responseBody.isEmpty()) return@runCatching null
                json.decodeFromString<List<GitHubRelease>>(responseBody)
            }
            if (releases.isEmpty()) return@runCatching null

            val candidates = if (downloadBeta) {
                releases
            } else {
                releases.filter { release ->
                    !release.prerelease &&
                            !(release.name?.contains("beta", ignoreCase = true) ?: false) &&
                            !(release.name?.contains("alpha", ignoreCase = true) ?: false) &&
                            !release.tagName.contains("beta", ignoreCase = true) &&
                            !release.tagName.contains("alpha", ignoreCase = true)
                }
            }

            val latestRelease =
                candidates.maxWithOrNull { a, b -> compareVersions(a.tagName, b.tagName) }
            if (latestRelease != null && isVersionNewer(
                    currentVersionName,
                    latestRelease.tagName
                )
            ) {
                latestRelease
            } else {
                null
            }
        }
    }

    fun isVersionNewer(currentVersion: String, latestTag: String): Boolean =
        compareVersions(latestTag, currentVersion) > 0

    private fun compareVersions(a: String, b: String): Int {
        val cleanA = cleanVersionString(a)
        val cleanB = cleanVersionString(b)
        if (cleanA.isEmpty() && cleanB.isEmpty()) return 0
        if (cleanA.isEmpty()) return -1
        if (cleanB.isEmpty()) return 1

        val partsA = cleanA.split(".").mapNotNull { it.toIntOrNull() }
        val partsB = cleanB.split(".").mapNotNull { it.toIntOrNull() }
        val maxLen = maxOf(partsA.size, partsB.size)
        for (i in 0 until maxLen) {
            val va = partsA.getOrElse(i) { 0 }
            val vb = partsB.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }

    private fun cleanVersionString(version: String): String {
        val trimmed = version.trim()
            .removePrefix("v")
            .removePrefix("V")
            .split("-")[0]
            .trim()
        return trimmed.filter { it.isDigit() || it == '.' }
    }

    private fun isTrustedDownloadUrl(url: String): Boolean {
        val parsed = url.toHttpUrlOrNull() ?: return false
        return parsed.scheme == "https" && parsed.host in TRUSTED_DOWNLOAD_HOSTS
    }

    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        if (!BuildConfig.ENABLE_SELF_UPDATE) {
            return@withContext Result.failure(UnsupportedOperationException("Self-update disabled in store flavor"))
        }
        if (!isTrustedDownloadUrl(downloadUrl)) {
            return@withContext Result.failure(SecurityException("Untrusted APK download URL"))
        }

        runCatching {
            val request = Request.Builder()
                .url(downloadUrl)
                .header("User-Agent", "Cheghad-App")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw Exception("HTTP ${response.code}")
                val body = response.body
                val contentLength = body.contentLength()

                val downloadDir =
                    context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.cacheDir
                if (!downloadDir.exists()) downloadDir.mkdirs()

                val apkFile = File(downloadDir, "cheghad_update.apk")
                if (apkFile.exists()) apkFile.delete()

                var totalBytesRead = 0L
                body.byteStream().use { inputStream ->
                    FileOutputStream(apkFile).use { outputStream ->
                        val buffer = ByteArray(8192)
                        var bytesRead: Int
                        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                            outputStream.write(buffer, 0, bytesRead)
                            totalBytesRead += bytesRead
                            if (contentLength > 0) {
                                onProgress(
                                    ((totalBytesRead * 100) / contentLength).toInt()
                                        .coerceIn(0, 100)
                                )
                            }
                        }
                        outputStream.flush()
                    }
                }

                if (totalBytesRead <= 0L || (contentLength > 0 && totalBytesRead != contentLength)) {
                    apkFile.delete()
                    throw IllegalStateException("Incomplete APK download ($totalBytesRead / $contentLength)")
                }

                if (!verifyApkMatchesInstalledSigner(context, apkFile)) {
                    apkFile.delete()
                    throw SecurityException("APK package or signature mismatch")
                }

                apkFile
            }
        }
    }

    private fun verifyApkMatchesInstalledSigner(context: Context, apkFile: File): Boolean {
        return try {
            val pm = context.packageManager
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                @Suppress("DEPRECATION")
                PackageManager.GET_SIGNATURES
            }
            val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, flags) ?: return false
            if (archiveInfo.packageName != context.packageName) return false

            val installedInfo = pm.getPackageInfo(context.packageName, flags)
            val archiveHashes = extractSignerDigests(archiveInfo)
            val installedHashes = extractSignerDigests(installedInfo)
            archiveHashes.isNotEmpty() && archiveHashes.any { it in installedHashes }
        } catch (_: Exception) {
            false
        }
    }

    private fun extractSignerDigests(info: PackageInfo): Set<String> {
        val signatures: Array<Signature>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo
            if (signingInfo == null) null
            else if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners
            else signingInfo.signingCertificateHistory
        } else {
            @Suppress("DEPRECATION")
            info.signatures
        }
        return signatures.orEmpty().map { sig ->
            MessageDigest.getInstance("SHA-256")
                .digest(sig.toByteArray())
                .joinToString("") { "%02x".format(it) }
        }.toSet()
    }

    fun installApk(context: Context, apkFile: File): Boolean {
        if (!BuildConfig.ENABLE_SELF_UPDATE) return false
        return try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openWebPage(context: Context, url: String) {
        val parsed = url.toHttpUrlOrNull() ?: return
        if (parsed.scheme != "https" && parsed.scheme != "http") return
        try {
            val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }
}
