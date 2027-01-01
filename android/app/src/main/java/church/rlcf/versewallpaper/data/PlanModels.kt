package church.rlcf.versewallpaper.data

import kotlinx.serialization.Serializable
import java.time.DayOfWeek

enum class ScheduleCadence(val label: String) {
    WEEKLY("Weekly"),
    DAILY("Daily");

    companion object {
        fun fromName(name: String?): ScheduleCadence =
            entries.firstOrNull { it.name == name } ?: WEEKLY
    }
}

data class ScheduleConfig(
    val cadence: ScheduleCadence = ScheduleCadence.WEEKLY,
    val dayOfWeekValue: Int = DayOfWeek.SUNDAY.value,
    val hour: Int = 0,
    val minute: Int = 0,
) {
    val dayOfWeek: DayOfWeek
        get() = DayOfWeek.of(dayOfWeekValue.coerceIn(1, 7))
}

enum class PlanId(val slug: String, val displayName: String, val subtitle: String) {
    ADULT_2027("adult_2027", "Adults & Youth", "52 weekly verses · 2027"),
    ADULT("adult", "Adults & Youth", "52 weekly verses · 2026"),
    PRIMARY("primary", "Primary", "48 weekly verses · 2026"),
    PRESCHOOL("preschool", "Preschool", "52 weekly verses · 2026");

    companion object {
        fun fromSlug(slug: String): PlanId = entries.firstOrNull { it.slug == slug } ?: ADULT_2027
    }
}

enum class WallpaperTarget(val label: String) {
    LOCK("Lock Screen"),
    HOME("Home Screen"),
    BOTH("Both");

    companion object {
        fun fromName(name: String?): WallpaperTarget =
            entries.firstOrNull { it.name == name } ?: BOTH
    }
}

enum class OutputMode(val label: String) {
    WALLPAPER_ONLY("Wallpaper Only"),
    WIDGET_ONLY("Widget Only"),
    BOTH("Both"),
    NONE("Paused");

    val isWallpaperEnabled: Boolean
        get() = this == WALLPAPER_ONLY || this == BOTH

    val isWidgetEnabled: Boolean
        get() = this == WIDGET_ONLY || this == BOTH

    companion object {
        fun fromName(name: String?): OutputMode =
            entries.firstOrNull { it.name == name } ?: NONE

        fun fromFlags(wallpaperEnabled: Boolean, widgetEnabled: Boolean): OutputMode = when {
            wallpaperEnabled && widgetEnabled -> BOTH
            wallpaperEnabled -> WALLPAPER_ONLY
            widgetEnabled -> WIDGET_ONLY
            else -> NONE
        }
    }
}

enum class VerseAlignment(val label: String) {
    LEFT("Left"),
    CENTER("Center"),
    RIGHT("Right"),
    JUSTIFY("Justify");

    companion object {
        fun fromName(name: String?): VerseAlignment =
            entries.firstOrNull { it.name == name } ?: CENTER
    }
}

enum class VerseFont(val label: String, val typefaceName: String, val styleFlags: Int) {
    SANS("Modern Sans", "sans-serif-medium", android.graphics.Typeface.NORMAL),
    SERIF("Editorial Serif", "serif", android.graphics.Typeface.NORMAL),
    DISPLAY("Bold Display", "sans-serif-condensed", android.graphics.Typeface.BOLD),
    MONO("Minimal Mono", "monospace", android.graphics.Typeface.NORMAL),
    LIGHT("Airy Light", "sans-serif-light", android.graphics.Typeface.NORMAL);

    companion object {
        fun fromName(name: String?): VerseFont =
            entries.firstOrNull { it.name == name } ?: SANS
    }
}

enum class ThemeAppearance(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromName(name: String?): ThemeAppearance =
            entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}

enum class ThemeAccent(val label: String, val swatchArgb: Int) {
    GOLD("Gold", 0xFFF0C674.toInt()),
    INDIGO("Indigo", 0xFF7FA2FF.toInt()),
    TEAL("Teal", 0xFF4CC6D1.toInt()),
    EMERALD("Emerald", 0xFF56C98D.toInt()),
    ROSE("Rose", 0xFFEA7D9B.toInt()),
    VIOLET("Violet", 0xFFB38CFF.toInt());

