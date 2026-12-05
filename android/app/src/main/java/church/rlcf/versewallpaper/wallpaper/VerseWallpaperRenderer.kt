package church.rlcf.versewallpaper.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import church.rlcf.versewallpaper.data.AppearanceSettings
import church.rlcf.versewallpaper.data.PlanId
import church.rlcf.versewallpaper.data.PlanPackageManager
import church.rlcf.versewallpaper.data.VerseItem
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

class VerseWallpaperRenderer(
    private val context: Context,
    private val packageManager: PlanPackageManager,
) {

    fun renderForDevice(
        planId: PlanId,
        verse: VerseItem,
        appearance: AppearanceSettings,
        targetWidth: Int = defaultRenderWidth(),
        targetHeight: Int = defaultRenderHeight(),
    ): Bitmap {
        val width = targetWidth.coerceIn(720, 1440)
        val height = targetHeight.coerceIn(1280, 3200)

        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        val backdrop = loadBackdropBitmap(planId, verse.assetFileName)
        if (backdrop != null) {
            drawCenterCropped(canvas, backdrop, width, height)
            backdrop.recycle()
        } else {
            drawFallbackCosmosGradient(canvas, width, height)
        }

        drawSafeZoneScrim(canvas, width, height, appearance.scrimOpacity)
        drawVerseOverlay(canvas, width, height, verse, appearance.fontScale)
        return output
    }

    private fun defaultRenderWidth(): Int {
        val dm = context.resources.displayMetrics
        return max(1080, dm.widthPixels)
    }

    private fun defaultRenderHeight(): Int {
        val dm = context.resources.displayMetrics
        return max(1920, dm.heightPixels)
    }

    private fun loadBackdropBitmap(
        planId: PlanId,
        assetFileName: String,
    ): Bitmap? {
        val localFile = packageManager.resolveBackdropFile(planId, assetFileName)
        val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
        return if (localFile != null) {
            BitmapFactory.decodeFile(localFile.absolutePath, opts)
        } else {
            runCatching {
                context.assets.open("starter_backdrop.webp").use { stream ->
                    BitmapFactory.decodeStream(stream, null, opts)
                }
            }.getOrNull()
        }
    }

    private fun drawCenterCropped(canvas: Canvas, src: Bitmap, dstW: Int, dstH: Int) {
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
        val dstRect = RectF(0f, 0f, dstW.toFloat(), dstH.toFloat())
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(src, srcRect, dstRect, paint)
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

    private fun drawSafeZoneScrim(canvas: Canvas, width: Int, height: Int, scrimOpacity: Float) {
        val alphaEdge = (scrimOpacity * 0.35f * 255).roundToInt().coerceIn(0, 255)
        val alphaMid = (scrimOpacity * 255).roundToInt().coerceIn(0, 255)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(
                    Color.argb(alphaEdge, 4, 7, 16),
                    Color.argb(alphaMid, 5, 9, 20),
                    Color.argb(alphaMid, 5, 9, 20),
                    Color.argb(alphaEdge, 4, 7, 16),
                ),
                floatArrayOf(0f, 0.25f, 0.62f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }

    private fun drawVerseOverlay(
        canvas: Canvas,
        width: Int,
        height: Int,
        verse: VerseItem,
        fontScale: Float,
    ) {
        // Reserve top 27% for lock-screen clock and bottom 40% for home-screen icons / lock shortcuts
        val safeTop = height * 0.27f
        val safeBottom = height * 0.60f
        val safeHeight = safeBottom - safeTop
        val horizontalMargin = width * 0.10f
        val maxTextWidth = (width - horizontalMargin * 2f).roundToInt()

        val sansMedium = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        val sansRegular = Typeface.create("sans-serif", Typeface.NORMAL)

        val badgeLabel = formatBadgeText(verse)
        val badgeTextSize = width * 0.027f * fontScale.coerceAtMost(1.15f)
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(235, 240, 244, 255)
            textSize = badgeTextSize
            typeface = sansMedium
            letterSpacing = 0.12f
            textAlign = Paint.Align.CENTER
        }

        val refText = "${verse.reference}  ·  ${verse.translation}"
        val refPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(225, 224, 232, 252)
            textSize = width * 0.036f * fontScale.coerceAtMost(1.2f)
            typeface = sansMedium
            letterSpacing = 0.04f
            textAlign = Paint.Align.CENTER
            setShadowLayer(8f, 0f, 2f, Color.argb(160, 0, 0, 0))
        }

        // Auto-fit verse body size inside safe center band
        var bodySize = width * 0.062f * fontScale
        val minBodySize = width * 0.036f
        lateinit var bodyLayout: StaticLayout
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = sansRegular
            setShadowLayer(14f, 0f, 3f, Color.argb(190, 0, 0, 0))
        }

        val badgeHeight = badgeTextSize * 2.2f
        val dividerHeight = height * 0.022f
        val refHeight = refPaint.textSize * 1.8f
        val maxBodyHeight = safeHeight - badgeHeight - dividerHeight - refHeight - (height * 0.045f)

        while (bodySize >= minBodySize) {
            bodyPaint.textSize = bodySize
            bodyLayout = StaticLayout.Builder.obtain(
                "“${verse.text}”",
                0,
                verse.text.length + 2,
                bodyPaint,
                maxTextWidth,
            )
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(0f, 1.24f)
                .setIncludePad(false)
                .build()

            if (bodyLayout.height <= maxBodyHeight) break
            bodySize *= 0.92f
        }

        val gapAfterBadge = height * 0.026f
        val gapBeforeRef = height * 0.028f
        val totalContentHeight = badgeHeight + gapAfterBadge + bodyLayout.height + gapBeforeRef + refHeight
        var cursorY = safeTop + (safeHeight - totalContentHeight) / 2f

        // 1. Pill Badge (PROMISE / COMMAND + Date)
        val badgeTextWidth = badgePaint.measureText(badgeLabel)
        val pillPadX = width * 0.042f
        val pillRect = RectF(
            width / 2f - badgeTextWidth / 2f - pillPadX,
            cursorY,
            width / 2f + badgeTextWidth / 2f + pillPadX,
            cursorY + badgeHeight,
        )
        val isPromise = verse.verseType.equals("PRO", ignoreCase = true)
        val pillFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isPromise) Color.argb(120, 52, 92, 178) else Color.argb(120, 142, 88, 38)
        }
        val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.argb(140, 255, 255, 255)
        }
        canvas.drawRoundRect(pillRect, badgeHeight / 2f, badgeHeight / 2f, pillFill)
        canvas.drawRoundRect(pillRect, badgeHeight / 2f, badgeHeight / 2f, pillStroke)

        val badgeBaseline = pillRect.centerY() - (badgePaint.descent() + badgePaint.ascent()) / 2f
        canvas.drawText(badgeLabel, width / 2f, badgeBaseline, badgePaint)
        cursorY += badgeHeight + gapAfterBadge

        // 2. Centered Verse Text
        canvas.save()
        canvas.translate(horizontalMargin, cursorY)
        bodyLayout.draw(canvas)
        canvas.restore()
        cursorY += bodyLayout.height + gapBeforeRef

        // 3. Subtle Accent Divider + Reference
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(150, 255, 255, 255)
            strokeWidth = 3f
            strokeCap = Paint.Cap.ROUND
        }
        val dividerHalfW = width * 0.065f
        canvas.drawLine(width / 2f - dividerHalfW, cursorY, width / 2f + dividerHalfW, cursorY, dividerPaint)

        val refY = cursorY + height * 0.032f
        canvas.drawText(refText, width / 2f, refY, refPaint)
    }

    private fun formatBadgeText(verse: VerseItem): String {
        val dateLabel = runCatching {
            val d = LocalDate.parse(verse.date)
            d.format(DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH)).uppercase(Locale.ENGLISH)
        }.getOrDefault(verse.date)
        return "${verse.typeLabel}  ·  $dateLabel"
    }
}
