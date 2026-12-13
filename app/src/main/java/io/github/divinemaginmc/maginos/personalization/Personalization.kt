package io.github.divinemaginmc.maginos.personalization

/**
 * Personalization seams (Phase Two).
 *
 * Phase One personalization is intentionally small and real: dock, favorites,
 * grid columns, Magin icons, reduced motion, clock seconds, ecosystem rail,
 * ecosystem links. All of it is persisted in DataStore and backed up by Android.
 *
 * Planned, documented here so the design does not drift:
 *  • Icon packs: user-selected, applied only to non-Magin apps, always reversible
 *    with one tap; system icon is the fallback and the default.
 *  • Icon shape overrides: mask families (squircle, circle, rounded square) that
 *    apply consistently across the drawer and Home.
 *  • Label scale: independent of system font scale for app labels only, bounded
 *    so the dock never clips.
 *  • Wallpaper set: original Genesis art variants, bundled as optimized WebP.
 *
 * None of these are stubs with visible UI — they simply do not exist yet.
 */
object PersonalizationContract {
    const val ICON_PACK_CONTRACT_VERSION = 1
}
