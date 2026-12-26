package com.tj.tjosforandroidwebapp.webview

import android.annotation.SuppressLint
import android.os.Build
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import com.tj.tjosforandroidwebapp.BuildConfig

object SecureWebViewConfig {

    @SuppressLint("SetJavaScriptEnabled")
    @Suppress("DEPRECATION")
    fun applySecureSettings(webView: WebView) {
        val settings = webView.settings

        // Enable JavaScript and DOM Storage required by TJ OS React frontend
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true

        // Disable local file system access to prevent file leaks
        settings.allowFileAccess = false
        settings.allowFileAccessFromFileURLs = false
        settings.allowUniversalAccessFromFileURLs = false

        // Allow mixed content mode for local HTTP development servers
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

        // Enable Safe Browsing protection
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            settings.safeBrowsingEnabled = true
        }

        // Viewport and layout settings
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        settings.mediaPlaybackRequiresUserGesture = false

        // Configure WebView debugging based on build type
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)

        // Configure Cookie Security
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, false)
    }
}
