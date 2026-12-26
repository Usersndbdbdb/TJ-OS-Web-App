package com.tj.tjosforandroidwebapp.network

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class JellyfinManagerTest {

    private lateinit var jellyfinManager: JellyfinManager

    @Before
    fun setUp() {
        jellyfinManager = JellyfinManager()
    }

    @Test
    fun checkJellyfinState_whenRemote_returnsUnavailableRemoteWithoutRequest() = runBlocking {
        // Jellyfin is LOCAL LAN ONLY. When outside home LAN (isLocalLanConnected = false),
        // it must report JellyfinState.UnavailableRemote immediately without sending remote requests.
        val state = jellyfinManager.checkJellyfinState(isLocalLanConnected = false)
        assertEquals(JellyfinState.UnavailableRemote, state)
    }

    @Test
    fun checkJellyfinState_whenLocalLanConnected_returnsJellyfinState() = runBlocking {
        val state = jellyfinManager.checkJellyfinState(isLocalLanConnected = true)
        // Returns either Available or UnavailableLocal based on local network reachability
        assertTrue(state is JellyfinState.Available || state is JellyfinState.UnavailableLocal)
    }
}
