package io.github.divinemaginmc.maginos.data.model

import androidx.annotation.DrawableRes
import io.github.divinemaginmc.maginos.R

/**
 * The Magin application registry (Phase One).
 *
 * Design rules encoded here:
 *
 *  • `packageIds` lists identifiers we *believe* belong to a Magin build. They
 *    are hints, never proof. A package that merely inherits one of these IDs is
 *    still verified against the device's real launcher activities and, where a
 *    build is ambiguous, the user can assign the app manually.
 *  • A package can map to at most one ecosystem entry through the matcher, so
 *    the UI never shows the same app twice by accident.
 *  • Entries with `future = true` are explicitly unimplemented products. They
 *    render as "future" and never pretend to be installable.
 */
data class MaginEntry(
    val id: String,
    val displayName: String,
    val role: String,
    @DrawableRes val iconRes: Int,
    val packageIds: List<String>,
    /** Which product accent anchors the entry in the ecosystem rail. */
    val accent: EcosystemAccent = EcosystemAccent.Aurora,
    /** Future products are known to exist in the ecosystem but not released. */
    val future: Boolean = false,
    /** Debug-only identifiers (e.g. `.debug` suffixed builds) — accepted but flagged. */
    val debugPackageIds: List<String> = emptyList(),
)

enum class EcosystemAccent { Aurora, Mint, Violet, Pearl }

/**
 * The canonical registry. Order here is the order in the ecosystem rail:
 * anchor products first, then tools, then worlds, then future.
 */
object MaginRegistry {

    val entries: List<MaginEntry> = listOf(
        MaginEntry(
            id = "magin_x",
            displayName = "Magin X",
            role = "Flagship",
            iconRes = R.drawable.icon_maginx,
            packageIds = listOf("io.github.divinemaginmc.maginx"),
            accent = EcosystemAccent.Aurora,
        ),
        MaginEntry(
            id = "maginx_agent",
            displayName = "maginx-Agent",
            role = "Autonomous assistant",
            iconRes = R.drawable.icon_maginx_agent,
            packageIds = listOf("io.github.divinemaginmc.maginx.agent"),
            debugPackageIds = listOf("io.github.divinemaginmc.maginx.agent.debug"),
            accent = EcosystemAccent.Mint,
        ),
        MaginEntry(
            id = "magincut",
            displayName = "MaginCut",
            role = "Precision editing",
            iconRes = R.drawable.icon_magincut,
            packageIds = listOf("io.github.divinemaginmc.magincut"),
            accent = EcosystemAccent.Mint,
        ),
        MaginEntry(
            id = "maginplay",
            displayName = "MaginPlay",
            role = "Media & play",
            iconRes = R.drawable.icon_maginplay,
            packageIds = listOf("io.github.divinemaginmc.maginplay"),
            accent = EcosystemAccent.Violet,
        ),
        MaginEntry(
            id = "maginmemory",
            displayName = "MaginMemory",
            role = "Personal memory",
            iconRes = R.drawable.icon_maginmemory,
            packageIds = listOf("io.github.divinemaginmc.maginmemory"),
            accent = EcosystemAccent.Aurora,
        ),
        MaginEntry(
            id = "maginx_linux",
            displayName = "MaginXLinux",
            role = "Pocket Linux",
            iconRes = R.drawable.icon_maginx_linux,
            packageIds = listOf("io.github.divinemaginmc.maginxlinux"),
            accent = EcosystemAccent.Mint,
        ),
        MaginEntry(
            id = "absolution",
            displayName = "Absolution",
            role = "Clarity & repair",
            iconRes = R.drawable.icon_absolution,
            packageIds = listOf("io.github.divinemaginmc.absolution"),
            accent = EcosystemAccent.Pearl,
        ),
        MaginEntry(
            id = "magin_ground",
            displayName = "Magin Ground",
            role = "Base world",
            iconRes = R.drawable.icon_magin_ground,
            packageIds = listOf("io.github.divinemaginmc.maginground"),
            accent = EcosystemAccent.Violet,
        ),
        // OpenCity-Magin and Magin Links are announced but not yet released.
        MaginEntry(
            id = "opencity_magin",
            displayName = "OpenCity-Magin",
            role = "Shared world",
            iconRes = R.drawable.icon_opencity_magin,
            packageIds = listOf("io.github.divinemaginmc.opencity"),
            accent = EcosystemAccent.Aurora,
            future = true,
        ),
        MaginEntry(
            id = "magin_links",
            displayName = "Magin Links",
            role = "Constellation",
            iconRes = R.drawable.icon_magin_links,
            packageIds = emptyList(),
            accent = EcosystemAccent.Pearl,
            future = true,
        ),
    )

    fun byId(id: String): MaginEntry? = entries.firstOrNull { it.id == id }

    /**
     * Every package identifier the registry knows about, debug variants included.
     * Used for the `queries` declaration audit test.
     */
    val knownPackageIds: List<String>
        get() = entries.flatMap { it.packageIds + it.debugPackageIds }

    /**
     * Registry ↔ installed-app matching.
     *
     * Precedence:
     *   1. A user's explicit manual assignment always wins.
     *   2. Otherwise an installed app whose package matches a known identifier.
     *   3. Debug identifiers match only debug-flagged identifiers, and the result
     *      is marked [Match.Source.RegistryDebug] so the UI can show a "debug build"
     *      hint instead of silently treating it as a production Magin app.
     */
    object Matcher {

        sealed interface Match {
            val entry: MaginEntry
            val app: AppInfo

            data class Registry(
                override val entry: MaginEntry,
                override val app: AppInfo,
            ) : Match

            data class RegistryDebug(
                override val entry: MaginEntry,
                override val app: AppInfo,
            ) : Match

            data class Manual(
                override val entry: MaginEntry,
                override val app: AppInfo,
            ) : Match
        }

        /** All installed apps keyed by package for O(1) registry resolution. */
        fun resolve(
            registry: List<MaginEntry>,
            installed: List<AppInfo>,
            manualAssignments: Map<String, AppKey>,
        ): Map<String, Match> {
            val byPkg = installed.groupBy { it.packageName }
            val result = LinkedHashMap<String, Match>(registry.size)

            // 1. Manual assignments first — they are authoritative.
            for (entry in registry) {
                val key = manualAssignments[entry.id] ?: continue
                val app = installed.firstOrNull { it.key == key } ?: continue
                result[entry.id] = Match.Manual(entry, app)
            }

            // 2. Registry identifiers. Never reuse an app already claimed by another entry.
            for (entry in registry) {
                if (result.containsKey(entry.id)) continue
                val release = entry.packageIds.firstNotNullOfOrNull { pkg ->
                    byPkg[pkg]?.firstOrNull()
                }
                if (release != null) {
                    result[entry.id] = Match.Registry(entry, release)
                    continue
                }
                val debug = entry.debugPackageIds.firstNotNullOfOrNull { pkg ->
                    byPkg[pkg]?.firstOrNull()
                }
                if (debug != null) {
                    result[entry.id] = Match.RegistryDebug(entry, debug)
                }
            }
            return result
        }

        /**
         * Which registry entry (if any) does a raw package belong to?
         * Used when offering "link to ecosystem" from a long-press sheet.
         */
        fun entryForPackage(registry: List<MaginEntry>, packageName: String): MaginEntry? =
            registry.firstOrNull { packageName in it.packageIds || packageName in it.debugPackageIds }
    }
}
