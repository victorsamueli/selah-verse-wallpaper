package church.rlcf.versewallpaper.scheduler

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
}
