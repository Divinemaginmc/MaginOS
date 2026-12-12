package io.github.divinemaginmc.maginos.data.model

/**
 * Everything the user can personalize. Persisted locally in DataStore.
 *
 * Defaults are intentionally small: a dock that is useful on first launch
 * without pretending to know things the launcher cannot observe (no fake
 * "most used" apps, no invented favorites).
 */
data class LauncherPrefs(
    /** App keys pinned to the dock, in user order. Empty by default → UI shows honest hint. */
    val dock: List<String> = emptyList(),
    /** App keys placed on Home above the dock. */
    val favorites: List<String> = emptyList(),
    /** Home columns for the favorites grid. */
    val columns: Int = 4,
    /** Use bespoke Genesis dimensional icons for Magin apps. */
    val maginIcons: Boolean = true,
    /** Reduced motion: no shimmer, no looping halos, shorter transitions. */
    val reducedMotion: Boolean = false,
    /** Show seconds in the clock. */
    val clockSeconds: Boolean = false,
    /** Show the ecosystem rail on Home. */
    val showEcosystem: Boolean = true,
    /** Whether the user has chosen a Genesis starting layout (avoids re-seeding). */
    val seededLayout: Boolean = false,
    /** Registry entry id → AppKey.serialized for ambiguous / non-standard packages. */
    val ecosystemAssignments: Map<String, String> = emptyMap(),
    /** Whether the user dismissed the "make Home" invitation. */
    val homeHintDismissed: Boolean = false,
    /** Optional: connect the user's own Ask Magin endpoint later (never default). */
    val askMaginEnabled: Boolean = false,
) {
    init {
        // Invariant: the grid is only ever one of the offered options. Enforcing it
        // here (and not only in the DataStore writer) means every construction path,
        // including tests and restored backups, is guaranteed valid.
        require(columns in ColumnOptions) { "columns must be one of $ColumnOptions, was $columns" }
    }

    companion object {
        /** Genesis starting favorites: this launcher plus any Magin app actually installed. */
        val DefaultColumns = 4
        val ColumnOptions = listOf(3, 4, 5)
    }
}

/** Resolved manual ecosystem assignment (parsed). */
fun Map<String, String>.parsedAssignments(): Map<String, AppKey> =
    mapNotNull { (id, raw) -> AppKey.parse(raw)?.let { id to it } }.toMap()
