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
import church.rlcf.versewallpaper.data.StudioStyle
import church.rlcf.versewallpaper.data.VerseItem
import church.rlcf.versewallpaper.data.WallpaperCatalog
import kotlin.math.max
import kotlin.math.roundToInt

class VerseWallpaperRenderer(
    private val context: Context,
    private val catalog: WallpaperCatalog,
) {

    fun renderForDevice(
        backdropId: String?,
        verse: VerseItem,
        style: StudioStyle,
        targetWidth: Int = defaultRenderWidth(),
        targetHeight: Int = defaultRenderHeight(),
    ): Bitmap {
        val width = targetWidth.coerceIn(720, 1440)
        val height = targetHeight.coerceIn(1280, 3200)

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

        drawHueAndScrim(canvas, width, height, style.hueColorArgb, style.scrimOpacity, style.verticalZone.topFraction, style.verticalZone.bottomFraction)

        val horizontalMargin = width * 0.10f
        val safeBounds = RectF(
            horizontalMargin,
            height * style.verticalZone.topFraction,
            width - horizontalMargin,
            height * style.verticalZone.bottomFraction,
        )
        VerseTextLayoutHelper.drawVerseBlock(
            canvas = canvas,
            bounds = safeBounds,
            verse = verse,
            style = style,
            baseBodySizePx = width * 0.060f,
            minBodySizePx = width * 0.032f,
        )
        return output
    }

    private fun defaultRenderWidth(): Int = max(1080, context.resources.displayMetrics.widthPixels)
    private fun defaultRenderHeight(): Int = max(1920, context.resources.displayMetrics.heightPixels)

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
