package church.rlcf.versewallpaper.wallpaper

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.text.LineBreaker
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import church.rlcf.versewallpaper.data.BadgeFrameStyle
import church.rlcf.versewallpaper.data.BadgeTimeMode
import church.rlcf.versewallpaper.data.FontCatalog
import church.rlcf.versewallpaper.data.ScheduleCadence
import church.rlcf.versewallpaper.data.StudioStyle
import church.rlcf.versewallpaper.data.VerseAlignment
import church.rlcf.versewallpaper.data.VerseItem
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Shared scripture typography layout helper used by both [VerseWallpaperRenderer]
 * and [church.rlcf.versewallpaper.widget.VerseWidgetRenderer] for WYSIWYG parity.
 */
object VerseTextLayoutHelper {

    fun buildTopBadgeText(
        verse: VerseItem,
        style: StudioStyle,
        cadence: ScheduleCadence = ScheduleCadence.WEEKLY,
        today: LocalDate = LocalDate.now(),
    ): String {
        if (!style.showWeekBadge) return ""
        val parts = mutableListOf<String>()
        if (style.showBadgeTags) {
            val tag = verse.typeLabel.ifBlank {
                verse.tags.firstOrNull()?.trim()?.uppercase(Locale.ENGLISH).orEmpty()
            }
            if (tag.isNotBlank()) parts += tag
        }
        val timeLabel = when (style.badgeTimeMode) {
            BadgeTimeMode.AUTO -> if (cadence == ScheduleCadence.DAILY) {
                "DAY ${today.dayOfYear}"
            } else {
                "WEEK ${verse.weekNumber}"
            }
            BadgeTimeMode.WEEK -> "WEEK ${verse.weekNumber}"
            BadgeTimeMode.DAY -> "DAY ${today.dayOfYear}"
            BadgeTimeMode.YEAR -> today.year.toString()
            BadgeTimeMode.DATE -> today.format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH))
                .uppercase(Locale.ENGLISH)
            BadgeTimeMode.NONE -> ""
        }
        if (timeLabel.isNotBlank()) parts += timeLabel
        return parts.joinToString(" · ")
    }

    fun colorWithOpacity(argb: Int, opacity: Float): Int {
        val alpha = (Color.alpha(argb) * opacity.coerceIn(0f, 1f)).roundToInt().coerceIn(0, 255)
        return Color.argb(alpha, Color.red(argb), Color.green(argb), Color.blue(argb))
    }

    fun drawVerseBlock(
        context: Context? = null,
        canvas: Canvas,
        bounds: RectF,
        verse: VerseItem,
        style: StudioStyle,
        baseBodySizePx: Float,
        minBodySizePx: Float,
        cadence: ScheduleCadence = ScheduleCadence.WEEKLY,
        today: LocalDate = LocalDate.now(),
    ) {
        val maxTextWidth = bounds.width().roundToInt().coerceAtLeast(100)
        val typeface = FontCatalog.resolveTypeface(context, style)
        val sansMedium = Typeface.create("sans-serif-medium", Typeface.NORMAL)

        val mainTextColor = colorWithOpacity(style.textColorArgb, style.textOpacity)
        val secondaryTextColor = colorWithOpacity(style.textColorArgb, (style.textOpacity * 0.88f))
        val isLightText = (0.299 * Color.red(style.textColorArgb) +
            0.587 * Color.green(style.textColorArgb) +
            0.114 * Color.blue(style.textColorArgb)) > 128
        val shadowColor = if (isLightText) Color.argb(175, 0, 0, 0) else Color.argb(110, 255, 255, 255)

        val badgeLabel = buildTopBadgeText(verse, style, cadence, today)
        val showBadge = badgeLabel.isNotBlank()
        val badgeTextSize = (baseBodySizePx * 0.44f).coerceIn(14f, 44f)
        val badgeHeight = if (showBadge) badgeTextSize * 2.15f else 0f
        val gapAfterBadge = if (showBadge) bounds.height() * 0.038f else 0f

        val refText = if (verse.translation.isNotBlank()) {
            "${verse.reference}  ·  ${verse.translation}"
        } else {
            verse.reference
        }
        val refPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryTextColor
            textSize = (baseBodySizePx * 0.56f).coerceIn(16f, 52f)
            this.typeface = sansMedium
            letterSpacing = 0.04f
            textAlign = when (style.alignment) {
                VerseAlignment.LEFT, VerseAlignment.JUSTIFY -> Paint.Align.LEFT
                VerseAlignment.RIGHT -> Paint.Align.RIGHT
                VerseAlignment.CENTER -> Paint.Align.CENTER
            }
            setShadowLayer(6f, 0f, 2f, shadowColor)
        }
        val refHeight = refPaint.textSize * 1.6f
        val gapBeforeRef = bounds.height() * 0.042f

        val maxBodyHeight = (bounds.height() - badgeHeight - gapAfterBadge - gapBeforeRef - refHeight)
            .coerceAtLeast(minBodySizePx * 2f)

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mainTextColor
            this.typeface = typeface
            letterSpacing = style.letterSpacingEm
            setShadowLayer(12f, 0f, 3f, shadowColor)
        }

        val layoutAlignment = when (style.alignment) {
            VerseAlignment.LEFT, VerseAlignment.JUSTIFY -> Layout.Alignment.ALIGN_NORMAL
            VerseAlignment.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
            VerseAlignment.CENTER -> Layout.Alignment.ALIGN_CENTER
        }

        val quotedText = "“${verse.text}”"
        var bodySize = baseBodySizePx * style.fontScale
        lateinit var bodyLayout: StaticLayout

        while (bodySize >= minBodySizePx) {
            bodyPaint.textSize = bodySize
            val builder = StaticLayout.Builder.obtain(
                quotedText,
                0,
                quotedText.length,
                bodyPaint,
                maxTextWidth,
            )
                .setAlignment(layoutAlignment)
                .setLineSpacing(0f, style.lineHeightMultiplier)
                .setIncludePad(false)

            if (style.alignment == VerseAlignment.JUSTIFY && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                @Suppress("DEPRECATION")
                val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    LineBreaker.JUSTIFICATION_MODE_INTER_WORD
                } else {
                    Layout.JUSTIFICATION_MODE_INTER_WORD
                }
                builder.setJustificationMode(mode)
            }

            bodyLayout = builder.build()
            if (bodyLayout.height <= maxBodyHeight) break
            bodySize *= 0.91f
        }

        val totalHeight = badgeHeight + gapAfterBadge + bodyLayout.height + gapBeforeRef + refHeight
        var cursorY = bounds.top + ((bounds.height() - totalHeight) / 2f).coerceAtLeast(0f)

        // 1. Optional Top Bar / Badge Framing
        if (showBadge) {
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = mainTextColor
                textSize = badgeTextSize
                this.typeface = sansMedium
                letterSpacing = 0.12f
                textAlign = Paint.Align.CENTER
                if (style.badgeFrameStyle == BadgeFrameStyle.PLAIN || style.badgeFrameStyle == BadgeFrameStyle.TOP_RULE) {
                    setShadowLayer(6f, 0f, 2f, shadowColor)
                }
            }
            val badgeTextWidth = badgePaint.measureText(badgeLabel)
            val pillW = badgeTextWidth + badgeTextSize * 2.2f
            val pillLeft = when (style.alignment) {
                VerseAlignment.LEFT, VerseAlignment.JUSTIFY -> bounds.left
                VerseAlignment.RIGHT -> bounds.right - pillW
                VerseAlignment.CENTER -> bounds.centerX() - pillW / 2f
            }
            val pillRect = RectF(pillLeft, cursorY, pillLeft + pillW, cursorY + badgeHeight)
            val isPromise = verse.verseType.equals("PRO", ignoreCase = true)
            val isCommand = verse.verseType.equals("CMD", ignoreCase = true)
            val accentColor = when {
                isPromise -> Color.argb(180, 96, 146, 255)
                isCommand -> Color.argb(180, 240, 168, 72)
                else -> colorWithOpacity(style.textColorArgb, 0.7f)
            }

            when (style.badgeFrameStyle) {
                BadgeFrameStyle.FILLED_PILL -> {
                    val pillFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = when {
                            isPromise -> Color.argb(128, 52, 92, 178)
                            isCommand -> Color.argb(128, 142, 88, 38)
                            else -> Color.argb(115, 72, 84, 118)
                        }
                    }
                    val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        this.style = Paint.Style.STROKE
                        strokeWidth = 2f
                        color = colorWithOpacity(style.textColorArgb, 0.5f)
                    }
                    canvas.drawRoundRect(pillRect, badgeHeight / 2f, badgeHeight / 2f, pillFill)
                    canvas.drawRoundRect(pillRect, badgeHeight / 2f, badgeHeight / 2f, pillStroke)
                }
                BadgeFrameStyle.OUTLINED_PILL -> {
                    val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        this.style = Paint.Style.STROKE
                        strokeWidth = 2.5f
                        color = accentColor
                    }
                    canvas.drawRoundRect(pillRect, badgeHeight / 2f, badgeHeight / 2f, pillStroke)
                }
                BadgeFrameStyle.TOP_RULE -> {
                    val topBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = accentColor
                        strokeWidth = (badgeTextSize * 0.16f).coerceIn(3f, 7f)
                        strokeCap = Paint.Cap.ROUND
                    }
                    val bottomRulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = colorWithOpacity(style.textColorArgb, 0.35f)
                        strokeWidth = 1.8f
                    }
                    canvas.drawLine(pillRect.left, pillRect.top + 4f, pillRect.right, pillRect.top + 4f, topBarPaint)
                    canvas.drawLine(pillRect.left, pillRect.bottom - 2f, pillRect.right, pillRect.bottom - 2f, bottomRulePaint)
                }
                BadgeFrameStyle.PLAIN -> Unit
            }

            val baseline = pillRect.centerY() - (badgePaint.descent() + badgePaint.ascent()) / 2f
            canvas.drawText(badgeLabel, pillRect.centerX(), baseline, badgePaint)
            cursorY += badgeHeight + gapAfterBadge
        }

        // 2. Scripture Body
        canvas.save()
        canvas.translate(bounds.left, cursorY)
        bodyLayout.draw(canvas)
        canvas.restore()
        cursorY += bodyLayout.height + gapBeforeRef

        // 3. Subtle Divider + Reference
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorWithOpacity(style.textColorArgb, 0.55f)
            strokeWidth = (baseBodySizePx * 0.045f).coerceIn(2f, 4f)
            strokeCap = Paint.Cap.ROUND
        }
        val dividerLen = bounds.width() * 0.14f
        val dividerStartX = when (style.alignment) {
            VerseAlignment.LEFT, VerseAlignment.JUSTIFY -> bounds.left
            VerseAlignment.RIGHT -> bounds.right - dividerLen
            VerseAlignment.CENTER -> bounds.centerX() - dividerLen / 2f
        }
        canvas.drawLine(dividerStartX, cursorY, dividerStartX + dividerLen, cursorY, dividerPaint)

        val refX = when (style.alignment) {
            VerseAlignment.LEFT, VerseAlignment.JUSTIFY -> bounds.left
            VerseAlignment.RIGHT -> bounds.right
            VerseAlignment.CENTER -> bounds.centerX()
        }
        val refY = cursorY + refPaint.textSize * 1.35f
        canvas.drawText(refText, refX, refY, refPaint)
    }
}
