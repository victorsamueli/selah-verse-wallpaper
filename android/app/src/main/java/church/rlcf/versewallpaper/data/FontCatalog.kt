package church.rlcf.versewallpaper.data

import android.content.Context
import android.graphics.Typeface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class FontSpec(
    val id: String,
    val label: String,
    val isBuiltIn: Boolean,
    val fallbackFamily: String,
    val fallbackStyle: Int = Typeface.NORMAL,
    val downloadUrl: String? = null,
    val sizeLabel: String = "",
)

object FontCatalog {

    val allFonts: List<FontSpec> = listOf(
        FontSpec("sans", "Modern Sans", true, "sans-serif-medium", Typeface.NORMAL),
        FontSpec("serif", "Editorial Serif", true, "serif", Typeface.NORMAL),
        FontSpec("display", "Bold Display", true, "sans-serif-condensed", Typeface.BOLD),
        FontSpec("mono", "Minimal Mono", true, "monospace", Typeface.NORMAL),
        FontSpec("light", "Airy Light", true, "sans-serif-light", Typeface.NORMAL),
        FontSpec("casual", "Casual Hand", true, "casual", Typeface.NORMAL),
        FontSpec(
            id = "spectral",
            label = "Spectral",
            isBuiltIn = false,
            fallbackFamily = "serif",
            downloadUrl = "https://raw.githubusercontent.com/google/fonts/main/ofl/spectral/Spectral-Regular.ttf",
            sizeLabel = "255 KB",
        ),
        FontSpec(
            id = "shrikhand",
            label = "Shrikhand",
            isBuiltIn = false,
            fallbackFamily = "serif",
            fallbackStyle = Typeface.BOLD_ITALIC,
            downloadUrl = "https://raw.githubusercontent.com/google/fonts/main/ofl/shrikhand/Shrikhand-Regular.ttf",
            sizeLabel = "216 KB",
        ),
        FontSpec(
            id = "playfair",
            label = "Playfair Display",
            isBuiltIn = false,
            fallbackFamily = "serif",
            downloadUrl = "https://raw.githubusercontent.com/google/fonts/main/ofl/playfairdisplay/PlayfairDisplay%5Bwght%5D.ttf",
            sizeLabel = "294 KB",
        ),
        FontSpec(
            id = "allura",
            label = "Allura",
            isBuiltIn = false,
            fallbackFamily = "cursive",
            downloadUrl = "https://raw.githubusercontent.com/google/fonts/main/ofl/allura/Allura-Regular.ttf",
            sizeLabel = "241 KB",
        ),
        FontSpec(
            id = "lora",
            label = "Lora",
            isBuiltIn = false,
            fallbackFamily = "serif",
            downloadUrl = "https://raw.githubusercontent.com/google/fonts/main/ofl/lora/Lora%5Bwght%5D.ttf",
            sizeLabel = "207 KB",
        ),
        FontSpec(
            id = "cinzel",
            label = "Cinzel",
            isBuiltIn = false,
            fallbackFamily = "serif",
            downloadUrl = "https://raw.githubusercontent.com/google/fonts/main/ofl/cinzel/Cinzel%5Bwght%5D.ttf",
            sizeLabel = "123 KB",
        ),
        FontSpec(
            id = "cormorant",
            label = "Cormorant Garamond",
            isBuiltIn = false,
            fallbackFamily = "serif",
            downloadUrl = "https://raw.githubusercontent.com/google/fonts/main/ofl/cormorantgaramond/CormorantGaramond%5Bwght%5D.ttf",
            sizeLabel = "1.1 MB",
        ),
        FontSpec(
            id = "dancing_script",
            label = "Dancing Script",
            isBuiltIn = false,
            fallbackFamily = "cursive",
            downloadUrl = "https://raw.githubusercontent.com/google/fonts/main/ofl/dancingscript/DancingScript%5Bwght%5D.ttf",
            sizeLabel = "131 KB",
        ),
    )

    fun findById(fontId: String?): FontSpec =
        allFonts.firstOrNull { it.id == fontId } ?: allFonts.first()

    private fun fontsDir(context: Context): File =
        File(context.filesDir, "fonts").apply { mkdirs() }

    fun fontFile(context: Context, fontId: String): File =
        File(fontsDir(context), "$fontId.ttf")

    fun isAvailableOffline(context: Context, spec: FontSpec): Boolean =
        spec.isBuiltIn || fontFile(context, spec.id).let { it.exists() && it.length() > 1024L }

    fun downloadedFontIds(context: Context): Set<String> =
        allFonts.filter { !it.isBuiltIn && isAvailableOffline(context, it) }
            .map { it.id }
            .toSet()

    fun resolveTypeface(context: Context?, style: StudioStyle): Typeface {
        val spec = findById(style.fontId)
        if (context != null && !spec.isBuiltIn) {
            val file = fontFile(context, spec.id)
            if (file.exists() && file.length() > 1024L) {
                runCatching { return Typeface.createFromFile(file) }
            }
        }
        return Typeface.create(spec.fallbackFamily, spec.fallbackStyle)
    }

    suspend fun downloadFont(context: Context, spec: FontSpec): Result<File> = withContext(Dispatchers.IO) {
        val urlStr = spec.downloadUrl
            ?: return@withContext Result.failure(IllegalArgumentException("No download URL for ${spec.label}"))
        val target = fontFile(context, spec.id)
        if (target.exists() && target.length() > 1024L) {
            return@withContext Result.success(target)
        }
        val tmp = File(fontsDir(context), "${spec.id}.ttf.tmp")
        runCatching {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 25_000
                instanceFollowRedirects = true
            }
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    throw IllegalStateException("HTTP $code downloading ${spec.label}")
                }
                conn.inputStream.use { input ->
                    tmp.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                // Validate TTF parses cleanly before moving into cache
                Typeface.createFromFile(tmp)
                if (target.exists()) target.delete()
                if (!tmp.renameTo(target)) {
                    tmp.copyTo(target, overwrite = true)
                    tmp.delete()
                }
                target
            } finally {
                conn.disconnect()
                if (tmp.exists()) tmp.delete()
            }
        }
    }

    fun deleteFont(context: Context, fontId: String): Boolean {
        val file = fontFile(context, fontId)
        return if (file.exists()) file.delete() else false
    }
}
