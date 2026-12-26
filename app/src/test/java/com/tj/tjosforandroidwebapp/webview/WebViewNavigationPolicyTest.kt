package com.tj.tjosforandroidwebapp.webview

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class WebViewNavigationPolicyTest {

    private lateinit var navigationPolicy: WebViewNavigationPolicy

    @Before
    fun setUp() {
        navigationPolicy = WebViewNavigationPolicy(
            allowedHosts = setOf("192.168.31.210", "tjos.home", "tjos.local", "tj-linux.ts.net")
        )
    }

    @Test
    fun isUrlAllowed_acceptsTrustedHosts() {
        assertTrue(navigationPolicy.isUrlAllowed("https://192.168.31.210/"))
        assertTrue(navigationPolicy.isUrlAllowed("https://tjos.home/dashboard"))
        assertTrue(navigationPolicy.isUrlAllowed("https://sub.tjos.local/app"))
        assertTrue(navigationPolicy.isUrlAllowed("https://tj-linux.ts.net/"))
    }

    @Test
    fun isUrlAllowed_rejectsUntrustedAndSpoofedHosts() {
        assertFalse(navigationPolicy.isUrlAllowed("https://evil.com/"))
        assertFalse(navigationPolicy.isUrlAllowed("https://phishing-tjos.home.attacker.com/"))
        assertFalse(navigationPolicy.isUrlAllowed("https://attacker.ts.net/"))
        assertFalse(navigationPolicy.isUrlAllowed("https://google.com/"))
    }

    @Test
    fun isUrlAllowed_rejectsInvalidOrNullUrls() {
        assertFalse(navigationPolicy.isUrlAllowed(null))
        assertFalse(navigationPolicy.isUrlAllowed(""))
        assertFalse(navigationPolicy.isUrlAllowed("javascript:alert(1)"))
        assertFalse(navigationPolicy.isUrlAllowed("file:///android_asset/secret.txt"))
    }

    @Test
    fun shouldOpenInExternalBrowser_detectsExternalHttpsUrls() {
        assertTrue(navigationPolicy.shouldOpenInExternalBrowser("https://google.com"))
        assertTrue(navigationPolicy.shouldOpenInExternalBrowser("https://github.com"))
        assertFalse(navigationPolicy.shouldOpenInExternalBrowser("https://tj-linux.ts.net/app"))
    }

    @Test
    fun isSafeCustomScheme_handlesSafeSchemesOnly() {
        assertTrue(navigationPolicy.isSafeCustomScheme("tel:+1234567890"))
        assertTrue(navigationPolicy.isSafeCustomScheme("mailto:support@example.com"))
        // intent: scheme must be explicitly rejected to prevent Intent Redirection vulnerabilities
        assertFalse(navigationPolicy.isSafeCustomScheme("intent:#Intent;component=com.evil/.Main;end"))
        assertFalse(navigationPolicy.isSafeCustomScheme("customscheme://run"))
    }
}
