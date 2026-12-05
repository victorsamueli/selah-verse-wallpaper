package church.rlcf.versewallpaper.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DelimitedVerseParserTest {

    @Test
    fun `parses csv with quoted commas, bom, and semicolon tags`() {
        val csv = "\uFEFFverse,reference,tags,translation\n" +
            "\"For God so loved the world, that He gave His only Son.\",John 3:16,\"love;gospel\",NASB\n" +
            "\"The Lord is my shepherd, I shall not want.\",Psalm 23:1,peace|trust,ESV\n"

        val result = DelimitedVerseParser.parse(csv)
        assertEquals(',', result.detectedDelimiter)
        assertEquals(0, result.skippedRows)
        assertEquals(2, result.verses.size)
        assertEquals("For God so loved the world, that He gave His only Son.", result.verses[0].text)
        assertEquals("John 3:16", result.verses[0].reference)
        assertEquals(listOf("love", "gospel"), result.verses[0].tags)
        assertEquals("NASB", result.verses[0].translation)
        assertEquals(listOf("peace", "trust"), result.verses[1].tags)
    }

    @Test
    fun `parses tsv and skips blank rows`() {
        val tsv = "scripture\tref\ttag\n" +
            "Rejoice in the Lord always.\tPhilippians 4:4\tjoy, worship\n" +
            "\tMissingVerse\t\n"

        val result = DelimitedVerseParser.parse(tsv)
        assertEquals('\t', result.detectedDelimiter)
        assertEquals(1, result.skippedRows)
        assertEquals(1, result.verses.size)
        assertEquals("Philippians 4:4", result.verses[0].reference)
        assertEquals(listOf("joy", "worship"), result.verses[0].tags)
        assertEquals("WEEK 1", result.verses[0].weekBadgeText)
    }

    @Test
    fun `sample csv round-trips cleanly`() {
        val sample = DelimitedVerseParser.generateSampleCsv()
        val parsed = DelimitedVerseParser.parse(sample)
        assertTrue(parsed.verses.size >= 3)
        assertEquals(0, parsed.skippedRows)
    }
}
