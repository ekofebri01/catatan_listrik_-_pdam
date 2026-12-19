package com.example.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

/**
 * Metadata rilis dari file statis version.json pada branch main GitHub (tanpa REST API).
 */
data class RemoteUpdateInfo(
    val versionCode: Int = 0,
    val versionName: String = "",
    val releaseDate: String = "",
    val apkUrl: String = "",
    val changelog: List<String> = emptyList(),
    val isMandatory: Boolean = false
)

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data class UpToDate(val checkedAtLabel: String) : UpdateUiState
    data class UpdateAvailable(val info: RemoteUpdateInfo) : UpdateUiState
    data class Downloading(
        val info: RemoteUpdateInfo,
        val percent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateUiState

    data class ReadyToInstall(
        val info: RemoteUpdateInfo,
        val apkFile: File,
        val needsInstallPermission: Boolean
    ) : UpdateUiState

    data class Error(
        val message: String,
        val fallbackUrl: String = AppUpdateManager.RELEASES_PAGE_URL
    ) : UpdateUiState
}

/**
 * Pengelola pembaruan aplikasi in-app berbasis raw GitHub version.json (tanpa GitHub API).
 * Menggunakan OkHttp + Gson yang sudah tersedia di proyek tanpa library tambahan.
 */
class AppUpdateManager(private val context: Context) {

    private val gson = Gson()
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val updatesDir: File
        get() = File(context.cacheDir, UPDATES_SUBDIR).apply {
            if (!exists()) mkdirs()
        }

    suspend fun checkForUpdate(): UpdateUiState = withContext(Dispatchers.IO) {
        try {
            // Parameter waktu singkat agar cache CDN GitHub raw tidak menahan versi lama
            val requestUrl = "$VERSION_JSON_URL?t=${System.currentTimeMillis()}"
            val request = Request.Builder()
                .url(requestUrl)
                .header("Cache-Control", "no-cache")
                .build()

            httpClient.newCall(request).execute().use { response ->
                when {
                    response.code == 404 -> {
                        return@withContext UpdateUiState.Error(
                            message = "File version.json belum ditemukan di repositori GitHub (404). Pastikan file sudah diunggah ke branch main dan repositori bersifat publik.",
                            fallbackUrl = RELEASES_PAGE_URL
                        )
                    }
                    response.code == 401 || response.code == 403 -> {
                        return@withContext UpdateUiState.Error(
                            message = "Akses ke repositori GitHub ditolak (${response.code}). Pastikan repositori atau tautan raw dapat diakses publik.",
                            fallbackUrl = RELEASES_PAGE_URL
                        )
                    }
                    !response.isSuccessful -> {
                        return@withContext UpdateUiState.Error(
                            message = "Gagal memeriksa pembaruan (HTTP ${response.code}). Silakan coba lagi nanti.",
                            fallbackUrl = RELEASES_PAGE_URL
                        )
                    }
                }

                val bodyString = response.body?.string()?.trim().orEmpty()
                if (bodyString.isEmpty()) {
                    return@withContext UpdateUiState.Error(
                        message = "Isi version.json kosong atau tidak dapat dibaca.",
                        fallbackUrl = RELEASES_PAGE_URL
                    )
                }

                val info = gson.fromJson(bodyString, RemoteUpdateInfo::class.java)
                if (info == null || info.versionCode <= 0 || info.versionName.isBlank()) {
                    return@withContext UpdateUiState.Error(
                        message = "Format version.json tidak valid. Pastikan versionCode (> 0) dan versionName terisi.",
                        fallbackUrl = RELEASES_PAGE_URL
                    )
                }

                if (info.versionCode > BuildConfig.VERSION_CODE) {
                    if (!info.apkUrl.startsWith("https://", ignoreCase = true)) {
                        return@withContext UpdateUiState.Error(
                            message = "Tautan apkUrl pada version.json tidak valid (wajib menggunakan HTTPS).",
                            fallbackUrl = RELEASES_PAGE_URL
                        )
                    }
                    UpdateUiState.UpdateAvailable(info)
                } else {
                    val nowLabel = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
                    UpdateUiState.UpToDate(checkedAtLabel = nowLabel)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: UnknownHostException) {
            UpdateUiState.Error("Tidak ada koneksi internet. Periksa jaringan Anda lalu coba lagi.")
        } catch (e: SocketTimeoutException) {
            UpdateUiState.Error("Koneksi ke GitHub melebihi batas waktu. Coba lagi beberapa saat.")
        } catch (e: JsonSyntaxException) {
            UpdateUiState.Error("Format JSON pembaruan tidak sesuai standar. Periksa struktur version.json di GitHub.")
        } catch (e: IOException) {
            UpdateUiState.Error("Gagal terhubung ke server GitHub: ${e.localizedMessage ?: "kesalahan jaringan"}")
        } catch (e: Exception) {
            UpdateUiState.Error("Terjadi kesalahan saat memeriksa pembaruan: ${e.localizedMessage ?: "tidak diketahui"}")
        }
    }

    suspend fun downloadApk(
        info: RemoteUpdateInfo,
        onProgress: (percent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        if (!info.apkUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext Result.failure(IllegalArgumentException("Tautan APK harus menggunakan HTTPS."))
        }

        // Bersihkan file APK lama agar cache tetap hemat ruang
        val targetFile = File(updatesDir, APK_FILE_NAME)
        val tempFile = File(updatesDir, "$APK_FILE_NAME.part")
        if (tempFile.exists()) tempFile.delete()
        if (targetFile.exists()) targetFile.delete()

        try {
            val request = Request.Builder()
                .url(info.apkUrl)
                .header("Accept", "application/vnd.android.package-archive, application/octet-stream, */*")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IOException("Gagal mengunduh APK (HTTP ${response.code}). Periksa tautan rilis APK di GitHub.")
                    )
                }

                val body = response.body
                    ?: return@withContext Result.failure(IOException("Respons file APK kosong dari server."))

                val totalBytes = body.contentLength()
                var downloadedBytes = 0L
                var lastReportedPercent = -1

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var readCount: Int
                        while (input.read(buffer).also { readCount = it } != -1) {
                            coroutineContext.ensureActive()
                            output.write(buffer, 0, readCount)
                            downloadedBytes += readCount

                            val percent = if (totalBytes > 0L) {
                                ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            } else {
                                -1
                            }

                            if (percent != lastReportedPercent || totalBytes <= 0L) {
                                lastReportedPercent = percent
                                val safePercent = percent.coerceAtLeast(0)
                                val safeDownloaded = downloadedBytes
                                withContext(Dispatchers.Main) {
                                    onProgress(safePercent, safeDownloaded, totalBytes)
                                }
                            }
                        }
                        output.flush()
                    }
                }

                if (tempFile.length() <= 0L) {
                    tempFile.delete()
                    return@withContext Result.failure(IOException("File APK yang diunduh kosong."))
                }

                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }

