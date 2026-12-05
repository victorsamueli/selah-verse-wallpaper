package church.rlcf.versewallpaper.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "rlcf_verse_prefs")

data class UserPrefsState(
    val selectedPlan: PlanId = PlanId.ADULT,
    val target: WallpaperTarget = WallpaperTarget.BOTH,
    val autoSwitchEnabled: Boolean = true,
    val scrimOpacity: Float = 0.44f,
    val fontScale: Float = 1.0f,
    val lastAppliedVerseId: String? = null,
    val lastAppliedEpochMs: Long = 0L,
)

class UserPreferences(private val context: Context) {

    private object Keys {
        val SELECTED_PLAN = stringPreferencesKey("selected_plan")
        val WALLPAPER_TARGET = stringPreferencesKey("wallpaper_target")
        val AUTO_SWITCH = booleanPreferencesKey("auto_switch_enabled")
        val SCRIM_OPACITY = floatPreferencesKey("scrim_opacity")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val LAST_APPLIED_VERSE_ID = stringPreferencesKey("last_applied_verse_id")
        val LAST_APPLIED_EPOCH_MS = longPreferencesKey("last_applied_epoch_ms")
    }

    val stateFlow: Flow<UserPrefsState> = context.dataStore.data.map { prefs ->
        UserPrefsState(
            selectedPlan = PlanId.fromSlug(prefs[Keys.SELECTED_PLAN] ?: PlanId.ADULT.slug),
            target = WallpaperTarget.fromName(prefs[Keys.WALLPAPER_TARGET]),
            autoSwitchEnabled = prefs[Keys.AUTO_SWITCH] ?: true,
            scrimOpacity = (prefs[Keys.SCRIM_OPACITY] ?: 0.44f).coerceIn(0.15f, 0.80f),
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.80f, 1.35f),
            lastAppliedVerseId = prefs[Keys.LAST_APPLIED_VERSE_ID],
            lastAppliedEpochMs = prefs[Keys.LAST_APPLIED_EPOCH_MS] ?: 0L,
        )
    }

    suspend fun current(): UserPrefsState = stateFlow.first()

    suspend fun setSelectedPlan(planId: PlanId) {
        context.dataStore.edit { it[Keys.SELECTED_PLAN] = planId.slug }
    }

    suspend fun setTarget(target: WallpaperTarget) {
        context.dataStore.edit { it[Keys.WALLPAPER_TARGET] = target.name }
    }

    suspend fun setAutoSwitchEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SWITCH] = enabled }
    }

    suspend fun setScrimOpacity(opacity: Float) {
        context.dataStore.edit { it[Keys.SCRIM_OPACITY] = opacity.coerceIn(0.15f, 0.80f) }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.80f, 1.35f) }
    }

    suspend fun recordApplied(verseId: String, epochMs: Long = System.currentTimeMillis()) {
        context.dataStore.edit {
            it[Keys.LAST_APPLIED_VERSE_ID] = verseId
            it[Keys.LAST_APPLIED_EPOCH_MS] = epochMs
        }
    }
}
