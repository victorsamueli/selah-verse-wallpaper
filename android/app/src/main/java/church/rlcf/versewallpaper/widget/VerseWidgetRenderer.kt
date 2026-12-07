package church.rlcf.versewallpaper.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import church.rlcf.versewallpaper.data.ScheduleCadence
import church.rlcf.versewallpaper.data.StudioStyle
import church.rlcf.versewallpaper.data.VerseItem
import church.rlcf.versewallpaper.wallpaper.VerseTextLayoutHelper
import kotlin.math.roundToInt

/**
 * Renders the Home Screen Widget card without any wallpaper photo behind it,
 * keeping 1:1 WYSIWYG typography, alignment, text color, and Top Bar badge parity.
 */
object VerseWidgetRenderer {

    fun renderWidgetBitmap(
        context: Context? = null,
        verse: VerseItem,
        style: StudioStyle,
        cadence: ScheduleCadence = ScheduleCadence.WEEKLY,
        widthPx: Int = 960,
        heightPx: Int = 480,
    ): Bitmap {
        val w = widthPx.coerceIn(420, 1400)
        val h = heightPx.coerceIn(240, 1000)

        val output = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        val cornerRadius = (h * 0.10f).coerceIn(28f, 64f)
        val cardRect = RectF(2f, 2f, w - 2f, h - 2f)

        val cardColor = VerseTextLayoutHelper.colorWithOpacity(
            style.widgetCardColorArgb,
            style.widgetCardOpacity,
        )
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardColor
        }
        canvas.drawRoundRect(cardRect, cornerRadius, cornerRadius, bgPaint)

        val borderAlpha = (0.18f + style.widgetCardOpacity * 0.22f).coerceIn(0.15f, 0.45f)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = VerseTextLayoutHelper.colorWithOpacity(Color.WHITE, borderAlpha)
        }
        canvas.drawRoundRect(cardRect, cornerRadius, cornerRadius, borderPaint)

        val padX = w * 0.075f
        val padY = h * 0.11f
        val contentBounds = RectF(padX, padY, w - padX, h - padY)

        val baseSize = (h * 0.095f).coerceIn(22f, 44f)
        VerseTextLayoutHelper.drawVerseBlock(
            context = context,
            canvas = canvas,
            bounds = contentBounds,
            verse = verse,
            style = style,
            baseBodySizePx = baseSize,
            minBodySizePx = (baseSize * 0.55f).roundToInt().toFloat(),
            cadence = cadence,
        )
        return output
    }
}