                Result.success(targetFile)
            }
        } catch (e: CancellationException) {
            tempFile.delete()
            throw e
        } catch (e: Exception) {
            tempFile.delete()
            Result.failure(e)
        }
    }

    fun canRequestPackageInstalls(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    /**
     * Memicu pemasang sistem Android melalui FileProvider aman tanpa izin penyimpanan luas.
     * Mengembalikan false jika izin "Install aplikasi tidak dikenal" belum diaktifkan pada Android 8+.
     */
    fun launchApkInstaller(apkFile: File): Result<Boolean> {
        if (!apkFile.exists() || apkFile.length() <= 0L) {
            return Result.failure(IOException("File APK tidak ditemukan. Silakan unduh ulang."))
        }

        if (!canRequestPackageInstalls()) {
            return Result.success(false)
        }

        return try {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.updateprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun openUrlInBrowser(url: String = RELEASES_PAGE_URL) {
        val safeUrl = if (url.startsWith("https://", ignoreCase = true)) url else RELEASES_PAGE_URL
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    companion object {
        const val REPO_OWNER = "ekofebri01"
        const val REPO_NAME = "catatan_listrik_-_pdam"
        const val VERSION_JSON_URL =
            "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/main/version.json"
        const val RELEASES_PAGE_URL =
            "https://github.com/$REPO_OWNER/$REPO_NAME/releases/latest"

        private const val UPDATES_SUBDIR = "updates"
        private const val APK_FILE_NAME = "listrik-pdam-update.apk"

        fun formatMegabytes(bytes: Long): String {
            if (bytes <= 0L) return "0.0 MB"
            val mb = bytes / (1024.0 * 1024.0)
            return String.format(Locale("id", "ID"), "%.1f MB", mb)
        }
    }
}
