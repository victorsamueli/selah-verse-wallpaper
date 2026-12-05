package church.rlcf.versewallpaper.data

import android.content.Context
import church.rlcf.versewallpaper.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.concurrent.TimeUnit
import java.util.zip.ZipInputStream

sealed interface DownloadState {
    data object Idle : DownloadState
    data class Downloading(val progress: Float, val message: String) : DownloadState
    data class Completed(val planId: PlanId, val fileCount: Int) : DownloadState
    data class Error(val message: String) : DownloadState
}

class PlanPackageManager(
    private val context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build(),
) {

    fun planDirectory(planId: PlanId): File =
        File(context.filesDir, "wallpapers/${planId.slug}")

    fun resolveBackdropFile(planId: PlanId, assetFileName: String): File? {
        val file = File(planDirectory(planId), assetFileName)
        return file.takeIf { it.exists() && it.length() > 0L }
    }

    fun isPlanDownloaded(plan: PlanData): Boolean {
        if (plan.isCustom) return false
        val dir = planDirectory(PlanId.fromSlug(plan.id))
        if (!dir.exists()) return false
        return plan.verses.all { verse ->
            verse.assetFileName.isNotBlank() && File(dir, verse.assetFileName).let { it.exists() && it.length() > 0L }
        }
    }

    fun downloadedBytes(planId: PlanId): Long {
        val dir = planDirectory(planId)
        if (!dir.exists()) return 0L
        return dir.listFiles()?.sumOf { if (it.isFile) it.length() else 0L } ?: 0L
    }

    suspend fun deletePlanPackage(planId: PlanId) = withContext(Dispatchers.IO) {
        planDirectory(planId).deleteRecursively()
    }

    fun downloadPlanPackage(
        plan: PlanData,
        baseUrl: String = BuildConfig.ASSET_BASE_URL,
    ): Flow<DownloadState> = flow {
        val planId = PlanId.fromSlug(plan.id)
        val cleanBase = baseUrl.trimEnd('/')
        if (cleanBase.isBlank() || cleanBase.contains("YOUR_GITHUB_USERNAME")) {
            emit(
                DownloadState.Error(
                    "GitHub repository URL is not configured yet. Set ASSET_BASE_URL in gradle.properties."
                )
            )
            return@flow
        }

        val zipUrl = "$cleanBase/packages/${planId.slug}-2026.zip"
        emit(DownloadState.Downloading(0.02f, "Connecting to GitHub…"))

        val tempZip = File(context.cacheDir, "${planId.slug}-2026.zip.tmp")
        val tempExtractDir = File(context.filesDir, "wallpapers/.tmp_${planId.slug}")

        try {
            val request = Request.Builder().url(zipUrl).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    emit(DownloadState.Error("Download failed (HTTP ${response.code}). Check repo URL."))
                    return@flow
                }
                val body = response.body ?: run {
                    emit(DownloadState.Error("Empty response body from server."))
                    return@flow
                }
                val totalBytes = body.contentLength()
                var downloaded = 0L
                body.byteStream().use { input ->
                    FileOutputStream(tempZip).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val progress = if (totalBytes > 0L) {
                                (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0.05f, 0.85f)
                            } else {
                                0.45f
                            }
                            emit(
                                DownloadState.Downloading(
                                    progress = progress,
                                    message = "Downloading ${downloaded / 1024} KB…",
                                )
                            )
                        }
                    }
                }
            }

            emit(DownloadState.Downloading(0.90f, "Extracting wallpapers…"))
            tempExtractDir.deleteRecursively()
            tempExtractDir.mkdirs()

            val extractedCount = tempZip.inputStream().use { fis ->
                extractZipSafely(fis, tempExtractDir)
            }

            val finalDir = planDirectory(planId)
            finalDir.parentFile?.mkdirs()
            finalDir.deleteRecursively()
            if (!tempExtractDir.renameTo(finalDir)) {
                tempExtractDir.copyRecursively(finalDir, overwrite = true)
                tempExtractDir.deleteRecursively()
            }

            emit(DownloadState.Completed(planId, extractedCount))
        } catch (t: Throwable) {
            tempExtractDir.deleteRecursively()
            emit(DownloadState.Error(t.message ?: "Failed to download package"))
        } finally {
            tempZip.delete()
        }
    }.flowOn(Dispatchers.IO)

    companion object {
        /**
         * Extracts entries from [zipInput] into [destDir], throwing [SecurityException]
         * if any entry attempts Zip-Slip path traversal outside [destDir].
         */
        fun extractZipSafely(zipInput: InputStream, destDir: File): Int {
            destDir.mkdirs()
            val canonicalDest = destDir.canonicalPath + File.separator
            var count = 0
            ZipInputStream(zipInput).use { zis ->
                while (true) {
                    val entry = zis.nextEntry ?: break
                    val outFile = File(destDir, entry.name)
                    val canonicalOut = outFile.canonicalPath
                    if (!canonicalOut.startsWith(canonicalDest)) {
                        throw SecurityException("Blocked unsafe zip entry: ${entry.name}")
                    }
                    if (entry.isDirectory) {
                        outFile.mkdirs()
                    } else {
                        outFile.parentFile?.mkdirs()
                        FileOutputStream(outFile).use { fos ->
                            zis.copyTo(fos)
                        }
                        count++
                    }
                    zis.closeEntry()
                }
            }
            return count
        }
    }
}
