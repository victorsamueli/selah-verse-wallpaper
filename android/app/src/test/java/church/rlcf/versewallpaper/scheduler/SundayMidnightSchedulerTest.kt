package church.rlcf.versewallpaper.scheduler

import church.rlcf.versewallpaper.data.ScheduleCadence
import church.rlcf.versewallpaper.data.ScheduleConfig
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.ZoneId
import java.time.ZonedDateTime

class SundayMidnightSchedulerTest {

    @Test
    fun `saturday night schedules upcoming sunday 00_00`() {
        val zone = ZoneId.of("America/Denver")
        val satNight = ZonedDateTime.of(2026, 12, 5, 23, 59, 30, 0, zone)
        val next = SundayMidnightScheduler.nextSundayMidnight(satNight)

        assertEquals(DayOfWeek.SUNDAY, next.dayOfWeek)
        assertEquals(2026, next.year)
        assertEquals(12, next.monthValue)
        assertEquals(6, next.dayOfMonth)
        assertEquals(0, next.hour)
        assertEquals(0, next.minute)
    }

    @Test
    fun `sunday morning schedules next weeks sunday 00_00`() {
        val zone = ZoneId.of("Asia/Kolkata")
        val sunMorning = ZonedDateTime.of(2026, 12, 6, 0, 1, 0, 0, zone)
        val next = SundayMidnightScheduler.nextSundayMidnight(sunMorning)

        assertEquals(DayOfWeek.SUNDAY, next.dayOfWeek)
        assertEquals(13, next.dayOfMonth)
        assertEquals(0, next.hour)
    }

    @Test
    fun `weekly custom weekday and time schedules same day when strictly later`() {
        val zone = ZoneId.of("Asia/Kolkata")
        val mondayMorning = ZonedDateTime.of(2026, 12, 7, 6, 15, 0, 0, zone)
        val config = ScheduleConfig(
            cadence = ScheduleCadence.WEEKLY,
            dayOfWeekValue = DayOfWeek.MONDAY.value,
            hour = 8,
            minute = 30,
        )
        val next = SundayMidnightScheduler.nextTrigger(mondayMorning, config)

        assertEquals(DayOfWeek.MONDAY, next.dayOfWeek)
        assertEquals(7, next.dayOfMonth)
        assertEquals(8, next.hour)
        assertEquals(30, next.minute)
    }

    @Test
    fun `daily cadence schedules tomorrow when target time already passed`() {
        val zone = ZoneId.of("UTC")
        val noon = ZonedDateTime.of(2026, 12, 7, 12, 0, 0, 0, zone)
        val config = ScheduleConfig(
            cadence = ScheduleCadence.DAILY,
            hour = 7,
            minute = 45,
        )
        val next = SundayMidnightScheduler.nextTrigger(noon, config)

        assertEquals(8, next.dayOfMonth)
        assertEquals(7, next.hour)
        assertEquals(45, next.minute)
    }

    @Test
    fun `daily cadence schedules today when target time is in future`() {
        val zone = ZoneId.of("UTC")
        val early = ZonedDateTime.of(2026, 12, 7, 6, 0, 0, 0, zone)
        val config = ScheduleConfig(
            cadence = ScheduleCadence.DAILY,
            hour = 7,
            minute = 45,
        )
        val next = SundayMidnightScheduler.nextTrigger(early, config)

        assertEquals(7, next.dayOfMonth)
        assertEquals(7, next.hour)
        assertEquals(45, next.minute)
    }
}
