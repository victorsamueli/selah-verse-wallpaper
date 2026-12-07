package church.rlcf.versewallpaper.wallpaper

import android.content.Context
import church.rlcf.versewallpaper.data.OutputMode
import church.rlcf.versewallpaper.data.UserPreferences
import church.rlcf.versewallpaper.data.UserPrefsState
import church.rlcf.versewallpaper.data.VerseItem
import church.rlcf.versewallpaper.data.WallpaperCatalog
import church.rlcf.versewallpaper.widget.SelahWidgetProvider

object WallpaperSyncRunner {

    suspend fun applyVerseAndRecord(
        context: Context,
        prefs: UserPreferences,
        state: UserPrefsState,
        verse: VerseItem,
    ) {
        if (state.outputMode == OutputMode.WALLPAPER_ONLY || state.outputMode == OutputMode.BOTH) {
            val catalog = WallpaperCatalog(context)
            val renderer = VerseWallpaperRenderer(context, catalog)
            val bitmap = renderer.renderForDevice(
                backdropId = state.selectedBackdropId,
                verse = verse,
                style = state.style,
                cadence = state.scheduleConfig.cadence,
            )
            try {
                WallpaperApplier(context).applyBitmap(bitmap, state.target)
            } finally {
                bitmap.recycle()
            }
        }

        if (state.outputMode == OutputMode.WIDGET_ONLY || state.outputMode == OutputMode.BOTH) {
            SelahWidgetProvider.updateAllWidgets(context)
        }

        prefs.recordApplied(verse.id)
    }
}
