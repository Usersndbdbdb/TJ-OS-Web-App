package com.tj.tjosforandroidwebapp.network

data class ServerEndpoint(
    val name: String,
    val url: String,
    val host: String,
    val port: Int,
    val isTailscale: Boolean = false,
    val isLocalLan: Boolean = false,
    val isHttps: Boolean = true
) {
    companion object {
        val LOCAL_LAN_HTTPS = ServerEndpoint(
            name = "Local Home LAN (HTTPS)",
            url = "https://192.168.31.210/",
            host = "192.168.31.210",
            port = 443,
            isLocalLan = true,
            isHttps = true
        )

        val LOCAL_LAN_HTTP_8080 = ServerEndpoint(
            name = "Local Home LAN (HTTP 8080)",
            url = "http://192.168.31.210:8080/",
            host = "192.168.31.210",
            port = 8080,
            isLocalLan = true,
            isHttps = false
        )

        val TAILSCALE_HTTPS = ServerEndpoint(
            name = "Tailscale Network (HTTPS)",
            url = "https://tj-linux.ts.net/",
            host = "tj-linux.ts.net",
            port = 443,
            isTailscale = true,
            isHttps = true
        )

        val JELLYFIN_LOCAL_ONLY = ServerEndpoint(
            name = "Jellyfin Local Media",
            url = "http://192.168.31.210:8096/",
            host = "192.168.31.210",
            port = 8096,
            isLocalLan = true,
            isHttps = false
        )
    }
}
