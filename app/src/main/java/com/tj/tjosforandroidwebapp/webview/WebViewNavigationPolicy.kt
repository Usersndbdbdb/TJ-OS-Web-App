package com.tj.tjosforandroidwebapp.webview

import java.net.URI

class WebViewNavigationPolicy(
    private val allowedHosts: Set<String> = WebViewSecurityPolicy.ALLOWED_HOSTS
) {

    /**
     * Determines whether the given URL is allowed to be loaded directly within the WebView.
     * Enforces exact scheme and exact hostname matching without wildcard or substring vulnerabilities.
     */
    fun isUrlAllowed(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val (scheme, host) = parseSchemeAndHost(url) ?: return false

        if (scheme !in WebViewSecurityPolicy.ALLOWED_SCHEMES) return false

        // Exact match or exact subdomain match for explicitly configured allowed hosts only
        return allowedHosts.any { allowed ->
            host == allowed || host.endsWith(".$allowed")
        }
    }

    /**
     * Determines if an external HTTPS/HTTP URL should be opened in the system browser.
     */
    fun shouldOpenInExternalBrowser(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val (scheme, _) = parseSchemeAndHost(url) ?: return false

        if (scheme == "http" || scheme == "https") {
            return !isUrlAllowed(url)
        }
        return false
    }

    /**
     * Validates safe custom schemes (such as tel:, mailto:). Rejects intent: and unknown schemes.
     */
    fun isSafeCustomScheme(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val scheme = try {
            URI(url).scheme?.lowercase()
        } catch (_: Exception) {
            null
        } ?: return false

        return scheme in WebViewSecurityPolicy.SAFE_CUSTOM_SCHEMES
    }

    private fun parseSchemeAndHost(url: String): Pair<String, String>? {
        return try {
            val uri = URI(url)
            val scheme = uri.scheme?.lowercase() ?: return null
            val host = uri.host?.lowercase() ?: return null
            Pair(scheme, host)
        } catch (_: Exception) {
            null
        }
    }
}
