package com.tj.tjosforandroidwebapp.network

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ConnectionManager(
    context: Context,
    private val healthChecker: ConnectionHealthChecker = ConnectionHealthChecker(),
    private val networkMonitor: NetworkMonitor = NetworkMonitor(context)
) {
    private val scope = CoroutineScope(Dispatchers.Main + Job())

    private var activeEndpoint: ServerEndpoint = ServerEndpoint.DEFAULT_LOCAL_LAN
    private val configuredEndpoints = mutableListOf(
        ServerEndpoint.DEFAULT_LOCAL_LAN,
        ServerEndpoint.DEFAULT_TAILSCALE
    )

    fun getActiveEndpointUrl(): String = activeEndpoint.url

    fun getActiveEndpoint(): ServerEndpoint = activeEndpoint

    fun start(onEndpointResolved: (ServerEndpoint) -> Unit, onNetworkLost: () -> Unit) {
        networkMonitor.startMonitoring { isOnline ->
            if (isOnline) {
                resolveBestEndpoint(onEndpointResolved)
            } else {
                onNetworkLost()
            }
        }

        if (networkMonitor.isCurrentlyConnected()) {
            resolveBestEndpoint(onEndpointResolved)
        } else {
            onNetworkLost()
        }
    }

    fun stop() {
        networkMonitor.stopMonitoring()
    }

    fun resolveBestEndpoint(onResolved: (ServerEndpoint) -> Unit) {
        scope.launch {
            for (endpoint in configuredEndpoints) {
                if (healthChecker.checkHealth(endpoint.url)) {
                    activeEndpoint = endpoint
                    onResolved(endpoint)
                    return@launch
                }
            }
            // Default to current active if reachability checks time out
            onResolved(activeEndpoint)
        }
    }
}
