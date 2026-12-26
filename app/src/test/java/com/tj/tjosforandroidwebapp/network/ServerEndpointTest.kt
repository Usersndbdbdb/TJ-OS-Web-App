package com.tj.tjosforandroidwebapp.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ServerEndpointTest {

    @Test
    fun defaultLocalLanEndpoint_isConfiguredCorrectly() {
        val endpoint = ServerEndpoint.LOCAL_LAN_HTTPS
        assertTrue(endpoint.isLocalLan)
        assertEquals("Local Home LAN (HTTPS)", endpoint.name)
        assertEquals("192.168.31.210", endpoint.host)
        assertEquals(443, endpoint.port)
        assertTrue(endpoint.url.startsWith("https://"))
    }

    @Test
    fun defaultTailscaleEndpoint_isConfiguredCorrectly() {
        val endpoint = ServerEndpoint.TAILSCALE_HTTPS
        assertTrue(endpoint.isTailscale)
        assertEquals("Tailscale Network (HTTPS)", endpoint.name)
        assertEquals("tj-linux.ts.net", endpoint.host)
        assertEquals(443, endpoint.port)
        assertTrue(endpoint.url.startsWith("https://"))
    }

    @Test
    fun jellyfinEndpoint_isLocalLanOnly() {
        val endpoint = ServerEndpoint.JELLYFIN_LOCAL_ONLY
        assertTrue(endpoint.isLocalLan)
        assertFalse(endpoint.isTailscale)
        assertEquals("Jellyfin Local Media", endpoint.name)
        assertEquals("192.168.31.210", endpoint.host)
        assertEquals(8096, endpoint.port)
    }
}
