package church.rlcf.versewallpaper.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import church.rlcf.versewallpaper.data.ScheduleCadence
import church.rlcf.versewallpaper.data.ScheduleConfig
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.TimeUnit

object SundayMidnightScheduler {

    const val ACTION_SUNDAY_SWITCH = "church.rlcf.versewallpaper.ACTION_SUNDAY_SWITCH"
    private const val REQUEST_CODE = 202601
    private const val WORK_NAME = "rlcf_sunday_safety_check"

    fun nextTrigger(
        now: ZonedDateTime = ZonedDateTime.now(),
        config: ScheduleConfig = ScheduleConfig(),
    ): ZonedDateTime {
        val targetTime = LocalTime.of(config.hour.coerceIn(0, 23), config.minute.coerceIn(0, 59))
        return when (config.cadence) {
            ScheduleCadence.DAILY -> {
                val todayAtTarget = now.toLocalDate().atTime(targetTime).atZone(now.zone)
                if (todayAtTarget.isAfter(now)) todayAtTarget else todayAtTarget.plusDays(1)
            }
            ScheduleCadence.WEEKLY -> {
                val sameOrNextDay = now.toLocalDate()
                    .with(TemporalAdjusters.nextOrSame(config.dayOfWeek))
                    .atTime(targetTime)
                    .atZone(now.zone)
                if (sameOrNextDay.isAfter(now)) sameOrNextDay else sameOrNextDay.plusWeeks(1)
            }
        }
    }

    fun nextTriggerMillis(
        now: ZonedDateTime = ZonedDateTime.now(),
        config: ScheduleConfig = ScheduleConfig(),
    ): Long = nextTrigger(now, config).toInstant().toEpochMilli()

    fun nextSundayMidnight(now: ZonedDateTime = ZonedDateTime.now()): ZonedDateTime {
        return nextTrigger(
            now = now,
            config = ScheduleConfig(
                cadence = ScheduleCadence.WEEKLY,
                dayOfWeekValue = DayOfWeek.SUNDAY.value,
                hour = 0,
                minute = 0,
            ),
        )
    }

    fun nextSundayMidnightMillis(now: ZonedDateTime = ZonedDateTime.now()): Long {
        return nextSundayMidnight(now).toInstant().toEpochMilli()
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    fun scheduleNext(
        context: Context,
        config: ScheduleConfig = ScheduleConfig(),
        now: ZonedDateTime = ZonedDateTime.now(),
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAtMillis = nextTriggerMillis(now, config)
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
