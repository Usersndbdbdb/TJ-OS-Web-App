package com.tj.tjosforandroidwebapp.network

data class ServerEndpoint(
    val name: String,
    val url: String,
    val host: String,
    val port: Int,
    val isTailscale: Boolean = false,
    val isLocalLan: Boolean = false,
    val isHttps: Boolean = false
) {
    companion object {
        val LOCAL_LAN_HTTP = ServerEndpoint(
            name = "Local Home LAN",
            url = "http://192.168.31.210:8080/",
            host = "192.168.31.210",
            port = 8080,
            isLocalLan = true,
            isHttps = false
        )

        val TAILSCALE_HTTPS = ServerEndpoint(
            name = "Tailscale Network",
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
