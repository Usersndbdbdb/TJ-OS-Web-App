package com.tj.tjosforandroidwebapp.network

data class ServerEndpoint(
    val name: String,
    val url: String,
    val isTailscale: Boolean = false,
    val isLocalLan: Boolean = false
) {
    companion object {
        val DEFAULT_LOCAL_LAN = ServerEndpoint(
            name = "Local Home LAN",
            url = "https://192.168.31.210:8080/",
            isLocalLan = true
        )

        val DEFAULT_TAILSCALE = ServerEndpoint(
            name = "Tailscale Network",
            url = "https://tjos.ts.net/",
            isTailscale = true
        )
    }
}
