package church.rlcf.versewallpaper.wallpaper

import church.rlcf.versewallpaper.data.BadgeTimeMode
import church.rlcf.versewallpaper.data.ScheduleCadence
import church.rlcf.versewallpaper.data.StudioStyle
import church.rlcf.versewallpaper.data.VerseItem
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class VerseTextLayoutHelperTest {

    private val curatedPromise = VerseItem(
        id = "p1",
        weekNumber = 49,
        verseType = "PRO",
        text = "The Lord is my shepherd",
        reference = "Psalm 23:1",
    )

    private val customVerse = VerseItem(
        id = "c1",
        weekNumber = 3,
        text = "Be strong and courageous",
        reference = "Joshua 1:9",
        tags = listOf("Courage", "Faith"),
    )

    @Test
    fun `auto counter follows weekly vs daily scheduler cadence`() {
        val date = LocalDate.of(2026, 12, 7)
        val weekly = VerseTextLayoutHelper.buildTopBadgeText(
            verse = curatedPromise,
            style = StudioStyle(badgeTimeMode = BadgeTimeMode.AUTO, showBadgeTags = true),
            cadence = ScheduleCadence.WEEKLY,
            today = date,
        )
        val daily = VerseTextLayoutHelper.buildTopBadgeText(
            verse = curatedPromise,
            style = StudioStyle(badgeTimeMode = BadgeTimeMode.AUTO, showBadgeTags = true),
            cadence = ScheduleCadence.DAILY,
            today = date,
        )
        assertEquals("PROMISE · WEEK 49", weekly)
        assertEquals("PROMISE · DAY 341", daily)
    }

    @Test
    fun `year date and none counter modes format accurately with tags`() {
        val date = LocalDate.of(2026, 12, 7)
        assertEquals(
            "COURAGE · 2026",
            VerseTextLayoutHelper.buildTopBadgeText(
                verse = customVerse,
                style = StudioStyle(badgeTimeMode = BadgeTimeMode.YEAR, showBadgeTags = true),
                today = date,
            ),
        )
        assertEquals(
            "COURAGE · DEC 7, 2026",
            VerseTextLayoutHelper.buildTopBadgeText(
                verse = customVerse,
                style = StudioStyle(badgeTimeMode = BadgeTimeMode.DATE, showBadgeTags = true),
                today = date,
            ),
        )
        assertEquals(
            "PROMISE",
            VerseTextLayoutHelper.buildTopBadgeText(
                verse = curatedPromise,
                style = StudioStyle(badgeTimeMode = BadgeTimeMode.NONE, showBadgeTags = true),
                today = date,
            ),
        )
    }

    @Test
    fun `hiding tags or hiding top bar behaves cleanly`() {
        val date = LocalDate.of(2026, 12, 7)
        assertEquals(
            "WEEK 49",
            VerseTextLayoutHelper.buildTopBadgeText(
                verse = curatedPromise,
                style = StudioStyle(badgeTimeMode = BadgeTimeMode.WEEK, showBadgeTags = false),
                today = date,
            ),
        )
        assertEquals(
            "",
            VerseTextLayoutHelper.buildTopBadgeText(
                verse = curatedPromise,
                style = StudioStyle(showWeekBadge = false),
                today = date,
            ),
        )
    }
}
