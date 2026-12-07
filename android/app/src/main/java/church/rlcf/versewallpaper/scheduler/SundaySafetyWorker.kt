package church.rlcf.versewallpaper.scheduler

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import church.rlcf.versewallpaper.data.UserPreferences
import church.rlcf.versewallpaper.data.VerseRepository
import church.rlcf.versewallpaper.wallpaper.WallpaperSyncRunner

/**
 * Backup periodic check in case an OEM killed the Sunday 12:00 AM alarm.
 * Only applies if auto-switch is enabled and the current week's verse hasn't been applied yet.
 */
class SundaySafetyWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = UserPreferences(applicationContext)
        val state = prefs.current()
        if (!state.autoSwitchEnabled) return Result.success()

        val currentVerse = VerseRepository(applicationContext).getActiveVerse(
            listId = state.selectedListId,
            pinnedVerseId = state.pinnedVerseId,
            cadence = state.scheduleConfig.cadence,
        )
        if (state.lastAppliedVerseId != currentVerse.id) {
            WallpaperSyncRunner.applyVerseAndRecord(applicationContext, prefs, state, currentVerse)
        }
        SundayMidnightScheduler.scheduleNext(applicationContext, state.scheduleConfig)
        return Result.success()
    }
}
