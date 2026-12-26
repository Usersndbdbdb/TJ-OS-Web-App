package com.tj.tjosforandroidwebapp.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class ConnectionHealthChecker(
    private val timeoutMs: Int = 3000
) {
    suspend fun checkHealth(endpointUrl: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val url = URL(endpointUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = timeoutMs
            connection.readTimeout = timeoutMs
            connection.requestMethod = "HEAD"
            connection.instanceFollowRedirects = true
            val responseCode = connection.responseCode
            connection.disconnect()
            responseCode in 200..399
        } catch (_: Exception) {
            false
        }
    }
}
