package church.rlcf.versewallpaper.data

import org.junit.Assert.assertEquals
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
}
