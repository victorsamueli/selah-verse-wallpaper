package church.rlcf.versewallpaper.data

import kotlinx.serialization.Serializable

enum class PlanId(val slug: String, val displayName: String, val subtitle: String) {
    ADULT("adult", "Adults & Youth", "52 weekly verses · 2026"),
    PRIMARY("primary", "Primary", "48 weekly verses · 2026"),
    PRESCHOOL("preschool", "Preschool", "52 weekly verses · 2026");

    companion object {
        fun fromSlug(slug: String): PlanId = entries.firstOrNull { it.slug == slug } ?: ADULT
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
    val year: Int,
    val verses: List<VerseItem>,
)

@Serializable
data class VerseItem(
    val id: String,
    val weekNumber: Int,
    val date: String,
    val verseType: String,
    val text: String,
    val reference: String,
    val translation: String,
    val assetFileName: String,
) {
    val typeLabel: String
        get() = if (verseType.equals("PRO", ignoreCase = true)) "PROMISE" else "COMMAND"
}

data class AppearanceSettings(
    val scrimOpacity: Float = 0.44f,
    val fontScale: Float = 1.0f,
)
