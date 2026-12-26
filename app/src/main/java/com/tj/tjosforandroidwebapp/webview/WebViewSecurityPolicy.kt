package com.tj.tjosforandroidwebapp.webview

object WebViewSecurityPolicy {
    // Default trusted origins/hosts for TJ OS
    val DEFAULT_ALLOWED_HOSTS = setOf(
        "192.168.31.210",
        "tjos.local",
        "tjos.home",
        "100.64.0.1"
    )

    val ALLOWED_SCHEMES = setOf("http", "https")
    val SAFE_CUSTOM_SCHEMES = setOf("tel", "mailto", "intent")
}
