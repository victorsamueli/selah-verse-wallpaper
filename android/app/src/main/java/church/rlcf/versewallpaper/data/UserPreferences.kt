package church.rlcf.versewallpaper.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek

private val Context.dataStore by preferencesDataStore(name = "rlcf_verse_prefs")

data class UserPrefsState(
    val selectedListId: String = PlanId.ADULT_2027.slug,
    val pinnedVerseId: String? = null,
    val selectedBackdropId: String = WallpaperCatalog.DEFAULT_BACKDROP_ID,
    val outputMode: OutputMode = OutputMode.NONE,
    val target: WallpaperTarget = WallpaperTarget.BOTH,
    val autoSwitchEnabled: Boolean = true,
    val scheduleConfig: ScheduleConfig = ScheduleConfig(),
    val addedCuratedIds: Set<String> = setOf(PlanId.ADULT_2027.slug),
    val wasWidgetPlaced: Boolean = false,
    val themeAppearance: ThemeAppearance = ThemeAppearance.SYSTEM,
    val themeAccent: ThemeAccent = ThemeAccent.GOLD,
    val style: StudioStyle = StudioStyle(),
    val hasCompletedOnboarding: Boolean = false,
    val lastAppliedVerseId: String? = null,
    val lastAppliedEpochMs: Long = 0L,
)

class UserPreferences(private val context: Context) {

    private object Keys {
        val SELECTED_LIST_ID = stringPreferencesKey("selected_list_id")
        val LEGACY_SELECTED_PLAN = stringPreferencesKey("selected_plan")
        val PINNED_VERSE_ID = stringPreferencesKey("pinned_verse_id")
        val BACKDROP_ID = stringPreferencesKey("selected_backdrop_id")
        val OUTPUT_MODE = stringPreferencesKey("output_mode")
        val WALLPAPER_TARGET = stringPreferencesKey("wallpaper_target")
        val AUTO_SWITCH = booleanPreferencesKey("auto_switch_enabled")
        val SCHEDULE_CADENCE = stringPreferencesKey("schedule_cadence")
        val SCHEDULE_DAY_OF_WEEK = intPreferencesKey("schedule_day_of_week")
        val SCHEDULE_HOUR = intPreferencesKey("schedule_hour")
        val SCHEDULE_MINUTE = intPreferencesKey("schedule_minute")
        val ADDED_CURATED_IDS = stringSetPreferencesKey("added_curated_ids")
        val WAS_WIDGET_PLACED = booleanPreferencesKey("was_widget_placed")
        val THEME_APPEARANCE = stringPreferencesKey("theme_appearance")
        val THEME_ACCENT = stringPreferencesKey("theme_accent")
        val LEGACY_APP_THEME = stringPreferencesKey("app_theme")

        val ALIGNMENT = stringPreferencesKey("style_alignment")
        val FONT = stringPreferencesKey("style_font")
        val FONT_ID = stringPreferencesKey("style_font_id")
        val TEXT_COLOR = intPreferencesKey("style_text_color")
        val TEXT_OPACITY = floatPreferencesKey("style_text_opacity")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val LINE_HEIGHT = floatPreferencesKey("style_line_height")
        val LETTER_SPACING = floatPreferencesKey("style_letter_spacing")
        val BLUR_RADIUS = floatPreferencesKey("style_blur_radius")
        val BRIGHTNESS = floatPreferencesKey("style_brightness")
        val HUE_COLOR = intPreferencesKey("style_hue_color")
        val SCRIM_OPACITY = floatPreferencesKey("scrim_opacity")
        val VERTICAL_ZONE = stringPreferencesKey("style_vertical_zone")
        val VERTICAL_OFFSET = floatPreferencesKey("style_vertical_offset")
        val HORIZONTAL_PADDING = floatPreferencesKey("style_horizontal_padding")
        val SHOW_WEEK_BADGE = booleanPreferencesKey("style_show_week_badge")
        val BADGE_TIME_MODE = stringPreferencesKey("style_badge_time_mode")
        val SHOW_BADGE_TAGS = booleanPreferencesKey("style_show_badge_tags")
        val BADGE_FRAME_STYLE = stringPreferencesKey("style_badge_frame_style")
        val WIDGET_CARD_COLOR = intPreferencesKey("style_widget_card_color")
        val WIDGET_CARD_OPACITY = floatPreferencesKey("style_widget_card_opacity")

