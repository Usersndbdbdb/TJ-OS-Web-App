package com.tj.tjosforandroidwebapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.tj.tjosforandroidwebapp.auth.SessionManager
import com.tj.tjosforandroidwebapp.network.ConnectionManager
import com.tj.tjosforandroidwebapp.network.JellyfinManager
import com.tj.tjosforandroidwebapp.network.NetworkResolutionResult
import com.tj.tjosforandroidwebapp.settings.AppSettings
import com.tj.tjosforandroidwebapp.ui.ErrorManager
import com.tj.tjosforandroidwebapp.ui.LoadingManager
import com.tj.tjosforandroidwebapp.webview.SecureWebChromeClient
import com.tj.tjosforandroidwebapp.webview.SecureWebViewClient
import com.tj.tjosforandroidwebapp.webview.SecureWebViewConfig
import com.tj.tjosforandroidwebapp.webview.WebViewNavigationPolicy

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var errorContainer: LinearLayout
    private lateinit var errorMessageTextView: TextView
    private lateinit var btnRetry: Button

    private lateinit var appSettings: AppSettings
    private lateinit var sessionManager: SessionManager
    private lateinit var connectionManager: ConnectionManager
    private lateinit var jellyfinManager: JellyfinManager
    private lateinit var loadingManager: LoadingManager
    private lateinit var errorManager: ErrorManager
    private lateinit var navigationPolicy: WebViewNavigationPolicy

    private var currentActiveUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        appSettings = AppSettings(this)
        sessionManager = SessionManager()
        connectionManager = ConnectionManager(this)
        jellyfinManager = JellyfinManager()
        navigationPolicy = WebViewNavigationPolicy()

        val rootLayout = findViewById<View>(R.id.rootLayout)
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = systemBars.top)
            insets
        }

        webView = findViewById(R.id.webView)
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)
        progressBar = findViewById(R.id.progressBar)
        errorContainer = findViewById(R.id.errorContainer)
        errorMessageTextView = findViewById(R.id.errorMessage)
        btnRetry = findViewById(R.id.btnRetry)

        loadingManager = LoadingManager(progressBar, swipeRefreshLayout)
        errorManager = ErrorManager(
            errorContainer,
            errorMessageTextView,
            btnRetry,
            swipeRefreshLayout,
            onRetryRequested = {
                resolveAndLoadEndpoint()
            }
        )

        setupWebView(webView)
        setupSwipeRefresh()
        setupBackNavigation()

        if (savedInstanceState == null) {
            startConnectionResolution()
        } else {
            webView.restoreState(savedInstanceState)
        }
    }

    private fun startConnectionResolution() {
        connectionManager.start(
            onResultResolved = { result ->
                handleResolutionResult(result)
            },
            onNetworkLost = {
                errorManager.showError(getString(R.string.connection_error_msg))
            }
        )
    }

    private fun resolveAndLoadEndpoint() {
        connectionManager.resolveBestEndpoint { result ->
            handleResolutionResult(result)
        }
    }

    private fun handleResolutionResult(result: NetworkResolutionResult) {
        when (result) {
            is NetworkResolutionResult.Success -> {
                errorManager.hideError()
                currentActiveUrl = result.endpoint.url
                appSettings.serverUrl = result.endpoint.url
                webView.loadUrl(result.endpoint.url)
            }
            is NetworkResolutionResult.SslConfigurationRequired -> {
                errorManager.showError(result.message)
            }
            is NetworkResolutionResult.ConnectionFailed -> {
                errorManager.showError(result.message)
            }
        }
    }

    private fun setupWebView(targetWebView: WebView) {
        SecureWebViewConfig.applySecureSettings(targetWebView)

        targetWebView.webViewClient = SecureWebViewClient(
            navigationPolicy = navigationPolicy,
            onExternalUrlRequested = { url ->
                openExternalUrl(url)
            },
            onPageLoadStarted = {
                loadingManager.showLoading(10)
            },
            onPageLoadFinished = {
                loadingManager.hideLoading()
                sessionManager.syncCookies()
            },
            onErrorEncountered = { errorMessage ->
                errorManager.showError(errorMessage)
            },
            onRendererCrashed = {
                recreateWebViewInstance()
            }
        )

        targetWebView.webChromeClient = SecureWebChromeClient(
            onProgressChangedCallback = { progress ->
                loadingManager.showLoading(progress)
            },
            onTitleReceivedCallback = { _ -> }
        )
    }

    private fun recreateWebViewInstance() {
        try {
            swipeRefreshLayout.removeView(webView)
            webView.stopLoading()
            webView.destroy()

            val newWebView = WebView(this)
            newWebView.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setupWebView(newWebView)
            swipeRefreshLayout.addView(newWebView)
            webView = newWebView

            currentActiveUrl?.let { url ->
                webView.loadUrl(url)
            } ?: startConnectionResolution()
        } catch (_: Exception) {
            startConnectionResolution()
        }
    }

    private fun openExternalUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener {
            errorManager.hideError()
            webView.reload()
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (::webView.isInitialized && webView.canGoBack()) {
                    webView.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::webView.isInitialized) {
            webView.saveState(outState)
        }
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        if (::webView.isInitialized) {
            webView.restoreState(savedInstanceState)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::webView.isInitialized) {
            webView.onResume()
        }
    }

    override fun onPause() {
        super.onPause()
        if (::webView.isInitialized) {
            webView.onPause()
        }
    }

    override fun onDestroy() {
        connectionManager.stop()
        if (::webView.isInitialized) {
            webView.destroy()
        }
        super.onDestroy()
    }
}
