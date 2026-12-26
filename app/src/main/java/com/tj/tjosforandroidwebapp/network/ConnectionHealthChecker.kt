package com.tj.tjosforandroidwebapp.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException

sealed class HealthCheckResult {
    data class Healthy(val responseCode: Int) : HealthCheckResult()
    data class SslProtocolError(val message: String) : HealthCheckResult()
    data class Unreachable(val message: String) : HealthCheckResult()
}

class ConnectionHealthChecker(
    private val timeoutMs: Int = 3000
) {
    suspend fun checkHealth(endpointUrl: String): HealthCheckResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        return@withContext try {
            val url = URL(endpointUrl)
            connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = timeoutMs
            connection.readTimeout = timeoutMs
            connection.requestMethod = "GET"
            connection.instanceFollowRedirects = false

            val responseCode = connection.responseCode
            if (responseCode in 100..499) {
                HealthCheckResult.Healthy(responseCode)
            } else {
                HealthCheckResult.Unreachable("Server returned status code $responseCode")
            }
        } catch (e: SSLHandshakeException) {
            HealthCheckResult.SslProtocolError("SSL/TLS Handshake failed: ${e.localizedMessage}")
        } catch (e: SSLException) {
            HealthCheckResult.SslProtocolError("SSL Protocol mismatch error: ${e.localizedMessage}")
        } catch (e: IOException) {
            HealthCheckResult.Unreachable("Endpoint unreachable: ${e.localizedMessage}")
        } catch (e: Exception) {
            HealthCheckResult.Unreachable("Connection error: ${e.localizedMessage}")
        } finally {
            connection?.disconnect()
        }
    }
}
