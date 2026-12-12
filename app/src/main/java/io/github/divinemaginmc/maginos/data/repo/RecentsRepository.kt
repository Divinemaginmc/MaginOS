package io.github.divinemaginmc.maginos.data.repo

import android.content.Context
import io.github.divinemaginmc.maginos.data.db.DatabaseProvider
import io.github.divinemaginmc.maginos.data.db.RecentLaunch
import io.github.divinemaginmc.maginos.data.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Local launch history.
 *
 * Rationale: a launcher may legitimately know which apps *it* opened. It may not
 * know usage statistics of the system, so this records only Magin OS launches and
 * exposes them as "recently opened from Home". No analytics, no network, no export.
 */
class RecentsRepository(context: Context) {

    private val dao = DatabaseProvider.get(context).recentLaunches()

    fun observeRecent(limit: Int = 8): Flow<List<RecentLaunch>> = dao.observeRecent(limit)

    suspend fun record(app: AppInfo) {
        withContext(Dispatchers.IO) {
            val key = app.key.serialized
            val existing = runCatching { dao.find(key) }.getOrNull()
            val entry = RecentLaunch(
                appKey = key,
                labelSnapshot = app.label,
                launchedAt = System.currentTimeMillis(),
                count = (existing?.count ?: 0) + 1,
            )
            runCatching {
                dao.upsert(entry)
                // Keep the table tiny: 60 days is enough for a "recent" affordance.
                dao.pruneOlderThan(System.currentTimeMillis() - 60L * 24 * 60 * 60 * 1000)
            }
        }
    }
}
