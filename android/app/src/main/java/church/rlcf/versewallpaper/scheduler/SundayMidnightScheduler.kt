package church.rlcf.versewallpaper.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.DayOfWeek
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.TimeUnit

object SundayMidnightScheduler {

    const val ACTION_SUNDAY_SWITCH = "church.rlcf.versewallpaper.ACTION_SUNDAY_SWITCH"
    private const val REQUEST_CODE = 202601
    private const val WORK_NAME = "rlcf_sunday_safety_check"

    fun nextSundayMidnight(now: ZonedDateTime = ZonedDateTime.now()): ZonedDateTime {
        // Always strictly in the future: if today is Sunday 00:05, next() returns next Sunday 00:00.
        return now.toLocalDate()
            .with(TemporalAdjusters.next(DayOfWeek.SUNDAY))
            .atStartOfDay(now.zone)
    }

    fun nextSundayMidnightMillis(now: ZonedDateTime = ZonedDateTime.now()): Long {
        return nextSundayMidnight(now).toInstant().toEpochMilli()
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    fun scheduleNext(context: Context, now: ZonedDateTime = ZonedDateTime.now()) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAtMillis = nextSundayMidnightMillis(now)
        val intent = buildPendingIntent(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, intent)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, intent)
        }

        val safetyWork = PeriodicWorkRequestBuilder<SundaySafetyWorker>(12, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            safetyWork,
        )
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(buildPendingIntent(context))
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    private fun buildPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, WallpaperAlarmReceiver::class.java).apply {
            action = ACTION_SUNDAY_SWITCH
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
