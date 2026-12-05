package church.rlcf.versewallpaper.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

sealed class BackdropItem(
    open val id: String,
    open val title: String,
) {
    data class Bundled(
        override val id: String,
        override val title: String,
        val assetPath: String,
    ) : BackdropItem(id, title)

    data class CustomFile(
        override val id: String,
        override val title: String,
        val filePath: String,
    ) : BackdropItem(id, title)

    data class PackFile(
        override val id: String,
        override val title: String,
        val filePath: String,
    ) : BackdropItem(id, title)
}

class WallpaperCatalog(private val context: Context) {

    private val customDir: File
        get() = File(context.filesDir, "custom_wallpapers").apply { mkdirs() }

    fun bundledBackdrops(): List<BackdropItem.Bundled> = listOf(
        BackdropItem.Bundled("bundled:cosmos_01", "Indigo Nebula", "wallpapers/cosmos_01.webp"),
        BackdropItem.Bundled("bundled:cosmos_02", "Twilight Peaks", "wallpapers/cosmos_02.webp"),
        BackdropItem.Bundled("bundled:cosmos_03", "Golden Horizon", "wallpapers/cosmos_03.webp"),
        BackdropItem.Bundled("bundled:cosmos_04", "Mirror Lake", "wallpapers/cosmos_04.webp"),
        BackdropItem.Bundled("bundled:cosmos_05", "Canyon Dusk", "wallpapers/cosmos_05.webp"),
        BackdropItem.Bundled("bundled:cosmos_06", "Dawn Ridge", "wallpapers/cosmos_06.webp"),
        BackdropItem.Bundled("bundled:cosmos_07", "Cedar Aurora", "wallpapers/cosmos_07.webp"),
        BackdropItem.Bundled("bundled:cosmos_08", "Spiral Cosmos", "wallpapers/cosmos_08.webp"),
        BackdropItem.Bundled("bundled:cosmos_09", "Deep Fjord", "wallpapers/cosmos_09.webp"),
        BackdropItem.Bundled("bundled:cosmos_10", "Starlit Ocean", "wallpapers/cosmos_10.webp"),
        BackdropItem.Bundled("bundled:cosmos_11", "Amber Clouds", "wallpapers/cosmos_11.webp"),
        BackdropItem.Bundled("bundled:cosmos_12", "Emerald Sky", "wallpapers/cosmos_12.webp"),
    )

    fun customBackdrops(): List<BackdropItem.CustomFile> {
        val files = customDir.listFiles { f ->
            f.isFile && f.extension.lowercase() in setOf("webp", "jpg", "jpeg", "png")
        }?.sortedByDescending { it.lastModified() }.orEmpty()
        return files.mapIndexed { idx, file ->
            BackdropItem.CustomFile(
                id = "custom:${file.name}",
                title = "Photo ${idx + 1}",
                filePath = file.absolutePath,
            )
        }
    }

    fun downloadedPackBackdrops(): List<BackdropItem.PackFile> {
        val packsRoot = File(context.filesDir, "wallpapers")
        if (!packsRoot.exists()) return emptyList()
        val result = mutableListOf<BackdropItem.PackFile>()
        packsRoot.listFiles()?.filter { it.isDirectory && !it.name.startsWith(".") }?.sortedBy { it.name }
            ?.forEach { planDir ->
                planDir.listFiles { f -> f.isFile && f.extension.lowercase() == "webp" }
                    ?.sortedBy { it.name }
                    ?.forEach { file ->
                        result += BackdropItem.PackFile(
                            id = "pack:${planDir.name}/${file.name}",
                            title = "${planDir.name.replaceFirstChar { it.uppercase() }} ${file.nameWithoutExtension.take(2)}",
                            filePath = file.absolutePath,
                        )
                    }
            }
        return result
    }

    fun allBackdrops(): List<BackdropItem> =
        customBackdrops() + bundledBackdrops() + downloadedPackBackdrops()

    fun resolveBackdrop(backdropId: String?): BackdropItem {
        val all = allBackdrops()
        return all.firstOrNull { it.id == backdropId } ?: bundledBackdrops().first()
    }

    fun loadBitmap(item: BackdropItem, maxDim: Int = 1920): Bitmap? {
        return when (item) {
            is BackdropItem.Bundled -> runCatching {
                context.assets.open(item.assetPath).use { stream ->
                    decodeSampledFromBytes(stream.readBytes(), maxDim)
                }
            }.getOrNull()
            is BackdropItem.CustomFile -> decodeSampledFromFile(item.filePath, maxDim)
            is BackdropItem.PackFile -> decodeSampledFromFile(item.filePath, maxDim)
        }
    }

    suspend fun importCustomWallpaper(uri: Uri): BackdropItem.CustomFile? = withContext(Dispatchers.IO) {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return@withContext null
        val decoded = decodeSampledFromBytes(bytes, 1920) ?: return@withContext null
        val fileName = "user_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.webp"
        val dest = File(customDir, fileName)
        FileOutputStream(dest).use { out ->
            @Suppress("DEPRECATION")
            decoded.compress(Bitmap.CompressFormat.WEBP, 90, out)
        }
        decoded.recycle()
        BackdropItem.CustomFile(
            id = "custom:${dest.name}",
            title = "Custom Photo",
            filePath = dest.absolutePath,
        )
    }

    suspend fun deleteCustomWallpaper(id: String) = withContext(Dispatchers.IO) {
        if (!id.startsWith("custom:")) return@withContext
        val fileName = id.removePrefix("custom:")
        File(customDir, fileName).delete()
    }

    private fun decodeSampledFromFile(path: String, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        val sampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeFile(path, opts)
    }

    private fun decodeSampledFromBytes(bytes: ByteArray, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val sampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    }

    private fun computeInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        val largest = max(width, height)
        while (largest / inSampleSize > maxDim * 2) {
            inSampleSize *= 2
        }
        return inSampleSize.coerceAtLeast(1)
    }

    companion object {
        const val DEFAULT_BACKDROP_ID = "bundled:cosmos_01"
    }
}
