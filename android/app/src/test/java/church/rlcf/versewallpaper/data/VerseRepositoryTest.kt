package church.rlcf.versewallpaper.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class VerseRepositoryTest {

    private val sampleVerses = listOf(
        VerseItem("v1", 1, "2026-01-04", "PRO", "Verse 1", "Deuteronomy 30:11", "NASB", "01.webp"),
        VerseItem("v2", 2, "2026-01-11", "CMD", "Verse 2", "Psalm 66:18", "NASB", "02.webp"),
        VerseItem("v3", 49, "2026-12-06", "PRO", "Verse 49", "Philippians 1:20", "NASB", "49.webp"),
    )

    @Test
    fun `matches exact sunday date in 2026`() {
        val result = VerseRepository.resolveVerseForDate(sampleVerses, LocalDate.of(2026, 1, 11))
        assertEquals("v2", result.id)
        assertEquals("COMMAND · WEEK 2", result.weekBadgeText)
    }

    @Test
    fun `matches mid-week date to previous sunday`() {
        val result = VerseRepository.resolveVerseForDate(sampleVerses, LocalDate.of(2026, 1, 9))
        assertEquals("v1", result.id)
        assertEquals("PROMISE · WEEK 1", result.weekBadgeText)
    }

    @Test
    fun `before first sunday returns week 1`() {
        val result = VerseRepository.resolveVerseForDate(sampleVerses, LocalDate.of(2026, 1, 1))
        assertEquals("v1", result.id)
    }

    @Test
    fun `custom list rotates by week of year`() {
        val custom = listOf(
            VerseItem("c1", 1, text = "Custom 1", reference = "John 1:1"),
            VerseItem("c2", 2, text = "Custom 2", reference = "John 1:2"),
        )
        val week1 = VerseRepository.resolveVerseForDate(custom, LocalDate.of(2026, 1, 4), isCustom = true)
        val week2 = VerseRepository.resolveVerseForDate(custom, LocalDate.of(2026, 1, 11), isCustom = true)
        assertEquals("c1", week1.id)
        assertEquals("c2", week2.id)
    }

    @Test
    fun `daily cadence rotates day by day`() {
        val day1 = VerseRepository.resolveVerseForDate(
            sampleVerses,
            LocalDate.of(2026, 1, 1),
            cadence = ScheduleCadence.DAILY,
        )
        val day2 = VerseRepository.resolveVerseForDate(
            sampleVerses,
            LocalDate.of(2026, 1, 2),
            cadence = ScheduleCadence.DAILY,
        )
        val day3 = VerseRepository.resolveVerseForDate(
            sampleVerses,
            LocalDate.of(2026, 1, 3),
            cadence = ScheduleCadence.DAILY,
        )
        assertEquals("v1", day1.id)
        assertEquals("v2", day2.id)
        assertEquals("v3", day3.id)
    }

    @Test
    fun `toCsvPreview formats quoted CSV rows cleanly`() {
        val plan = PlanData(
            id = "primary",
            label = "Primary",
            isCustom = false,
            verses = listOf(
                VerseItem(
                    id = "p1",
                    weekNumber = 1,
                    date = "2026-01-04",
                    verseType = "PRO",
                    text = "God is love, always",
                    reference = "1 John 4:8",
                    translation = "NASB",
                    tags = listOf("Love", "Promise"),
                )
            ),
        )
        val csv = VerseRepository.toCsvPreview(plan)
        assertTrue(csv.startsWith("week,date,type,reference,translation,text,tags\n"))
        assertTrue(csv.contains("1,2026-01-04,PRO,1 John 4:8,NASB,\"God is love, always\",Love;Promise"))
    }

    @Test
    fun `default output mode is off and theme defaults cleanly`() {
        assertEquals(OutputMode.NONE, OutputMode.fromName(null))
        assertEquals(ThemeAppearance.SYSTEM, ThemeAppearance.fromName(null))
        assertEquals(ThemeAccent.TEAL, ThemeAccent.migrateLegacyPalette("OCEAN_TEAL"))
    }

    @Test
    fun `resolves 2027 sunday plan across year start midweek and week 52`() {
        val sample2027 = listOf(
            VerseItem("a1", 1, "2027-01-03", "PRO", "Verse 1", "Deuteronomy 30:11", "NASB"),
            VerseItem("a2", 2, "2027-01-10", "CMD", "Verse 2", "Psalm 66:18", "NASB"),
            VerseItem("a52", 52, "2027-12-26", "CMD", "Verse 52", "1 Peter 5:5", "NASB"),
        )
        assertEquals("a1", VerseRepository.resolveVerseForDate(sample2027, LocalDate.of(2027, 1, 1)).id)
        assertEquals("a1", VerseRepository.resolveVerseForDate(sample2027, LocalDate.of(2027, 1, 6)).id)
        assertEquals("a2", VerseRepository.resolveVerseForDate(sample2027, LocalDate.of(2027, 1, 10)).id)
        assertEquals("a52", VerseRepository.resolveVerseForDate(sample2027, LocalDate.of(2027, 12, 26)).id)
        assertEquals(PlanId.ADULT_2027, PlanId.fromSlug("unknown"))
        assertEquals(PlanId.ADULT_2027, PlanId.fromSlug("adult_2027"))
        assertEquals(PlanId.ADULT, PlanId.fromSlug("adult"))
    }
}
