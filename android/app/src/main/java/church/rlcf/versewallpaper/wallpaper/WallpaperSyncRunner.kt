package church.rlcf.versewallpaper.wallpaper

import android.content.Context
import church.rlcf.versewallpaper.data.AppearanceSettings
import church.rlcf.versewallpaper.data.PlanPackageManager
import church.rlcf.versewallpaper.data.UserPreferences
import church.rlcf.versewallpaper.data.UserPrefsState
import church.rlcf.versewallpaper.data.VerseItem

object WallpaperSyncRunner {

    suspend fun applyVerseAndRecord(
        context: Context,
        prefs: UserPreferences,
        state: UserPrefsState,
        verse: VerseItem,
    ) {
        val pkgManager = PlanPackageManager(context)
        val renderer = VerseWallpaperRenderer(context, pkgManager)
        val bitmap = renderer.renderForDevice(
            planId = state.selectedPlan,
            verse = verse,
            appearance = AppearanceSettings(
                scrimOpacity = state.scrimOpacity,
                fontScale = state.fontScale,
            ),
        )
        try {
            WallpaperApplier(context).applyBitmap(bitmap, state.target)
            prefs.recordApplied(verse.id)
        } finally {
            bitmap.recycle()
        }
    }
}
