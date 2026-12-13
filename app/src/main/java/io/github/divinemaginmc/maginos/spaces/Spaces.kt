package io.github.divinemaginmc.maginos.spaces

/**
 * Spaces — multiple independent Home canvases (Work, Focus, Personal).
 *
 * Phase One intentionally ships NO implementation: an empty shell of a feature is
 * worse than an honest absence. This file documents the seam and the planned
 * contract so Phase Two can be added without reshaping Home.
 *
 * Planned model:
 *
 *   data class Space(
 *       val id: String,              // stable, user-invisible
 *       val name: String,            // user-facing label
 *       val dockKeys: List<String>,  // AppKey.serialized, per-space
 *       val favoriteKeys: List<String>,
 *       val wallpaperRes: Int?,      // per-space art, optional
 *   )
 *
 * Invariants to preserve:
 *  • The default Space is exactly today's Home; migrating Phase One prefs means
 *    wrapping them in the default space, never rewriting user keys.
 *  • Switching spaces must not re-index apps.
 *  • A Space never gains capabilities the base launcher lacks.
 */
object SpacesContract {
    const val DEFAULT_SPACE_ID = "genesis.default"

    /** Reserved preference prefix so Phase One data migrates without loss. */
    const val PREF_PREFIX = "space."
}
