package io.github.divinemaginmc.maginos.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.divinemaginmc.maginos.data.model.AppInfo
import io.github.divinemaginmc.maginos.data.model.AppKey
import io.github.divinemaginmc.maginos.data.model.LaunchResult
import io.github.divinemaginmc.maginos.data.repo.LauncherRepository
import io.github.divinemaginmc.maginos.data.repo.LauncherState
import io.github.divinemaginmc.maginos.launcher.HomeRoleController
import io.github.divinemaginmc.maginos.launcher.MaginLauncherApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * State holder for Home, drawer, search and sheets.
 *
 * The ViewModel owns *screen* state (drawer offset, active search, transient
 * messages) and delegates all durable state to the repository. This keeps Home
 * recompositions cheap and the persistence rules in one place.
 */
class MaginViewModel(
    application: Application,
    val repository: LauncherRepository,
) : AndroidViewModel(application) {

    val state: StateFlow<LauncherState> = repository.state

    private val recents = io.github.divinemaginmc.maginos.data.repo.RecentsRepository(application)

    /** Apps actually opened from Magin OS, newest first — never system usage stats. */
    val recentLaunches: StateFlow<List<io.github.divinemaginmc.maginos.data.db.RecentLaunch>> =
        recents.observeRecent(8).stateIn(viewModelScope, SharingStarted.WhileSubscribed(10_000), emptyList())

    /** Recent launches joined with the live app index; missing apps are dropped honestly. */
    val recentApps: StateFlow<List<AppInfo>> = combine(recentLaunches, repository.state) { recent, s ->
        val byKey = s.byKey
        recent.mapNotNull { r -> AppKey.parse(r.appKey)?.let { byKey[it] } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(10_000), emptyList())

    private val _isDefaultHome = MutableStateFlow(false)
    val isDefaultHome: StateFlow<Boolean> = _isDefaultHome.asStateFlow()

    private val _message = MutableStateFlow<UiMessage?>(null)
    val message: StateFlow<UiMessage?> = _message.asStateFlow()

    /** Query for the local search overlay. Never persisted, never leaves the device. */
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    /** Drawer state is screen state; the Home route decides how to present it. */
    private val _drawerOpen = MutableStateFlow(false)
    val drawerOpen: StateFlow<Boolean> = _drawerOpen.asStateFlow()

    val searchSections = combine(_query, repository.state) { q, s ->
        q to s
    }.map { (q, s) ->
        io.github.divinemaginmc.maginos.search.SearchEngine.sections(
            apps = s.apps,
            query = q,
            maginPackages = s.ecosystem.mapNotNull { slot -> slot.app?.let { it.packageName to slot.entry.id } }.toMap(),
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        io.github.divinemaginmc.maginos.search.SearchSections(emptyList(), emptyList()),
    )

    fun refreshHomeRole() {
        _isDefaultHome.value = HomeRoleController.isDefaultHome(getApplication<Application>())
    }

    fun syncNow() = repository.syncNowOnResume()

    fun openDrawer() { _drawerOpen.value = true }
    fun closeDrawer() { _drawerOpen.value = false }
    fun setDrawer(open: Boolean) { _drawerOpen.value = open }

    fun setQuery(value: String) { _query.value = value }
    fun clearQuery() { _query.value = "" }

    fun launch(app: AppInfo) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) { repository.launch(app) }
            when (result) {
                LaunchResult.Launched -> recents.record(app)
                LaunchResult.Missing -> {
                    _message.value = UiMessage.Info("Couldn’t open this app — it may have been uninstalled.")
                    repository.refreshNow()
                }
                is LaunchResult.Denied -> _message.value = UiMessage.Info("Couldn’t open this app.")
            }
        }
    }

    fun openAppInfo(app: AppInfo) = repository.openAppInfo(app)
    fun openSystemHomeSettings() = repository.openSystemHomeSettings()

    fun toggleDock(key: AppKey) = repository.toggleDock(key)
    fun toggleFavorite(key: AppKey) = repository.toggleFavorite(key)
    fun removeFromDock(key: AppKey) = repository.removeFromDock(key)
    fun removeFromFavorites(key: AppKey) = repository.removeFromFavorites(key)
    fun moveDock(from: Int, to: Int) = repository.moveDock(from, to)
    fun restoreDefaultDock() = repository.restoreDefaultDock()

    fun setColumns(value: Int) = repository.setColumns(value)
    fun setMaginIcons(value: Boolean) = repository.setMaginIcons(value)
    fun setReducedMotion(value: Boolean) = repository.setReducedMotion(value)
    fun setClockSeconds(value: Boolean) = repository.setClockSeconds(value)
    fun setShowEcosystem(value: Boolean) = repository.setShowEcosystem(value)
    fun dismissHomeHint() = repository.dismissHomeHint()
    fun setAskMaginEnabled(value: Boolean) = repository.setAskMaginEnabled(value)
    fun assignEcosystem(entryId: String, key: AppKey?) = repository.assignEcosystem(entryId, key)

    fun clearMessage() { _message.value = null }

    companion object {
        /**
         * ViewModel is scoped to the calling Activity (Home must survive
         * configuration changes instantly) and shares the Application repository,
         * so switching between Home, Settings and back never re-indexes.
         */
        fun from(context: android.content.Context): MaginViewModel {
            val app = context.applicationContext as MaginLauncherApp
            val factory = MaginViewModelFactory(app)
            val owner = context as androidx.lifecycle.ViewModelStoreOwner
            return androidx.lifecycle.ViewModelProvider(owner, factory)[MaginViewModel::class.java]
        }
    }
}

/** Transient, user-visible messaging. No fake success states are ever produced. */
sealed interface UiMessage {
    val text: String

    data class Info(override val text: String) : UiMessage
    data class Warning(override val text: String) : UiMessage
}

class MaginViewModelFactory(private val app: MaginLauncherApp) :
    androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory(app) {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MaginViewModel::class.java)) {
            return MaginViewModel(app, app.repository) as T
        }
        return super.create(modelClass)
    }
}
