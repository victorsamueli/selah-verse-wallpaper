package church.rlcf.versewallpaper.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SharedVerseParserTest {

    @Test
    fun `parses youversion share with quotes and url`() {
        val shared = """
            "For God so loved the world, that He gave His only Son, that whoever believes in Him shall not perish, but have eternal life."
            John 3:16 NASB
            https://bible.com/100/jhn.3.16.NASB
        """.trimIndent()

        val parsed = SharedVerseParser.parse(shared)
        assertEquals(
            "For God so loved the world, that He gave His only Son, that whoever believes in Him shall not perish, but have eternal life.",
            parsed.text,
        )
        assertEquals("John 3:16", parsed.reference)
        assertEquals("NASB", parsed.translation)
    }

    @Test
    fun `parses reference-first bible gateway share`() {
        val shared = """
            1 Corinthians 13:4-5 (ESV)
            Love is patient and kind; love does not envy or boast.
        """.trimIndent()

        val parsed = SharedVerseParser.parse(shared)
        assertEquals("Love is patient and kind; love does not envy or boast.", parsed.text)
        assertEquals("1 Corinthians 13:4-5", parsed.reference)
        assertEquals("ESV", parsed.translation)
    }

    @Test
    fun `falls back cleanly when no reference detected`() {
        val parsed = SharedVerseParser.parse("Be still and know that I am God.")
        assertEquals("Be still and know that I am God.", parsed.text)
        assertEquals("", parsed.reference)
        assertEquals("", parsed.translation)
    }
}
