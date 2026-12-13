package io.github.divinemaginmc.maginos.data.repo

import io.github.divinemaginmc.maginos.data.model.AppInfo
import io.github.divinemaginmc.maginos.data.model.AppKey
import io.github.divinemaginmc.maginos.data.model.LauncherPrefs
import io.github.divinemaginmc.maginos.data.model.MaginEntry
import io.github.divinemaginmc.maginos.data.model.MaginRegistry
import io.github.divinemaginmc.maginos.data.model.parsedAssignments

/**
 * Pure assembly of the launcher's visible state.
 *
 * Keeping this logic free of Android framework types means the trickiest
 * product rules — missing apps, ordering, dock reconciliation — are
 * unit-tested without an emulator.
 */
data class LauncherState(
    val prefs: LauncherPrefs,
    val apps: List<AppInfo>,
    val syncing: Boolean,
) {
    /*
     * Everything below is computed once per *emission*, in property initializers,
     * and only when something that actually affects it changes.
     *
     * The previous version recomputed the sort, the letter index and the whole
     * ecosystem match on every `.alphabetical` / `.letterIndex` / `.ecosystem`
     * read. On a device with a few hundred apps that is several full sorts per
     * frame while the drawer is open — invisible in a unit test, ruinous on a
     * 4 GB phone.
     */
    val byKey: Map<AppKey, AppInfo> = apps.associateBy { it.key }

    val dockApps: List<AppInfo> = resolve(prefs.dock)
    val favoriteApps: List<AppInfo> = resolve(prefs.favorites)

    /** Persisted keys whose app is gone: surfaced honestly, never silently dropped. */
    val missingDockKeys: List<AppKey> =
        prefs.dock.mapNotNull { AppKey.parse(it) }.filterNot { byKey.containsKey(it) }
    val missingFavoriteKeys: List<AppKey> =
        prefs.favorites.mapNotNull { AppKey.parse(it) }.filterNot { byKey.containsKey(it) }

    /**
     * Drawer ordering: primary profile first, then by the same initial key the
     * A–Z section headers use (letter labels grouped, symbols at the end), then
     * by full label. Work-profile apps are grouped after personal ones so the
     * boundary is always obvious.
     *
     * Decorate once, sort, undecorate: one folded string per app instead of a
     * fresh lowercased string per comparison.
     */
    private val sorted: List<Pair<AppInfo, Char>> = apps
        .map { it to initialKey(it.label) }
        .sortedWith(
            compareBy(
                { it.first.isWorkProfile },
                { it.second },
                { it.first.label.lowercase() },
            ),
        )

    val alphabetical: List<AppInfo> = sorted.map { it.first }

    private fun initialKey(label: String): Char {
        val c = label.firstOrNull { !it.isWhitespace() }?.uppercaseChar() ?: '#'
        return if (c.isLetter()) c else '#'
    }

    /** A–Z rail, derived from the sort pass rather than re-scanning every label. */
    val letterIndex: List<Char> = sorted.mapNotNull { it.second.takeIf(Char::isLetter) }.distinct()

    val ecosystem: List<EcosystemSlot> = EcosystemSlot.build(
        entries = MaginRegistry.entries,
        installed = apps,
        assignments = prefs.ecosystemAssignments.parsedAssignments(),
    )

    val ecosystemInstalledCount: Int = ecosystem.count { it.app != null }
    val isEmptyFirstRun: Boolean = apps.isEmpty() && !syncing

    private fun resolve(keys: List<String>): List<AppInfo> =
        keys.mapNotNull { AppKey.parse(it) }
            .distinct()
            .mapNotNull { byKey[it] }
}

/**
 * One row in the Magin ecosystem collection.
 *
 * `app == null` means genuinely not installed on this device. The UI must say so
 * plainly and offer a manual link — never a fake "installed" state.
 */
data class EcosystemSlot(
    val entry: MaginEntry,
    val app: AppInfo?,
    val match: MaginRegistry.Matcher.Match?,
    val manuallyAssigned: Boolean,
) {
    val installed: Boolean get() = app != null
    val isFuture: Boolean get() = entry.future && app == null
    val isDebugMatch: Boolean get() = match is MaginRegistry.Matcher.Match.RegistryDebug

    companion object {
        fun build(
            entries: List<MaginEntry>,
            installed: List<AppInfo>,
            assignments: Map<String, AppKey>,
        ): List<EcosystemSlot> {
            val matches = MaginRegistry.Matcher.resolve(entries, installed, assignments)
            return entries.map { entry ->
                val match = matches[entry.id]
                EcosystemSlot(
                    entry = entry,
                    app = match?.app,
                    match = match,
                    manuallyAssigned = match is MaginRegistry.Matcher.Match.Manual,
                )
            }
        }
    }
}

/**
 * Applies the Genesis starting layout exactly once.
 *
 * The seed never invents apps: it only pins Magin OS itself so a first launch
 * shows a meaningful dock instead of a void, and it never overwrites later choices.
 */
object LayoutSeeder {
    fun seed(prefs: LauncherPrefs, apps: List<AppInfo>, selfPackage: String): LauncherPrefs? {
        if (prefs.seededLayout) return null
        val self = apps.firstOrNull { it.packageName == selfPackage }
        val seedDock = buildList { if (self != null) add(self.key.serialized) }
        return prefs.copy(
            dock = if (prefs.dock.isEmpty()) seedDock else prefs.dock,
            seededLayout = true,
        )
    }
}
