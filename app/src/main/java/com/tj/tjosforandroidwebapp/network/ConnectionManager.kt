package com.tj.tjosforandroidwebapp.network

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed class NetworkResolutionResult {
    data class Success(val endpoint: ServerEndpoint, val isTailscale: Boolean) : NetworkResolutionResult()
    data class SslConfigurationRequired(val endpoint: ServerEndpoint, val message: String) : NetworkResolutionResult()
    data class ConnectionFailed(val message: String) : NetworkResolutionResult()
}

class ConnectionManager(
    context: Context,
    private val healthChecker: ConnectionHealthChecker = ConnectionHealthChecker(),
    private val networkMonitor: NetworkMonitor = NetworkMonitor(context)
) {
    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private var healthCheckJob: Job? = null

    private var activeEndpoint: ServerEndpoint = ServerEndpoint.TAILSCALE_HTTPS

    fun getActiveEndpoint(): ServerEndpoint = activeEndpoint

    fun start(
        onResultResolved: (NetworkResolutionResult) -> Unit,
        onNetworkLost: () -> Unit
    ) {
        networkMonitor.startMonitoring { isOnline ->
            if (isOnline) {
                resolveBestEndpoint(onResultResolved)
            } else {
                onNetworkLost()
            }
        }

        if (networkMonitor.isCurrentlyConnected()) {
            resolveBestEndpoint(onResultResolved)
        } else {
            onNetworkLost()
        }
    }

    fun stop() {
        healthCheckJob?.cancel()
        networkMonitor.stopMonitoring()
    }

    fun resolveBestEndpoint(onResolved: (NetworkResolutionResult) -> Unit) {
        healthCheckJob?.cancel()
        healthCheckJob = scope.launch {
            // 1. Try Local LAN HTTPS endpoint first
            when (val lanResult = healthChecker.checkHealth(ServerEndpoint.LOCAL_LAN_HTTPS.url)) {
                is HealthCheckResult.Healthy -> {
                    activeEndpoint = ServerEndpoint.LOCAL_LAN_HTTPS
                    onResolved(NetworkResolutionResult.Success(activeEndpoint, isTailscale = false))
                    return@launch
                }
                is HealthCheckResult.SslProtocolError -> {
                    // Local LAN HTTPS failed with SSL Protocol Error (e.g. port 8080 is HTTP-only)
                    onResolved(
                        NetworkResolutionResult.SslConfigurationRequired(
                            ServerEndpoint.LOCAL_LAN_HTTPS,
                            "Local LAN server port 8080 operates over unencrypted HTTP. HTTPS reverse proxy configuration is required for production secure LAN connection."
                        )
                    )
                    return@launch
                }
                is HealthCheckResult.Unreachable -> {
                    // LAN not reachable, fallback to Tailscale HTTPS
                }
            }

            // 2. Try verified Tailscale HTTPS endpoint for remote access
            when (val tsResult = healthChecker.checkHealth(ServerEndpoint.TAILSCALE_HTTPS.url)) {
                is HealthCheckResult.Healthy -> {
                    activeEndpoint = ServerEndpoint.TAILSCALE_HTTPS
                    onResolved(NetworkResolutionResult.Success(activeEndpoint, isTailscale = true))
                    return@launch
                }
                is HealthCheckResult.SslProtocolError -> {
                    onResolved(
                        NetworkResolutionResult.SslConfigurationRequired(
                            ServerEndpoint.TAILSCALE_HTTPS,
                            "Tailscale HTTPS certificate verification failed: ${tsResult.message}"
                        )
                    )
                    return@launch
                }
                is HealthCheckResult.Unreachable -> {
                    onResolved(
                        NetworkResolutionResult.ConnectionFailed(
                            "Unable to connect to TJ OS home server via Local LAN or Tailscale. Please check your network or Tailscale connection."
                        )
                    )
                }
            }
        }
    }
}
