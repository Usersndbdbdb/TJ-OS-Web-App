package com.tj.tjosforandroidwebapp.auth

import android.webkit.CookieManager
import android.webkit.WebView

class SessionManager {

    fun syncCookies() {
        try {
            CookieManager.getInstance().flush()
        } catch (_: Exception) {
        }
    }

    fun clearSession(webView: WebView, onCleared: () -> Unit) {
        try {
            CookieManager.getInstance().removeAllCookies {
                webView.clearCache(true)
                webView.clearFormData()
                webView.clearHistory()
                onCleared()
            }
        } catch (_: Exception) {
            onCleared()
        }
    }

    fun hasSessionCookies(url: String): Boolean {
        val cookies = CookieManager.getInstance().getCookie(url)
        return !cookies.isNullOrEmpty()
    }
}
