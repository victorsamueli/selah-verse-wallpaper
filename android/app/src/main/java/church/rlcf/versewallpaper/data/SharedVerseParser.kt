package church.rlcf.versewallpaper.data

/**
 * Parses Bible verses pasted by the user or shared directly from external Bible apps
 * (YouVersion, Bible Gateway, Olive Tree, Blue Letter Bible, etc.) via ACTION_SEND.
 */
object SharedVerseParser {

    data class ParsedVerse(
        val text: String,
        val reference: String,
        val translation: String,
    )

    private val URL_REGEX = Regex("""https?://\S+""", RegexOption.IGNORE_CASE)
    private val KNOWN_TRANSLATIONS = setOf(
        "NASB1995", "NASB2020", "NASB", "ESV", "NIV", "NKJV", "KJV",
        "NLT", "CSB", "HCSB", "AMP", "MSG", "NET", "RSV", "NRSV", "TLB", "WEB", "BSB",
    )

    // Matches e.g. "1 Corinthians 13:4-7", "Psalm 23:1", "2 Tim 1:7", "Song of Solomon 2:1"
    private val REFERENCE_REGEX = Regex(
        """\b((?:[1-3]\s+)?[A-Z][a-zA-Z]+(?:\s+of\s+[A-Z][a-zA-Z]+)?\s+\d{1,3}:\d{1,3}(?:\s*[-–—]\s*\d{1,3})?)\b"""
    )

    fun parse(rawInput: String): ParsedVerse {
        val withoutUrls = URL_REGEX.replace(rawInput, " ")
            .replace("\r\n", "\n")
            .replace("\r", "\n")
            .lines()
            .map { it.trim() }
            .filterNot { line ->
                line.isEmpty() ||
                    line.startsWith("Shared from", ignoreCase = true) ||
                    line.startsWith("Download ", ignoreCase = true)
            }
            .joinToString("\n")
            .trim()

        if (withoutUrls.isEmpty()) {
            return ParsedVerse(text = "", reference = "", translation = "")
        }

        val refMatches = REFERENCE_REGEX.findAll(withoutUrls).toList()
        if (refMatches.isEmpty()) {
            return ParsedVerse(
                text = cleanQuotes(withoutUrls),
                reference = "",
                translation = "",
            )
        }

        // Prefer a reference that appears at the start or end (most common in Bible app shares)
        val firstMatch = refMatches.first()
        val lastMatch = refMatches.last()
        val chosenRefMatch = if (firstMatch.range.first <= 4) firstMatch else lastMatch

        val reference = chosenRefMatch.groupValues[1].replace(Regex("""\s+"""), " ").trim()

        // Inspect text right after the reference for translation tag like "(ESV)" or "NASB"
        val afterRef = withoutUrls.substring(chosenRefMatch.range.last + 1).trim()
        val leadingTokenAfterRef = afterRef
            .trimStart('(', '[', '-', '—', '–', ',', '.', ' ')
            .split(Regex("""[\s)\],.;\n]+"""))
            .firstOrNull()
            ?.uppercase()
            .orEmpty()

        val translation = if (leadingTokenAfterRef in KNOWN_TRANSLATIONS) {
            leadingTokenAfterRef
        } else {
            ""
        }

        // Remove the reference and optional trailing/adjacent translation token from body text
        var body = buildString {
            append(withoutUrls.substring(0, chosenRefMatch.range.first))
            val skipTranslationLen = if (translation.isNotEmpty()) {
                val transIdx = afterRef.indexOf(translation, ignoreCase = true)
                if (transIdx >= 0) transIdx + translation.length else 0
            } else {
                0
            }
            val remainder = afterRef.substring(skipTranslationLen).trimStart(')', ']', ' ', '-', '—', '–', ',')
            if (remainder.isNotEmpty()) {
                if (isNotEmpty()) append('\n')
                append(remainder)
            }
        }

        body = body.trim()
            .trim('-', '—', '–', ':', '\n', ' ')
            .let { cleanQuotes(it) }

        return ParsedVerse(
            text = body,
            reference = reference,
            translation = translation,
        )
    }

    private fun cleanQuotes(input: String): String {
        var s = input.trim()
        if ((s.startsWith("\"") && s.endsWith("\"")) ||
            (s.startsWith("“") && s.endsWith("”"))
        ) {
            s = s.substring(1, s.length - 1).trim()
        }
        return s
    }
}
