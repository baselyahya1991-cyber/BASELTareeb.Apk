package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.core.samsung.SamsungThemeProjectGenerator
import com.example.data.model.DownloadRecord
import com.example.data.model.DownloadStatus
import com.example.data.model.ThemePackage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

class DownloadEngine(
    private val context: Context,
    private val repository: BaselRepository
) {
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    fun isOnWifi(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    fun getLocalFile(fileName: String): File =
        File(SamsungThemeProjectGenerator.packageDirectory(context), fileName)

    suspend fun downloadOrExportTheme(
        uid: String,
        theme: ThemePackage,
        wifiOnly: Boolean,
        onProgress: (Float) -> Unit = {}
    ): Result<DownloadRecord> = withContext(Dispatchers.IO) {
        val downloadId = "dl_${theme.id}_${System.currentTimeMillis()}"
        val hasRemotePackage = theme.packageUrl.startsWith("https://", ignoreCase = true)

        if (hasRemotePackage && wifiOnly && !isOnWifi()) {
            val errMsg = "Wi-Fi only download is enabled in Settings."
            repository.createDownloadRecord(
                uid = uid,
                downloadId = downloadId,
                theme = theme,
                fileName = "${theme.id}_v${theme.version}.zip",
                sizeBytes = (theme.sizeMb * 1024 * 1024).toLong(),
                sha256Expected = theme.packageSha256,
                status = DownloadStatus.FAILED
            )
            repository.updateDownloadRecord(
                uid = uid,
                downloadId = downloadId,
                downloadedBytes = 0L,
                sha256Actual = null,
                verified = false,
                status = DownloadStatus.FAILED,
                errorMessage = errMsg
            )
            return@withContext Result.failure(IllegalStateException(errMsg))
        }

        if (!hasRemotePackage) {
            return@withContext try {
                onProgress(0.2f)
                val bundle = SamsungThemeProjectGenerator.generateStudioProjectBundle(context, theme)
                onProgress(0.75f)
                repository.createDownloadRecord(
                    uid = uid,
                    downloadId = downloadId,
                    theme = theme,
                    fileName = bundle.fileName,
                    sizeBytes = bundle.sizeBytes,
                    sha256Expected = bundle.sha256,
                    status = DownloadStatus.COMPLETED
                )
                repository.updateDownloadRecord(
                    uid = uid,
                    downloadId = downloadId,
                    downloadedBytes = bundle.sizeBytes,
                    sha256Actual = bundle.sha256,
                    verified = true,
                    status = DownloadStatus.VERIFIED
                )
                repository.incrementThemeDownloadCount(theme.id)
                onProgress(1f)
                Result.success(
                    DownloadRecord(
                        id = downloadId,
                        userId = uid,
                        themeId = theme.id,
                        themeTitle = theme.titleEn,
                        version = theme.version,
                        fileName = bundle.fileName,
                        sizeBytes = bundle.sizeBytes,
                        downloadedBytes = bundle.sizeBytes,
                        sha256Expected = bundle.sha256,
                        sha256Actual = bundle.sha256,
                        verified = true,
                        status = DownloadStatus.VERIFIED.name
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        val remoteFileName = "${theme.id}_v${theme.version}.zip"
        val destFile = getLocalFile(remoteFileName)
        val expectedBytes = (theme.sizeMb * 1024 * 1024).toLong()

        repository.createDownloadRecord(
            uid = uid,
            downloadId = downloadId,
            theme = theme,
            fileName = remoteFileName,
            sizeBytes = expectedBytes,
            sha256Expected = theme.packageSha256,
            status = DownloadStatus.DOWNLOADING
        )

        return@withContext try {
            val request = Request.Builder().url(theme.packageUrl).build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("HTTP ${response.code}: Failed to download package")
                }
                val body = response.body ?: throw IllegalStateException("Empty response body")
                val total = body.contentLength().takeIf { it > 0 } ?: expectedBytes
                val digest = MessageDigest.getInstance("SHA-256")
                var downloaded = 0L

                body.byteStream().use { input ->
                    FileOutputStream(destFile).use { output ->
                        val buffer = ByteArray(8192)
                        var read = input.read(buffer)
                        while (read != -1) {
                            output.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            downloaded += read
                            if (total > 0) {
                                onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                            }
                            read = input.read(buffer)
                        }
                    }
                }

                val actualHash = digest.digest().joinToString("") { "%02x".format(it) }
                val hashMatches = theme.packageSha256.isBlank() ||
                    theme.packageSha256.equals(actualHash, ignoreCase = true)

                val finalStatus = if (hashMatches) DownloadStatus.VERIFIED else DownloadStatus.FAILED
                val errMsg = if (hashMatches) null else "SHA-256 checksum mismatch!"

                repository.updateDownloadRecord(
                    uid = uid,
                    downloadId = downloadId,
                    downloadedBytes = downloaded,
                    sha256Actual = actualHash,
                    verified = hashMatches,
                    status = finalStatus,
                    errorMessage = errMsg
                )

                if (hashMatches) {
                    repository.incrementThemeDownloadCount(theme.id)
                    Result.success(
                        DownloadRecord(
                            id = downloadId,
                            userId = uid,
                            themeId = theme.id,
                            themeTitle = theme.titleEn,
                            version = theme.version,
                            fileName = remoteFileName,
                            sizeBytes = downloaded,
                            downloadedBytes = downloaded,
                            sha256Expected = theme.packageSha256,
                            sha256Actual = actualHash,
                            verified = true,
                            status = DownloadStatus.VERIFIED.name
                        )
                    )
                } else {
                    destFile.delete()
                    Result.failure(SecurityException(errMsg))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            repository.updateDownloadRecord(
                uid = uid,
                downloadId = downloadId,
                downloadedBytes = 0L,
                sha256Actual = null,
                verified = false,
                status = DownloadStatus.FAILED,
                errorMessage = e.localizedMessage ?: "Download failed"
            )
            Result.failure(e)
        }
    }

    suspend fun verifyLocalIntegrity(uid: String, record: DownloadRecord): Result<Boolean> =
        withContext(Dispatchers.IO) {
            val file = getLocalFile(record.fileName)
            if (!file.exists()) {
                repository.updateDownloadRecord(
                    uid = uid,
                    downloadId = record.id,
                    downloadedBytes = record.downloadedBytes,
                    sha256Actual = null,
                    verified = false,
                    status = DownloadStatus.FAILED,
                    errorMessage = "Local package file missing"
                )
                return@withContext Result.success(false)
            }
            val actualHash = SamsungThemeProjectGenerator.computeSha256(file)
            val valid = record.sha256Expected.isBlank() ||
                record.sha256Expected.equals(actualHash, ignoreCase = true)
            repository.updateDownloadRecord(
                uid = uid,
                downloadId = record.id,
                downloadedBytes = file.length(),
                sha256Actual = actualHash,
                verified = valid,
                status = if (valid) DownloadStatus.VERIFIED else DownloadStatus.FAILED,
                errorMessage = if (valid) null else "SHA-256 verification failed"
            )
            Result.success(valid)
        }
}
