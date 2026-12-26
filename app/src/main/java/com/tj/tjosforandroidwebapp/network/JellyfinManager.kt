package com.tj.tjosforandroidwebapp.network

sealed class JellyfinState {
    data class Available(val endpointUrl: String) : JellyfinState()
    object UnavailableLocal : JellyfinState()
    object UnavailableRemote : JellyfinState()
}

class JellyfinManager(
    private val healthChecker: ConnectionHealthChecker = ConnectionHealthChecker()
) {

    /**
     * Jellyfin is strictly Local LAN only. It is not exposed through Tailscale or public endpoints.
     */
    suspend fun checkJellyfinState(isLocalLanConnected: Boolean): JellyfinState {
        if (!isLocalLanConnected) {
            // When outside home LAN (remote / Tailscale), report Jellyfin as Local LAN Only Unavailable
            return JellyfinState.UnavailableRemote
        }

        val localJellyfinUrl = ServerEndpoint.JELLYFIN_LOCAL_ONLY.url
        return when (healthChecker.checkHealth(localJellyfinUrl)) {
            is HealthCheckResult.Healthy -> JellyfinState.Available(localJellyfinUrl)
            else -> JellyfinState.UnavailableLocal
        }
    }
}
