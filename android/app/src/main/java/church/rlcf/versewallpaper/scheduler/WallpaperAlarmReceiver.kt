package church.rlcf.versewallpaper.scheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import church.rlcf.versewallpaper.data.UserPreferences
import church.rlcf.versewallpaper.data.VerseRepository
import church.rlcf.versewallpaper.wallpaper.WallpaperSyncRunner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WallpaperAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferences(appContext)
                val state = prefs.current()
                if (!state.autoSwitchEnabled) {
                    SundayMidnightScheduler.cancel(appContext)
                    return@launch
                }

                val isWeeklyTrigger = action == SundayMidnightScheduler.ACTION_SUNDAY_SWITCH
                val isSystemRecovery = action == Intent.ACTION_BOOT_COMPLETED ||
                    action == Intent.ACTION_TIME_CHANGED ||
                    action == Intent.ACTION_TIMEZONE_CHANGED

                if (isWeeklyTrigger || isSystemRecovery) {
                    val verse = VerseRepository(appContext).getActiveVerse(
                        listId = state.selectedListId,
                        pinnedVerseId = state.pinnedVerseId,
                        cadence = state.scheduleConfig.cadence,
                    )
                    if (isWeeklyTrigger || state.lastAppliedVerseId != verse.id) {
                        WallpaperSyncRunner.applyVerseAndRecord(appContext, prefs, state, verse)
                    }
                    SundayMidnightScheduler.scheduleNext(appContext, state.scheduleConfig)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