    companion object {
        fun fromName(name: String?): ThemeAccent =
            entries.firstOrNull { it.name == name } ?: GOLD

        fun migrateLegacyPalette(name: String?): ThemeAccent = when (name) {
            "OCEAN_TEAL" -> TEAL
            "FOREST_EMERALD" -> EMERALD
            "CRIMSON_ROSE" -> ROSE
            "ROYAL_VIOLET" -> VIOLET
            else -> GOLD
        }
    }
}

enum class BadgeTimeMode(val label: String) {
    AUTO("Auto"),
    WEEK("Week #"),
    DAY("Day #"),
    YEAR("Year"),
    DATE("Date"),
    NONE("None");

    companion object {
        fun fromName(name: String?): BadgeTimeMode =
            entries.firstOrNull { it.name == name } ?: AUTO
    }
}

enum class BadgeFrameStyle(val label: String) {
    FILLED_PILL("Filled Pill"),
    OUTLINED_PILL("Outlined Pill"),
    TOP_RULE("Accent Bar"),
    PLAIN("Minimal Text");

    companion object {
        fun fromName(name: String?): BadgeFrameStyle =
            entries.firstOrNull { it.name == name } ?: FILLED_PILL
    }
}

enum class VerticalZone(val label: String, val topFraction: Float, val bottomFraction: Float) {
    TOP_SAFE("Top", 0.18f, 0.50f),
    MID_SAFE("Mid", 0.27f, 0.60f),
    CENTER("Center", 0.34f, 0.70f),
    LOWER("Lower", 0.45f, 0.78f);

    companion object {
        fun fromName(name: String?): VerticalZone =
            entries.firstOrNull { it.name == name } ?: MID_SAFE
    }
}

data class StudioStyle(
    val alignment: VerseAlignment = VerseAlignment.CENTER,
    val font: VerseFont = VerseFont.SANS,
    val fontId: String = "sans",
    val textColorArgb: Int = 0xFFFFFFFF.toInt(),
    val textOpacity: Float = 1.0f,
    val fontScale: Float = 1.0f,
    val lineHeightMultiplier: Float = 1.24f,
    val letterSpacingEm: Float = 0.0f,
    val blurRadius: Float = 0f,
    val brightness: Float = 0.0f,
    val hueColorArgb: Int = 0xFF050914.toInt(),
    val scrimOpacity: Float = 0.42f,
    val verticalZone: VerticalZone = VerticalZone.MID_SAFE,
    val verticalOffsetFraction: Float = 0.0f,
    val horizontalPaddingFraction: Float = 0.10f,
    val showWeekBadge: Boolean = true,
    val badgeTimeMode: BadgeTimeMode = BadgeTimeMode.AUTO,
    val showBadgeTags: Boolean = true,
    val badgeFrameStyle: BadgeFrameStyle = BadgeFrameStyle.FILLED_PILL,
    val widgetCardColorArgb: Int = 0xFF0B1122.toInt(),
    val widgetCardOpacity: Float = 0.86f,
)

@Serializable
data class PlansBundle(
    val year: Int,
    val source: String,
    val plans: List<PlanData>,
)

@Serializable
data class PlanData(
    val id: String,
    val label: String,
    val year: Int = 2026,
    val isCustom: Boolean = false,
    val verses: List<VerseItem>,
)

@Serializable
data class VerseItem(
    val id: String,
    val weekNumber: Int,
    val date: String = "",
    val verseType: String = "",
    val text: String,
    val reference: String,
    val translation: String = "",
    val assetFileName: String = "",
    val tags: List<String> = emptyList(),
) {
    val typeLabel: String
        get() = when {
            verseType.equals("PRO", ignoreCase = true) -> "PROMISE"
            verseType.equals("CMD", ignoreCase = true) -> "COMMAND"
            else -> ""
        }

    val weekBadgeText: String
        get() = if (typeLabel.isNotEmpty()) {
            "$typeLabel · WEEK $weekNumber"
        } else {
            "WEEK $weekNumber"
        }
}

@Serializable
data class CustomListsStorage(
    val lists: List<PlanData> = emptyList(),
)
