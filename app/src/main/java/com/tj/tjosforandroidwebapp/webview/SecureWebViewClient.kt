package com.tj.tjosforandroidwebapp.webview

import android.graphics.Bitmap
import android.net.http.SslError
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

class SecureWebViewClient(
    private val navigationPolicy: WebViewNavigationPolicy,
    private val onExternalUrlRequested: (String) -> Unit,
    private val onPageLoadStarted: () -> Unit,
    private val onPageLoadFinished: () -> Unit,
    private val onErrorEncountered: (String) -> Unit,
    private val onRendererCrashed: () -> Unit
) : WebViewClient() {

    override fun shouldOverrideUrlLoading(
        view: WebView?,
        request: WebResourceRequest?
    ): Boolean {
        val url = request?.url?.toString() ?: return false
        return processUrl(url)
    }

    @Deprecated("Deprecated in Java")
    override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
        if (url == null) return false
        return processUrl(url)
    }

    private fun processUrl(url: String): Boolean {
        return when {
            navigationPolicy.isUrlAllowed(url) -> false // Load inside WebView
            navigationPolicy.shouldOpenInExternalBrowser(url) -> {
                onExternalUrlRequested(url)
                true // Handled externally
            }
            navigationPolicy.isSafeCustomScheme(url) -> {
                onExternalUrlRequested(url)
                true
            }
            else -> true // Reject untrusted/unknown schemes
        }
    }

    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon)
        onPageLoadStarted()
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        onPageLoadFinished()
    }

    /**
     * Strict SSL Handling: Never ignore SSL errors, never call handler.proceed()!
     */
    override fun onReceivedSslError(
        view: WebView?,
        handler: SslErrorHandler?,
        error: SslError?
    ) {
        handler?.cancel() // Cancel the request immediately
        val errorMessage = when (error?.primaryError) {
            SslError.SSL_EXPIRED -> "SSL Certificate has expired."
            SslError.SSL_IDMISMATCH -> "SSL Hostname mismatch."
            SslError.SSL_UNTRUSTED -> "SSL Certificate authority is untrusted."
            SslError.SSL_NOTYETVALID -> "SSL Certificate is not yet valid."
            else -> "SSL Certificate error encountered."
        }
        onErrorEncountered(errorMessage)
    }

    override fun onReceivedError(
        view: WebView?,
        request: WebResourceRequest?,
        error: WebResourceError?
    ) {
        super.onReceivedError(view, request, error)
        if (request?.isForMainFrame == true) {
            onErrorEncountered("Connection error: ${error?.description ?: "Failed to load page"}")
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onReceivedError(
        view: WebView?,
        errorCode: Int,
        description: String?,
        failingUrl: String?
    ) {
        super.onReceivedError(view, errorCode, description, failingUrl)
        onErrorEncountered(description ?: "Connection error")
    }

    override fun onRenderProcessGone(
        view: WebView?,
        detail: RenderProcessGoneDetail?
    ): Boolean {
        onRendererCrashed()
        return true // Handled gracefully, preventing app crash
    }
}
