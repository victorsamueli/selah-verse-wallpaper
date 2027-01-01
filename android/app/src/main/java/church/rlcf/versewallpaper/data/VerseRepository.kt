package church.rlcf.versewallpaper.data

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.time.LocalDate
import java.util.UUID

class VerseRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    private var cachedBuiltInPlans: List<PlanData>? = null

    private val customFile: File
        get() = File(context.filesDir, "custom_lists.json")

    fun loadBuiltInPlans(): List<PlanData> {
        return cachedBuiltInPlans ?: run {
            val assetPaths = listOf("plans/rlcf_2027_plans.json", "plans/rlcf_2026_plans.json")
            val combined = assetPaths.flatMap { path ->
                runCatching {
                    val raw = context.assets.open(path)
                        .bufferedReader()
                        .use { it.readText() }
                    json.decodeFromString<PlansBundle>(raw).plans
                }.getOrDefault(emptyList())
            }
            combined.also { cachedBuiltInPlans = it }
        }
    }

    fun loadCustomLists(): List<PlanData> {
        val file = customFile
        if (!file.exists()) return emptyList()
        return runCatching {
            json.decodeFromString<CustomListsStorage>(file.readText()).lists
        }.getOrDefault(emptyList())
    }

    fun loadVisibleLists(addedCuratedIds: Set<String>): List<PlanData> {
        val curated = loadBuiltInPlans().filter { it.id in addedCuratedIds }
        return curated + loadCustomLists()
    }

    fun loadAllLists(): List<PlanData> = loadBuiltInPlans() + loadCustomLists()

    fun getList(listId: String): PlanData {
        val all = loadAllLists()
        return all.firstOrNull { it.id == listId } ?: all.first()
    }

    fun getActiveVerse(
        listId: String,
        pinnedVerseId: String? = null,
        today: LocalDate = LocalDate.now(),
        cadence: ScheduleCadence = ScheduleCadence.WEEKLY,
    ): VerseItem {
        val list = getList(listId)
        if (!pinnedVerseId.isNullOrBlank()) {
            list.verses.firstOrNull { it.id == pinnedVerseId }?.let { return it }
        }
        return if (list.verses.isEmpty()) {
            VerseItem(
                id = "empty_placeholder",
                weekNumber = 1,
                text = "Add or import a verse to preview it here.",
                reference = "Selah",
            )
        } else {
            resolveVerseForDate(list.verses, today, isCustom = list.isCustom, cadence = cadence)
        }
    }

    fun createCustomList(name: String, initialVerses: List<VerseItem> = emptyList()): PlanData {
        val existing = loadCustomLists().toMutableList()
        val newList = PlanData(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            label = name.trim().ifEmpty { "My Verse List" },
            year = LocalDate.now().year,
            isCustom = true,
            verses = renumberWeeks(initialVerses),
        )
        existing += newList
        saveCustomLists(existing)
        return newList
    }

    fun importDelimitedList(listName: String, rawContent: String): Pair<PlanData, DelimitedVerseParser.ParseResult> {
        val parsed = DelimitedVerseParser.parse(rawContent)
        val created = createCustomList(listName, parsed.verses)
        return created to parsed
    }

    fun deleteCustomList(listId: String) {
        if (isBuiltInId(listId)) return
        val filtered = loadCustomLists().filterNot { it.id == listId }
        saveCustomLists(filtered)
    }

    fun addOrUpdateCustomVerse(listId: String, verse: VerseItem) {
        if (isBuiltInId(listId)) return
        val lists = loadCustomLists().toMutableList()
        val idx = lists.indexOfFirst { it.id == listId }
        if (idx < 0 || !lists[idx].isCustom) return
        val current = lists[idx]
        val updatedVerses = current.verses.toMutableList()
        val existingIdx = updatedVerses.indexOfFirst { it.id == verse.id }
        if (existingIdx >= 0) {
            updatedVerses[existingIdx] = verse
        } else {
            updatedVerses += verse.copy(weekNumber = updatedVerses.size + 1)
        }
        lists[idx] = current.copy(verses = renumberWeeks(updatedVerses))
        saveCustomLists(lists)
    }

    fun deleteCustomVerse(listId: String, verseId: String) {
        if (isBuiltInId(listId)) return
        val lists = loadCustomLists().toMutableList()
        val idx = lists.indexOfFirst { it.id == listId }
        if (idx < 0 || !lists[idx].isCustom) return
        val current = lists[idx]
        val remaining = current.verses.filterNot { it.id == verseId }
        lists[idx] = current.copy(verses = renumberWeeks(remaining))
        saveCustomLists(lists)
    }

    private fun isBuiltInId(listId: String): Boolean =
        loadBuiltInPlans().any { it.id == listId }

    private fun saveCustomLists(lists: List<PlanData>) {
        customFile.writeText(json.encodeToString(CustomListsStorage(lists)))
    }

    private fun renumberWeeks(verses: List<VerseItem>): List<VerseItem> =
        verses.mapIndexed { idx, v -> v.copy(weekNumber = idx + 1) }

    companion object {
        fun toCsvPreview(plan: PlanData): String {
            fun csvCell(value: String): String {
                val escaped = value.replace("\"", "\"\"")
                return if (escaped.contains(',') || escaped.contains('"') || escaped.contains('\n')) {
                    "\"$escaped\""
                } else {
                    escaped
                }
            }
            val header = "week,date,type,reference,translation,text,tags"
            val rows = plan.verses.joinToString("\n") { v ->
                listOf(
                    v.weekNumber.toString(),
                    csvCell(v.date),
                    csvCell(v.verseType),
                    csvCell(v.reference),
                    csvCell(v.translation),
                    csvCell(v.text),
                    csvCell(v.tags.joinToString(";")),
                ).joinToString(",")
            }
            return "$header\n$rows"
        }

        fun resolveVerseForDate(
            verses: List<VerseItem>,
            today: LocalDate,
            isCustom: Boolean = false,
            cadence: ScheduleCadence = ScheduleCadence.WEEKLY,
        ): VerseItem {
            require(verses.isNotEmpty()) { "Verse list cannot be empty" }
            if (cadence == ScheduleCadence.DAILY) {
                val ordered = if (!isCustom && verses.all { it.date.isNotBlank() }) {
                    verses.sortedBy { LocalDate.parse(it.date) }
                } else {
                    verses
                }
                val dayIndex = (today.dayOfYear - 1).coerceAtLeast(0) % ordered.size
                return ordered[dayIndex]
            }
            if (!isCustom && verses.all { it.date.isNotBlank() }) {
                val sorted = verses.sortedBy { LocalDate.parse(it.date) }
                val planYear = runCatching { LocalDate.parse(sorted.first().date).year }.getOrNull()
                if (planYear != null && today.year == planYear) {
                    val match = sorted.lastOrNull { !LocalDate.parse(it.date).isAfter(today) }
                    return match ?: sorted.first()
                }
                val weekIndex = ((today.dayOfYear - 1) / 7) % sorted.size
                return sorted[weekIndex]
            }
            val weekIndex = ((today.dayOfYear - 1) / 7) % verses.size
            return verses[weekIndex]
        }
    }
}
