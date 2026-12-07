package church.rlcf.versewallpaper.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import church.rlcf.versewallpaper.data.WallpaperTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WallpaperApplier(private val context: Context) {

    suspend fun applyBitmap(bitmap: Bitmap, target: WallpaperTarget) = withContext(Dispatchers.IO) {
        val manager = WallpaperManager.getInstance(context)
        runCatching {
            manager.suggestDesiredDimensions(bitmap.width, bitmap.height)
        }
        val cropHint = Rect(0, 0, bitmap.width, bitmap.height)
        val flags = when (target) {
            WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
            WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
            WallpaperTarget.BOTH -> WallpaperManager.FLAG_LOCK or WallpaperManager.FLAG_SYSTEM
        }
        manager.setBitmap(bitmap, cropHint, true, flags)
    }
}
