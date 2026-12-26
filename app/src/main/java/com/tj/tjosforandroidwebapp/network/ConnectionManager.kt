package com.tj.tjosforandroidwebapp.network

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

enum class ConnectionMode {
    AUTO,
    LOCAL_LAN,
    TAILSCALE
}

sealed class NetworkResolutionResult {
    data class Success(val endpoint: ServerEndpoint, val isTailscale: Boolean) : NetworkResolutionResult()
    data class ConnectionFailed(val message: String) : NetworkResolutionResult()
}

class ConnectionManager(
    context: Context,
    private val healthChecker: ConnectionHealthChecker = ConnectionHealthChecker(),
    private val networkMonitor: NetworkMonitor = NetworkMonitor(context)
) {
    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private var healthCheckJob: Job? = null

    private var activeEndpoint: ServerEndpoint = ServerEndpoint.LOCAL_LAN_HTTP

    fun getActiveEndpoint(): ServerEndpoint = activeEndpoint

    fun start(
        mode: ConnectionMode,
        onResultResolved: (NetworkResolutionResult) -> Unit,
        onNetworkLost: () -> Unit
    ) {
        networkMonitor.startMonitoring { isOnline ->
            if (isOnline) {
                resolveBestEndpoint(mode, onResultResolved)
            } else {
                onNetworkLost()
            }
        }

        resolveBestEndpoint(mode, onResultResolved)
    }

    fun stop() {
        healthCheckJob?.cancel()
        networkMonitor.stopMonitoring()
    }

    fun resolveBestEndpoint(
        mode: ConnectionMode,
        onResolved: (NetworkResolutionResult) -> Unit
    ) {
        healthCheckJob?.cancel()
        healthCheckJob = scope.launch {
            when (mode) {
                ConnectionMode.LOCAL_LAN -> {
                    activeEndpoint = ServerEndpoint.LOCAL_LAN_HTTP
                    onResolved(NetworkResolutionResult.Success(activeEndpoint, isTailscale = false))
                }
                ConnectionMode.TAILSCALE -> {
                    activeEndpoint = ServerEndpoint.TAILSCALE_HTTPS
                    onResolved(NetworkResolutionResult.Success(activeEndpoint, isTailscale = true))
                }
                ConnectionMode.AUTO -> {
                    // 1. Try Local LAN HTTP endpoint first (http://192.168.31.210:8080/)
                    when (healthChecker.checkHealth(ServerEndpoint.LOCAL_LAN_HTTP.url)) {
                        is HealthCheckResult.Healthy -> {
                            activeEndpoint = ServerEndpoint.LOCAL_LAN_HTTP
                            onResolved(NetworkResolutionResult.Success(activeEndpoint, isTailscale = false))
                            return@launch
                        }
                        else -> {}
                    }

                    // 2. Try Tailscale HTTPS endpoint (https://tj-linux.ts.net/)
                    when (healthChecker.checkHealth(ServerEndpoint.TAILSCALE_HTTPS.url)) {
                        is HealthCheckResult.Healthy -> {
                            activeEndpoint = ServerEndpoint.TAILSCALE_HTTPS
                            onResolved(NetworkResolutionResult.Success(activeEndpoint, isTailscale = true))
                            return@launch
                        }
                        else -> {
                            // Fallback gracefully to Local LAN endpoint so page loads inside WebView
                            activeEndpoint = ServerEndpoint.LOCAL_LAN_HTTP
                            onResolved(NetworkResolutionResult.Success(activeEndpoint, isTailscale = false))
                        }
                    }
                }
            }
        }
    }
}
