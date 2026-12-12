package io.github.divinemaginmc.maginos.launcher

import android.app.Application
import io.github.divinemaginmc.maginos.data.repo.LauncherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * Application scope container.
 *
 * A launcher must be instant at all times: the repository starts eagerly so the
 * app index and preferences are warm before the first Home frame. No background
 * work is scheduled that is not driven by user interaction or platform events.
 */
class MaginLauncherApp : Application() {

    lateinit var repository: LauncherRepository
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        repository = LauncherRepository(this, appScope)
        repository.start()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        // Nothing to release eagerly: app icons are owned by the resource system and
        // we keep no bitmap caches of our own. Kept explicit so it stays that way.
    }

    override fun onTerminate() {
        appScope.cancel()
        super.onTerminate()
    }

    companion object {
        fun from(context: android.content.Context): MaginLauncherApp =
            context.applicationContext as MaginLauncherApp
    }
}
