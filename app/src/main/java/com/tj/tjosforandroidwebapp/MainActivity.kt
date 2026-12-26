package com.tj.tjosforandroidwebapp

import android.content.Intent
import android.os.Bundle
import android.view.View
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
    private lateinit var loadingManager: LoadingManager
    private lateinit var errorManager: ErrorManager
    private lateinit var navigationPolicy: WebViewNavigationPolicy

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        appSettings = AppSettings(this)
        sessionManager = SessionManager()
        connectionManager = ConnectionManager(this)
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
                webView.reload()
            }
        )

        setupWebView()
        setupSwipeRefresh()
        setupBackNavigation()

        if (savedInstanceState == null) {
            connectionManager.start(
                onEndpointResolved = { endpoint ->
                    appSettings.serverUrl = endpoint.url
                    webView.loadUrl(endpoint.url)
                },
                onNetworkLost = {
                    errorManager.showError(getString(R.string.connection_error_msg))
                }
            )
        } else {
            webView.restoreState(savedInstanceState)
        }
    }

    private fun setupWebView() {
        SecureWebViewConfig.applySecureSettings(webView)

        webView.webViewClient = SecureWebViewClient(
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
                // Recover from renderer crash by reloading page
                webView.reload()
            }
        )

        webView.webChromeClient = SecureWebChromeClient(
            onProgressChangedCallback = { progress ->
                loadingManager.showLoading(progress)
            },
            onTitleReceivedCallback = { _ -> }
        )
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
                if (webView.canGoBack()) {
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
        webView.saveState(outState)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        webView.restoreState(savedInstanceState)
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onPause() {
        super.onPause()
        webView.onPause()
    }

    override fun onDestroy() {
        connectionManager.stop()
        webView.destroy()
        super.onDestroy()
    }
}
