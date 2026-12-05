package church.rlcf.versewallpaper.data

import android.content.Context
import kotlinx.serialization.json.Json
import java.time.LocalDate

class VerseRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private var cachedBundle: PlansBundle? = null

    fun loadPlansBundle(): PlansBundle {
        cachedBundle?.let { return it }
        val raw = context.assets.open("plans/rlcf_2026_plans.json")
            .bufferedReader()
            .use { it.readText() }
        return json.decodeFromString<PlansBundle>(raw).also { cachedBundle = it }
    }

    fun getPlan(planId: PlanId): PlanData {
        val bundle = loadPlansBundle()
        return bundle.plans.firstOrNull { it.id == planId.slug }
            ?: bundle.plans.first()
    }

    fun getCurrentVerse(planId: PlanId, today: LocalDate = LocalDate.now()): VerseItem {
        return resolveVerseForDate(getPlan(planId).verses, today)
    }

    companion object {
        /**
         * Matches the active Sunday verse for [today].
         * During 2026, returns the latest verse whose Sunday date is <= [today]
         * (or the first verse before Jan 4, 2026). After 2026, wraps cleanly by week index.
         */
        fun resolveVerseForDate(verses: List<VerseItem>, today: LocalDate): VerseItem {
            require(verses.isNotEmpty()) { "Verse list cannot be empty" }
            val sorted = verses.sortedBy { LocalDate.parse(it.date) }
            if (today.year == 2026) {
                val match = sorted.lastOrNull { !LocalDate.parse(it.date).isAfter(today) }
                return match ?: sorted.first()
            }
            val weekIndex = ((today.dayOfYear - 1) / 7) % sorted.size
            return sorted[weekIndex]
        }
    }
}
