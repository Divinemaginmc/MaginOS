package io.github.divinemaginmc.maginos.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.divinemaginmc.maginos.data.model.LauncherPrefs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

private const val PREFS_NAME = "maginos_prefs"
private const val DATASTORE_FILE = "launcher_prefs"

private val Context.prefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = DATASTORE_FILE,
    // One-time migration from the pre-DataStore era; harmless when absent.
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, PREFS_NAME))
    },
)

/**
 * Local-only personalization store.
 *
 * Guarantees:
 *  • Every read is defensive: a corrupted file falls back to defaults rather
 *    than crashing Home.
 *  • Unknown/deprecated app keys are preserved as-is; reconciliation with the
 *    installed app index happens in the repository layer so uninstalls never
 *    erase the user's intent permanently by accident.
 */
class LauncherPreferences(private val context: Context) {

    private object Keys {
        val dock = stringSetPreferencesKey("dock")
        val dockOrder = stringPreferencesKey("dock_order")
        val favorites = stringSetPreferencesKey("favorites")
        val favoriteOrder = stringPreferencesKey("favorite_order")
        val columns = intPreferencesKey("columns")
        val maginIcons = booleanPreferencesKey("magin_icons")
        val reducedMotion = booleanPreferencesKey("reduced_motion")
        val clockSeconds = booleanPreferencesKey("clock_seconds")
        val showEcosystem = booleanPreferencesKey("show_ecosystem")
        val seededLayout = booleanPreferencesKey("seeded_layout")
        val ecosystemAssignmentPrefix = "ecosystem_assignment_"
        val homeHintDismissed = booleanPreferencesKey("home_hint_dismissed")
        val askMaginEnabled = booleanPreferencesKey("ask_magin_enabled")
    }

    val prefs: Flow<LauncherPrefs> = context.prefsDataStore.data
        .catch { e ->
            // IO corruption should never take the launcher down: fall back to defaults.
            if (e !is IOException) throw e
            emit(androidx.datastore.preferences.core.emptyPreferences())
        }
        .map { p -> p.toLauncherPrefs() }
        .distinctUntilChanged()

    suspend fun updateDock(keys: List<String>) {
        context.prefsDataStore.edit { p ->
            writeOrdered(p, Keys.dock, Keys.dockOrder, keys)
        }
    }

    suspend fun updateFavorites(keys: List<String>) {
        context.prefsDataStore.edit { p ->
            writeOrdered(p, Keys.favorites, Keys.favoriteOrder, keys)
        }
    }

    suspend fun toggleDock(key: String) {
        context.prefsDataStore.edit { p ->
            val current = readOrdered(p, Keys.dock, Keys.dockOrder)
            val next = if (current.contains(key)) current - key else current + key
            writeOrdered(p, Keys.dock, Keys.dockOrder, next)
        }
    }

    suspend fun toggleFavorite(key: String) {
        context.prefsDataStore.edit { p ->
            val current = readOrdered(p, Keys.favorites, Keys.favoriteOrder)
            val next = if (current.contains(key)) current - key else current + key
            writeOrdered(p, Keys.favorites, Keys.favoriteOrder, next)
        }
    }

    suspend fun setColumns(value: Int) {
        val coerced = value.coerceIn(LauncherPrefs.ColumnOptions.first(), LauncherPrefs.ColumnOptions.last())
        context.prefsDataStore.edit { it[Keys.columns] = coerced }
    }

    suspend fun setMaginIcons(enabled: Boolean) {
        context.prefsDataStore.edit { it[Keys.maginIcons] = enabled }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.prefsDataStore.edit { it[Keys.reducedMotion] = enabled }
    }

    suspend fun setClockSeconds(enabled: Boolean) {
        context.prefsDataStore.edit { it[Keys.clockSeconds] = enabled }
    }

    suspend fun setShowEcosystem(enabled: Boolean) {
        context.prefsDataStore.edit { it[Keys.showEcosystem] = enabled }
    }

    suspend fun markSeeded() {
        context.prefsDataStore.edit { it[Keys.seededLayout] = true }
    }

    suspend fun dismissHomeHint() {
        context.prefsDataStore.edit { it[Keys.homeHintDismissed] = true }
    }

    suspend fun setAskMaginEnabled(enabled: Boolean) {
        context.prefsDataStore.edit { it[Keys.askMaginEnabled] = enabled }
    }

    suspend fun assignEcosystemEntry(entryId: String, appKey: String?) {
        context.prefsDataStore.edit { p ->
            val key = Keys.ecosystemAssignmentPrefix + entryId
            if (appKey == null) p.remove(stringPreferencesKey(key))
            else p[stringPreferencesKey(key)] = appKey
        }
    }

    suspend fun clearAllPersonalization() {
        context.prefsDataStore.edit { it.clear() }
    }

    private fun Preferences.toLauncherPrefs(): LauncherPrefs {
        val assignments = this.asMap
            .filterKeys { it.name.startsWith(Keys.ecosystemAssignmentPrefix) }
            .mapNotNull { (k, v) ->
                val value = v as? String ?: return@mapNotNull null
                k.name.removePrefix(Keys.ecosystemAssignmentPrefix) to value
            }
            .toMap()

        return LauncherPrefs(
            dock = readOrdered(this, Keys.dock, Keys.dockOrder),
            favorites = readOrdered(this, Keys.favorites, Keys.favoriteOrder),
            columns = (this[Keys.columns] ?: LauncherPrefs.DefaultColumns)
                .coerceIn(LauncherPrefs.ColumnOptions.first(), LauncherPrefs.ColumnOptions.last()),
            maginIcons = this[Keys.maginIcons] ?: true,
            reducedMotion = this[Keys.reducedMotion] ?: false,
            clockSeconds = this[Keys.clockSeconds] ?: false,
            showEcosystem = this[Keys.showEcosystem] ?: true,
            seededLayout = this[Keys.seededLayout] ?: false,
            ecosystemAssignments = assignments,
            homeHintDismissed = this[Keys.homeHintDismissed] ?: false,
            askMaginEnabled = this[Keys.askMaginEnabled] ?: false,
        )
    }

    /**
     * Ordered lists are stored as a set plus a serialized order string. This makes
     * ordering robust against partial writes while avoiding a separate DataStore
     * type for a handful of app keys.
     */
    private fun readOrdered(
        p: Preferences,
        setKey: androidx.datastore.preferences.core.PreferencesKey<Set<String>>,
        orderKey: androidx.datastore.preferences.core.PreferencesKey<String>,
    ): List<String> {
        val members = p[setKey].orEmpty()
        if (members.isEmpty()) return emptyList()
        val order = p[orderKey]
            ?.split('\n')
            ?.filter { it.isNotEmpty() }
            .orEmpty()
        val ordered = order.filter { it in members }
        val missing = members.filterNot { ordered.contains(it) }.sorted()
        return ordered + missing
    }

    private fun writeOrdered(
        p: androidx.datastore.preferences.core.MutablePreferences,
        setKey: androidx.datastore.preferences.core.PreferencesKey<Set<String>>,
        orderKey: androidx.datastore.preferences.core.PreferencesKey<String>,
        keys: List<String>,
    ) {
        val clean = keys.filter { it.isNotBlank() }.distinct()
        if (clean.isEmpty()) {
            p.remove(setKey)
            p.remove(orderKey)
        } else {
            p[setKey] = clean.toSet()
            p[orderKey] = clean.joinToString("\n")
        }
    }
}
