package io.github.divinemaginmc.maginos.data.model

import android.graphics.drawable.Drawable

/**
 * A launchable application as reported by the platform.
 *
 * Identity is a pair (packageName, activityName) because a package may expose
 * several launcher activities (e.g. work profile tooling, or apps that ship
 * multiple entry points). Never key by label.
 */
data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val userSerial: Long = NO_USER,
    val icon: Drawable? = null,
    val isWorkProfile: Boolean = false,
    /** Stable identity used in preferences and Room. */
    val key: AppKey = AppKey(packageName, activityName, userSerial),
) {
    /**
     * Initial shown on the placeholder tile. Skips leading whitespace so it always
     * agrees with the drawer's A–Z ordering key.
     */
    val initial: Char
        get() = label.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar() ?: '#'

    /**
     * Pre-folded search material.
     *
     * Search runs on every keystroke over the whole index. Folding each label,
     * package name and camel-case acronym inside the scorer meant allocating
     * O(apps) strings *per keystroke*. Computing them once per [AppInfo] (which
     * changes only when the app index changes) removes that allocation entirely.
     */
    val searchFields: SearchFields = SearchFields.of(label, packageName)

    /** Stable tie-breaker for ranked results; avoids a string join per comparison. */
    val searchSortKey: String = label.lowercase()

    companion object {
        const val NO_USER = -1L
    }
}

/**
 * A stable, serializable application reference. Package names are stable;
 * labels are not, which is why user-facing persistence always uses this.
 */
data class AppKey(
    val packageName: String,
    val activityName: String,
    val userSerial: Long = AppInfo.NO_USER,
) {
    /** Compact string form for DataStore persistence and debuggability. */
    val serialized: String
        get() = "$packageName|$activityName|$userSerial"

    companion object {
        private const val SEP = '|'

        /**
         * Tolerant parser. Package names cannot contain the separator. Activity
         * class names theoretically can, so we split from the *right* for the
         * user serial and take the first segment as the package; everything in
         * between is the activity name. Malformed input returns null rather than
         * throwing, so a corrupt preference degrades to "not installed".
         */
        fun parse(raw: String?): AppKey? {
            if (raw.isNullOrBlank()) return null
            val lastSep = raw.lastIndexOf(SEP)
            if (lastSep <= 0) return null
            val user = raw.substring(lastSep + 1).toLongOrNull() ?: return null
            val head = raw.substring(0, lastSep)
            val firstSep = head.indexOf(SEP)
            if (firstSep <= 0) return null
            val pkg = head.substring(0, firstSep)
            val activity = head.substring(firstSep + 1)
            if (pkg.isBlank() || activity.isBlank()) return null
            return AppKey(pkg, activity, user)
        }
    }
}

/** Launch state surfaced to the UI so failures are honest rather than silent. */
sealed interface LaunchResult {
    data object Launched : LaunchResult
    data object Missing : LaunchResult
    data class Denied(val reason: String?) : LaunchResult
}

/**
 * Folded strings used by [io.github.divinemaginmc.maginos.search.SearchEngine].
 *
 * Immutable value type so the work is done once, at index time, never per frame.
 */
data class SearchFields(
    val foldedLabel: String,
    val foldedPackage: String,
    val camelInitials: String,
) {
    companion object {
        fun of(label: String, packageName: String): SearchFields =
            SearchFields(
                foldedLabel = label.lowercase(),
                foldedPackage = packageName.lowercase(),
                // "MaginMemory" -> "mm"
                camelInitials = label.filter { it.isUpperCase() }.lowercase(),
            )
    }
}
