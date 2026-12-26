package com.tj.tjosforandroidwebapp.webview

object WebViewSecurityPolicy {
    // Exact trusted hostnames allowed for TJ OS
    val ALLOWED_HOSTS = setOf(
        "192.168.31.210",
        "tjos.local",
        "tjos.home",
        "tj-linux",
        "tj-linux.ts.net"
    )

    val ALLOWED_SCHEMES = setOf("http", "https")

    // Explicitly allowed safe custom URI schemes.
    // NOTE: 'intent:' is intentionally excluded to prevent Intent Redirection vulnerabilities.
    val SAFE_CUSTOM_SCHEMES = setOf("tel", "mailto")
}
