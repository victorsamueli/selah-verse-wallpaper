package church.rlcf.versewallpaper.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.hardware.display.DisplayManager
import android.os.Build
import android.util.DisplayMetrics
import android.view.Display
import android.view.WindowManager
import church.rlcf.versewallpaper.data.ScheduleCadence
import church.rlcf.versewallpaper.data.StudioStyle
import church.rlcf.versewallpaper.data.VerseItem
import church.rlcf.versewallpaper.data.WallpaperCatalog
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class VerseWallpaperRenderer(
    private val context: Context,
    private val catalog: WallpaperCatalog,
) {

    fun renderForDevice(
        backdropId: String?,
        verse: VerseItem,
        style: StudioStyle,
        cadence: ScheduleCadence = ScheduleCadence.WEEKLY,
        targetWidth: Int? = null,
        targetHeight: Int? = null,
    ): Bitmap {
        val (defaultW, defaultH) = defaultScreenSize()
        val width = (targetWidth ?: defaultW).coerceIn(720, 1600)
        val height = (targetHeight ?: defaultH).coerceIn(1280, 3600)

        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        val item = catalog.resolveBackdrop(backdropId)
        val rawBackdrop = catalog.loadBitmap(item, maxDim = max(width, height))

        if (rawBackdrop != null) {
            val cropped = cropToSize(rawBackdrop, width, height)
            rawBackdrop.recycle()

            val blurred = if (style.blurRadius >= 1f) {
                StackBlurHelper.blur(cropped, style.blurRadius.roundToInt()).also {
                    cropped.recycle()
                }
            } else {
                cropped
            }

            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            if (style.brightness != 0f) {
                val shift = style.brightness * 255f
                paint.colorFilter = ColorMatrixColorFilter(
                    ColorMatrix(
                        floatArrayOf(
                            1f, 0f, 0f, 0f, shift,
                            0f, 1f, 0f, 0f, shift,
                            0f, 0f, 1f, 0f, shift,
                            0f, 0f, 0f, 1f, 0f,
                        )
                    )
                )
            }
            canvas.drawBitmap(blurred, 0f, 0f, paint)
            blurred.recycle()
        } else {
            drawFallbackCosmosGradient(canvas, width, height)
        }

        val baseTop = style.verticalZone.topFraction + style.verticalOffsetFraction
        val baseBottom = style.verticalZone.bottomFraction + style.verticalOffsetFraction
        val zoneHeight = (baseBottom - baseTop).coerceAtLeast(0.24f)
        val topFrac = baseTop.coerceIn(0.08f, 0.90f - zoneHeight)
        val bottomFrac = (topFrac + zoneHeight).coerceIn(topFrac + 0.16f, 0.92f)

        drawHueAndScrim(canvas, width, height, style.hueColorArgb, style.scrimOpacity, topFrac, bottomFrac)

        val horizontalMargin = width * style.horizontalPaddingFraction.coerceIn(0.05f, 0.22f)
        val safeBounds = RectF(
            horizontalMargin,
            height * topFrac,
            width - horizontalMargin,
            height * bottomFrac,
        )
        VerseTextLayoutHelper.drawVerseBlock(
            context = context,
            canvas = canvas,
            bounds = safeBounds,
            verse = verse,
            style = style,
            baseBodySizePx = width * 0.060f,
            minBodySizePx = width * 0.032f,
            cadence = cadence,
        )
        return output
    }

    private fun defaultScreenSize(): Pair<Int, Int> {
        var w = context.resources.displayMetrics.widthPixels
        var h = context.resources.displayMetrics.heightPixels
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val wm = context.getSystemService(WindowManager::class.java)
            val bounds = wm?.maximumWindowMetrics?.bounds
            if (bounds != null && bounds.width() > 0 && bounds.height() > 0) {
                w = bounds.width()
                h = bounds.height()
            }
        } else {
            val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
            val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
            if (display != null) {
                val metrics = DisplayMetrics()
                @Suppress("DEPRECATION")
                display.getRealMetrics(metrics)
                if (metrics.widthPixels > 0 && metrics.heightPixels > 0) {
                    w = metrics.widthPixels
                    h = metrics.heightPixels
                }
            }
        }
        return min(w, h).coerceAtLeast(1080) to max(w, h).coerceAtLeast(1920)
    }

    private fun cropToSize(src: Bitmap, dstW: Int, dstH: Int): Bitmap {
        val cropped = Bitmap.createBitmap(dstW, dstH, Bitmap.Config.ARGB_8888)
        val c = Canvas(cropped)
        val srcRatio = src.width.toFloat() / src.height.toFloat()
        val dstRatio = dstW.toFloat() / dstH.toFloat()
        val srcRect = if (srcRatio > dstRatio) {
            val cropW = (src.height * dstRatio).roundToInt()
            val left = ((src.width - cropW) / 2).coerceAtLeast(0)
            Rect(left, 0, left + cropW, src.height)
        } else {
            val cropH = (src.width / dstRatio).roundToInt()
            val top = ((src.height - cropH) / 2).coerceAtLeast(0)
            Rect(0, top, src.width, top + cropH)
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        c.drawBitmap(src, srcRect, RectF(0f, 0f, dstW.toFloat(), dstH.toFloat()), paint)
        return cropped
    }

    private fun drawFallbackCosmosGradient(canvas: Canvas, width: Int, height: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.rgb(10, 14, 34),
                    Color.rgb(25, 22, 58),
                    Color.rgb(12, 24, 44),
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }

    private fun drawHueAndScrim(
        canvas: Canvas,
        width: Int,
        height: Int,
        hueColorArgb: Int,
        scrimOpacity: Float,
        topFrac: Float,
        bottomFrac: Float,
    ) {
        if (scrimOpacity <= 0.01f) return
        val r = Color.red(hueColorArgb)
        val g = Color.green(hueColorArgb)
        val b = Color.blue(hueColorArgb)
        val alphaEdge = (scrimOpacity * 0.40f * 255).roundToInt().coerceIn(0, 255)
        val alphaMid = (scrimOpacity * 255).roundToInt().coerceIn(0, 255)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(
                    Color.argb(alphaEdge, r, g, b),
                    Color.argb(alphaMid, r, g, b),
                    Color.argb(alphaMid, r, g, b),
                    Color.argb(alphaEdge, r, g, b),
                ),
                floatArrayOf(0f, topFrac.coerceIn(0.05f, 0.45f), bottomFrac.coerceIn(0.55f, 0.95f), 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }
}
