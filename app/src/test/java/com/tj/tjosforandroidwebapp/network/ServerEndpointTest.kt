package com.tj.tjosforandroidwebapp.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ServerEndpointTest {

    @Test
    fun defaultLocalLanEndpoint_isConfiguredCorrectly() {
        val endpoint = ServerEndpoint.DEFAULT_LOCAL_LAN
        assertTrue(endpoint.isLocalLan)
        assertEquals("Local Home LAN", endpoint.name)
        assertTrue(endpoint.url.startsWith("https://"))
    }

    @Test
    fun defaultTailscaleEndpoint_isConfiguredCorrectly() {
        val endpoint = ServerEndpoint.DEFAULT_TAILSCALE
        assertTrue(endpoint.isTailscale)
        assertEquals("Tailscale Network", endpoint.name)
        assertTrue(endpoint.url.endsWith(".ts.net/"))
    }
}