        val LAST_APPLIED_VERSE_ID = stringPreferencesKey("last_applied_verse_id")
        val LAST_APPLIED_EPOCH_MS = longPreferencesKey("last_applied_epoch_ms")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val stateFlow: Flow<UserPrefsState> = context.dataStore.data.map { prefs ->
        val listId = prefs[Keys.SELECTED_LIST_ID]
            ?: prefs[Keys.LEGACY_SELECTED_PLAN]
            ?: PlanId.ADULT_2027.slug
        val builtInSlugs = PlanId.entries.map { it.slug }.toSet()
        val addedCuratedIds = prefs[Keys.ADDED_CURATED_IDS] ?: buildSet {
            add(PlanId.ADULT_2027.slug)
            if (listId in builtInSlugs) add(listId)
        }
        UserPrefsState(
            selectedListId = listId,
            pinnedVerseId = prefs[Keys.PINNED_VERSE_ID]?.takeIf { it.isNotBlank() },
            selectedBackdropId = prefs[Keys.BACKDROP_ID] ?: WallpaperCatalog.DEFAULT_BACKDROP_ID,
            outputMode = OutputMode.fromName(prefs[Keys.OUTPUT_MODE]),
            target = WallpaperTarget.fromName(prefs[Keys.WALLPAPER_TARGET]),
            autoSwitchEnabled = prefs[Keys.AUTO_SWITCH] ?: true,
            scheduleConfig = ScheduleConfig(
                cadence = ScheduleCadence.fromName(prefs[Keys.SCHEDULE_CADENCE]),
                dayOfWeekValue = (prefs[Keys.SCHEDULE_DAY_OF_WEEK] ?: DayOfWeek.SUNDAY.value).coerceIn(1, 7),
                hour = (prefs[Keys.SCHEDULE_HOUR] ?: 0).coerceIn(0, 23),
                minute = (prefs[Keys.SCHEDULE_MINUTE] ?: 0).coerceIn(0, 59),
            ),
            addedCuratedIds = addedCuratedIds,
            wasWidgetPlaced = prefs[Keys.WAS_WIDGET_PLACED] ?: false,
            themeAppearance = ThemeAppearance.fromName(prefs[Keys.THEME_APPEARANCE]),
            themeAccent = prefs[Keys.THEME_ACCENT]?.let { ThemeAccent.fromName(it) }
                ?: ThemeAccent.migrateLegacyPalette(prefs[Keys.LEGACY_APP_THEME]),
            style = readStudioStyle(prefs),
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            lastAppliedVerseId = prefs[Keys.LAST_APPLIED_VERSE_ID],
            lastAppliedEpochMs = prefs[Keys.LAST_APPLIED_EPOCH_MS] ?: 0L,
        )
    }

    suspend fun current(): UserPrefsState = stateFlow.first()

    suspend fun setSelectedList(listId: String, clearPin: Boolean = true) {
        context.dataStore.edit {
            it[Keys.SELECTED_LIST_ID] = listId
            if (clearPin) it.remove(Keys.PINNED_VERSE_ID)
        }
    }

    suspend fun setPinnedVerse(verseId: String?) {
        context.dataStore.edit {
            if (verseId.isNullOrBlank()) {
                it.remove(Keys.PINNED_VERSE_ID)
            } else {
                it[Keys.PINNED_VERSE_ID] = verseId
            }
        }
    }

    suspend fun setSelectedBackdrop(backdropId: String) {
        context.dataStore.edit { it[Keys.BACKDROP_ID] = backdropId }
    }

    suspend fun setOutputMode(mode: OutputMode) {
        context.dataStore.edit { it[Keys.OUTPUT_MODE] = mode.name }
    }

    suspend fun setTarget(target: WallpaperTarget) {
        context.dataStore.edit { it[Keys.WALLPAPER_TARGET] = target.name }
    }

