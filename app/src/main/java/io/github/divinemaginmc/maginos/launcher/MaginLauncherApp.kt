package io.github.divinemaginmc.maginos.launcher

import android.app.Application
import android.util.Log
import io.github.divinemaginmc.maginos.data.repo.LauncherRepository
import io.github.divinemaginmc.maginos.designsystem.IconCache
import kotlinx.coroutines.CoroutineExceptionHandler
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

    /**
     * A launcher must never be taken down by its own background work.
     *
     * Without a handler, an exception escaping a root coroutine propagates to the
     * thread's uncaught-exception handler and terminates the process — which is
     * exactly how one bad platform call can turn "open the launcher" into "the
     * launcher crashed". `SupervisorJob` isolates siblings; this handler makes the
     * failure survivable and visible in logcat instead of fatal.
     */
    private val crashGuard = CoroutineExceptionHandler { _, throwable ->
        Log.e("MaginOs/App", "Background task failed; launcher continues", throwable)
    }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default + crashGuard)

    override fun onCreate() {
        super.onCreate()
        repository = LauncherRepository(this, appScope)
        repository.start()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        // The only bitmap memory the launcher owns is the bounded icon-decode cache.
        // Release it as soon as the platform hints that memory is getting tight, so a
        // 4 GB device reclaims it before the OOM killer looks our way.
        if (level >= TRIM_MEMORY_RUNNING_LOW) IconCache.trim()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        IconCache.trim()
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
