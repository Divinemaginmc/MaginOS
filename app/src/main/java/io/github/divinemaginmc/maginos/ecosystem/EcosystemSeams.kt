package io.github.divinemaginmc.maginos.ecosystem

import io.github.divinemaginmc.maginos.data.model.AppInfo

/**
 * Ecosystem integration seams.
 *
 * The registry itself lives in `data/model/MaginEntry.kt` because it is a data
 * concern. This package holds the *behavioural* contracts that Phase Two will
 * implement. Nothing here transmits data; nothing here is enabled by default.
 */

/**
 * Ask Magin is an explicitly opt-in, user-configured integration. Phase One
 * reserves the launch point but never sends a query anywhere.
 */
interface AskMaginGateway {
    val isConfigured: Boolean

    /**
     * Present a query for the user to review before any transmission.
     * Implementations MUST NOT auto-submit.
     */
    suspend fun preview(query: String, context: AskMaginContext): AskMaginPreview
}

data class AskMaginContext(
    val launcherVersion: String,
    val installedMaginApps: List<String>,
)

data class AskMaginPreview(
    val endpointHost: String?,
    val payloadSummary: String,
    val willTransmit: Boolean,
)

/** Optional capability contract for Magin apps (Phase Two, not implemented). */
interface EcosystemCapability {
    val id: String
    val supportedActions: Set<String>
}

/** Called when an ecosystem app should be opened with an optional action. */
fun interface EcosystemLauncher {
    fun open(app: AppInfo, action: String?): Boolean
}
