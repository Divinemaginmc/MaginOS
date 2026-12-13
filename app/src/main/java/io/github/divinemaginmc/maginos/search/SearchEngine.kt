package io.github.divinemaginmc.maginos.search

import io.github.divinemaginmc.maginos.data.model.AppInfo

/**
 * Universal local application search.
 *
 * Rules:
 *  • Substring matching on label, package name and word initials (e.g. "gm" → Gmail).
 *  • Ranked: exact > prefix > word-prefix > initials > substring > package match.
 *  • Ties broken alphabetically so results never jump around between keystrokes.
 *  • No normalization of non-Latin scripts beyond lowercasing (which is locale-safe
 *    for title-cased scripts) — we never transliterate user intent.
 *  • Pure and allocation-conscious: the heavy work is O(n) and runs off the main
 *    thread in the ViewModel for indexes over a few hundred apps.
 */
object SearchEngine {

    private const val SCORE_EXACT = 1000
    private const val SCORE_PREFIX = 800
    private const val SCORE_WORD_PREFIX = 650
    private const val SCORE_INITIALS = 500
    private const val SCORE_CONTAINS = 350
    private const val SCORE_PACKAGE = 150

    /** Avoids pre-sizing result lists for very large indexes. */
    private const val LIMIT_HINT = 512

    data class Result(val app: AppInfo, val score: Int)

    fun search(apps: List<AppInfo>, rawQuery: String, limit: Int = 60): List<AppInfo> {
        val query = rawQuery.trim()
        if (query.isEmpty()) return emptyList()
        return rank(apps, query).take(limit).map { it.app }
    }

    fun rank(apps: List<AppInfo>, rawQuery: String): List<Result> {
        val query = rawQuery.trim()
        if (query.isEmpty()) return emptyList()
        val q = query.lowercase()
        val results = ArrayList<Result>(minOf(apps.size, LIMIT_HINT))
        for (app in apps) {
            val score = score(app, q) ?: continue
            results.add(Result(app, score))
        }
        // Sort by a decoration computed once per result, not per comparison.
        results.sortWith(compareByDescending<Result> { it.score }.thenBy { it.app.searchSortKey })
        return results
    }

    private fun score(app: AppInfo, q: String): Int? {
        // Folded label, folded package and folded camel-humps are precomputed once per
        // AppInfo (see [AppInfo.searchFields]) instead of per keystroke per app.
        val label = app.searchFields.foldedLabel
        if (label.isEmpty()) {
            return if (app.searchFields.foldedPackage.contains(q)) SCORE_PACKAGE else null
        }
        if (label == q) return SCORE_EXACT
        if (label.startsWith(q)) return SCORE_PREFIX - (label.length - q.length).coerceAtMost(50)

        val words = label.split(' ', '-', '_', '.', '/', '(').filter { it.isNotBlank() }
        if (words.any { it.startsWith(q) && it != words.first() }) return SCORE_WORD_PREFIX
        if (words.size > 1) {
            val initials = buildString { words.forEach { w -> append(w.first()) } }
            if (initials.startsWith(q)) return SCORE_INITIALS
        }
        if (label.contains(q)) return SCORE_CONTAINS
        if (app.searchFields.foldedPackage.contains(q)) return SCORE_PACKAGE
        // Acronym over camel-case labels such as "MaginMemory" → mm
        val camel = app.searchFields.camelInitials
        if (camel.length >= 2 && camel.startsWith(q)) return SCORE_INITIALS - 10
        return null
    }
}

/**
 * Section-aware results for the search overlay: Magin apps get their own group
 * so the ecosystem is discoverable but never displaces the fastest match.
 */
data class SearchSections(
    val magin: List<AppInfo>,
    val apps: List<AppInfo>,
)

fun sections(
    apps: List<AppInfo>,
    query: String,
    maginPackages: Map<String, String>,
): SearchSections {
    val ranked = SearchEngine.rank(apps, query)
    val magin = ArrayList<AppInfo>()
    val rest = ArrayList<AppInfo>()
    for (r in ranked) {
        val entryId = maginPackages[r.app.packageName]
        if (entryId != null && magin.size < 4) magin.add(r.app) else rest.add(r.app)
    }
    return SearchSections(magin = magin, apps = rest)
}
