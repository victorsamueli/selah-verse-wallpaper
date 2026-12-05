package church.rlcf.versewallpaper.data

import java.util.UUID

/**
 * Parses CSV or TSV verse files containing verse text, reference, and tags
 * (plus optional translation, verseType, and weekNumber columns).
 */
object DelimitedVerseParser {

    data class ParseResult(
        val verses: List<VerseItem>,
        val skippedRows: Int,
        val detectedDelimiter: Char,
    )

    fun parse(rawContent: String): ParseResult {
        val cleaned = rawContent.removePrefix("\uFEFF").replace("\r\n", "\n").replace("\r", "\n")
        if (cleaned.isBlank()) {
            return ParseResult(emptyList(), 0, ',')
        }

        val firstNonBlank = cleaned.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty()
        val delimiter = if (firstNonBlank.count { it == '\t' } >= firstNonBlank.count { it == ',' } &&
            firstNonBlank.contains('\t')
        ) {
            '\t'
        } else {
            ','
        }

        val rows = parseRows(cleaned, delimiter).filter { row -> row.any { it.isNotBlank() } }
        if (rows.isEmpty()) return ParseResult(emptyList(), 0, delimiter)

        val firstRowLower = rows.first().map { it.trim().lowercase() }
        val hasHeader = firstRowLower.any {
            it in setOf("verse", "text", "scripture", "reference", "ref", "tags", "tag")
        }

        var verseCol = 0
        var refCol = 1
        var tagsCol = 2
        var translationCol = -1
        var typeCol = -1
        var weekCol = -1
        val dataStartIndex: Int

        if (hasHeader) {
            verseCol = firstRowLower.indexOfFirst { it in setOf("verse", "text", "scripture") }
                .takeIf { it >= 0 } ?: 0
            refCol = firstRowLower.indexOfFirst { it in setOf("reference", "ref") }
                .takeIf { it >= 0 } ?: 1
            tagsCol = firstRowLower.indexOfFirst { it in setOf("tags", "tag", "category", "categories") }
            translationCol = firstRowLower.indexOfFirst { it in setOf("translation", "version") }
            typeCol = firstRowLower.indexOfFirst { it in setOf("type", "versetype") }
            weekCol = firstRowLower.indexOfFirst { it in setOf("week", "weeknumber", "week_number") }
            dataStartIndex = 1
        } else {
            dataStartIndex = 0
        }

        val verses = mutableListOf<VerseItem>()
        var skipped = 0

        for (i in dataStartIndex until rows.size) {
            val row = rows[i]
            val verseText = row.getOrNull(verseCol)?.trim().orEmpty()
            val reference = row.getOrNull(refCol)?.trim().orEmpty()
            if (verseText.isEmpty() || reference.isEmpty()) {
                skipped++
                continue
            }

            val rawTags = if (tagsCol >= 0) row.getOrNull(tagsCol).orEmpty() else ""
            val tags = rawTags.split(';', '|', ',')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()

            val translation = if (translationCol >= 0) row.getOrNull(translationCol)?.trim().orEmpty() else ""
            val verseType = if (typeCol >= 0) row.getOrNull(typeCol)?.trim().orEmpty() else ""
            val weekNum = if (weekCol >= 0) {
                row.getOrNull(weekCol)?.trim()?.toIntOrNull() ?: (verses.size + 1)
            } else {
                verses.size + 1
            }

            verses += VerseItem(
                id = "custom_${UUID.randomUUID()}",
                weekNumber = weekNum.coerceAtLeast(1),
                verseType = verseType,
                text = verseText,
                reference = reference,
                translation = translation,
                tags = tags,
            )
        }

        return ParseResult(verses, skipped, delimiter)
    }

    fun generateSampleCsv(): String = buildString {
        appendLine("verse,reference,tags,translation")
        appendLine("\"For God has not given us a spirit of timidity, but of power and love and discipline.\",\"2 Timothy 1:7\",\"courage;peace\",NASB")
        appendLine("\"The Lord is my shepherd, I shall not want.\",\"Psalm 23:1\",\"comfort;trust\",NASB")
        appendLine("\"Be strong and courageous! Do not tremble or be dismayed, for the Lord your God is with you wherever you go.\",\"Joshua 1:9\",\"courage;promise\",NASB")
    }

    private fun parseRows(input: String, delimiter: Char): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var currentRow = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0

        while (i < input.length) {
            val c = input[i]
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < input.length && input[i + 1] == '"') {
                        field.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    field.append(c)
                }
            } else {
                when (c) {
                    '"' -> inQuotes = true
                    delimiter -> {
                        currentRow.add(field.toString())
                        field.clear()
                    }
                    '\n' -> {
                        currentRow.add(field.toString())
                        rows.add(currentRow)
                        currentRow = mutableListOf()
                        field.clear()
                    }
                    else -> field.append(c)
                }
            }
            i++
        }

        if (field.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(field.toString())
            rows.add(currentRow)
        }
        return rows
    }
}