    suspend fun setAutoSwitchEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SWITCH] = enabled }
    }

    suspend fun setScheduleConfig(config: ScheduleConfig) {
        context.dataStore.edit {
            it[Keys.SCHEDULE_CADENCE] = config.cadence.name
            it[Keys.SCHEDULE_DAY_OF_WEEK] = config.dayOfWeekValue.coerceIn(1, 7)
            it[Keys.SCHEDULE_HOUR] = config.hour.coerceIn(0, 23)
            it[Keys.SCHEDULE_MINUTE] = config.minute.coerceIn(0, 59)
        }
    }

    suspend fun addCuratedList(listId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.ADDED_CURATED_IDS] ?: setOf(PlanId.ADULT_2027.slug)
            prefs[Keys.ADDED_CURATED_IDS] = current + listId
        }
    }

    suspend fun removeCuratedList(listId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.ADDED_CURATED_IDS] ?: setOf(PlanId.ADULT_2027.slug)
            prefs[Keys.ADDED_CURATED_IDS] = current - listId
        }
    }

    suspend fun setWasWidgetPlaced(placed: Boolean) {
        context.dataStore.edit { it[Keys.WAS_WIDGET_PLACED] = placed }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setThemeAppearance(appearance: ThemeAppearance) {
        context.dataStore.edit { it[Keys.THEME_APPEARANCE] = appearance.name }
    }

    suspend fun setThemeAccent(accent: ThemeAccent) {
        context.dataStore.edit { it[Keys.THEME_ACCENT] = accent.name }
    }

    private fun readStudioStyle(prefs: Preferences): StudioStyle {
        val legacyFont = VerseFont.fromName(prefs[Keys.FONT])
        val fontId = prefs[Keys.FONT_ID]?.takeIf { it.isNotBlank() } ?: legacyFont.name.lowercase()
        return StudioStyle(
            alignment = VerseAlignment.fromName(prefs[Keys.ALIGNMENT]),
            font = legacyFont,
            fontId = fontId,
            textColorArgb = prefs[Keys.TEXT_COLOR] ?: 0xFFFFFFFF.toInt(),
            textOpacity = (prefs[Keys.TEXT_OPACITY] ?: 1.0f).coerceIn(0.35f, 1.0f),
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.75f, 1.40f),
            lineHeightMultiplier = (prefs[Keys.LINE_HEIGHT] ?: 1.24f).coerceIn(0.95f, 1.65f),
            letterSpacingEm = (prefs[Keys.LETTER_SPACING] ?: 0.0f).coerceIn(-0.02f, 0.18f),
            blurRadius = (prefs[Keys.BLUR_RADIUS] ?: 0f).coerceIn(0f, 25f),
            brightness = (prefs[Keys.BRIGHTNESS] ?: 0f).coerceIn(-0.6f, 0.3f),
            hueColorArgb = prefs[Keys.HUE_COLOR] ?: 0xFF050914.toInt(),
            scrimOpacity = (prefs[Keys.SCRIM_OPACITY] ?: 0.42f).coerceIn(0.0f, 0.85f),
            verticalZone = VerticalZone.fromName(prefs[Keys.VERTICAL_ZONE]),
            verticalOffsetFraction = (prefs[Keys.VERTICAL_OFFSET] ?: 0.0f).coerceIn(-0.18f, 0.18f),
            horizontalPaddingFraction = (prefs[Keys.HORIZONTAL_PADDING] ?: 0.10f).coerceIn(0.05f, 0.22f),
            showWeekBadge = prefs[Keys.SHOW_WEEK_BADGE] ?: true,
            badgeTimeMode = BadgeTimeMode.fromName(prefs[Keys.BADGE_TIME_MODE]),
            showBadgeTags = prefs[Keys.SHOW_BADGE_TAGS] ?: true,
            badgeFrameStyle = BadgeFrameStyle.fromName(prefs[Keys.BADGE_FRAME_STYLE]),
            widgetCardColorArgb = prefs[Keys.WIDGET_CARD_COLOR] ?: 0xFF0B1122.toInt(),
            widgetCardOpacity = (prefs[Keys.WIDGET_CARD_OPACITY] ?: 0.86f).coerceIn(0.0f, 1.0f),
        )
    }

    suspend fun updateStyle(transform: (StudioStyle) -> StudioStyle) {
        context.dataStore.edit { prefs ->
            val current = readStudioStyle(prefs)
            val next = transform(current)
            prefs[Keys.ALIGNMENT] = next.alignment.name
            prefs[Keys.FONT] = next.font.name
            prefs[Keys.FONT_ID] = next.fontId
            prefs[Keys.TEXT_COLOR] = next.textColorArgb
            prefs[Keys.TEXT_OPACITY] = next.textOpacity.coerceIn(0.35f, 1.0f)
            prefs[Keys.FONT_SCALE] = next.fontScale.coerceIn(0.75f, 1.40f)
            prefs[Keys.LINE_HEIGHT] = next.lineHeightMultiplier.coerceIn(0.95f, 1.65f)
            prefs[Keys.LETTER_SPACING] = next.letterSpacingEm.coerceIn(-0.02f, 0.18f)
            prefs[Keys.BLUR_RADIUS] = next.blurRadius.coerceIn(0f, 25f)
            prefs[Keys.BRIGHTNESS] = next.brightness.coerceIn(-0.6f, 0.3f)
            prefs[Keys.HUE_COLOR] = next.hueColorArgb
            prefs[Keys.SCRIM_OPACITY] = next.scrimOpacity.coerceIn(0.0f, 0.85f)
            prefs[Keys.VERTICAL_ZONE] = next.verticalZone.name
            prefs[Keys.VERTICAL_OFFSET] = next.verticalOffsetFraction.coerceIn(-0.18f, 0.18f)
            prefs[Keys.HORIZONTAL_PADDING] = next.horizontalPaddingFraction.coerceIn(0.05f, 0.22f)
            prefs[Keys.SHOW_WEEK_BADGE] = next.showWeekBadge
            prefs[Keys.BADGE_TIME_MODE] = next.badgeTimeMode.name
            prefs[Keys.SHOW_BADGE_TAGS] = next.showBadgeTags
            prefs[Keys.BADGE_FRAME_STYLE] = next.badgeFrameStyle.name
            prefs[Keys.WIDGET_CARD_COLOR] = next.widgetCardColorArgb
            prefs[Keys.WIDGET_CARD_OPACITY] = next.widgetCardOpacity.coerceIn(0.0f, 1.0f)
        }
    }

    suspend fun recordApplied(verseId: String, epochMs: Long = System.currentTimeMillis()) {
        context.dataStore.edit {
            it[Keys.LAST_APPLIED_VERSE_ID] = verseId
            it[Keys.LAST_APPLIED_EPOCH_MS] = epochMs
        }
    }
}
