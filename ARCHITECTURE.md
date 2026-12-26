# TJ OS Android Application Architecture

## Package Structure

```
com.tj.tjosforandroidwebapp/
├── MainActivity.kt                      # Main Entry Activity
├── webview/
│   ├── WebViewSecurityPolicy.kt          # Host/Scheme Security Policy Constants
│   ├── WebViewNavigationPolicy.kt         # Navigation Host & Scheme Validator
│   ├── SecureWebViewConfig.kt           # WebSettings & Cookie Configuration
│   ├── SecureWebViewClient.kt           # Navigation & SSL Handling Client
│   └── SecureWebChromeClient.kt         # Progress & File Chooser Client
├── network/
│   ├── ServerEndpoint.kt                # Endpoint Data Definitions
│   ├── NetworkMonitor.kt                # ConnectivityManager Network Listener
│   ├── ConnectionHealthChecker.kt       # Background HTTP/HTTPS Ping Checker
│   └── ConnectionManager.kt             # Dual Topology Resolver (LAN / Tailscale)
├── auth/
│   ├── AuthenticationState.kt           # Sealed Class Auth Representation
│   └── SessionManager.kt                # Cookie Flush & Session Invalidation
├── security/
│   ├── SecurityPolicy.kt                # Flag Secure Window Management
│   ├── SecureStorage.kt                 # Preference Persistence Layer
│   └── BiometricManager.kt              # Biometric Availability Checker
├── ui/
│   ├── LoadingManager.kt                # Progress & SwipeRefresh Controller
│   └── ErrorManager.kt                  # Error View & Retry Controller
└── settings/
    └── AppSettings.txt / AppSettings.kt  # User App Settings Configuration
```

## Core Component Architecture

### 1. WebView Security Layer (`webview/`)
Separates WebSettings configuration, navigation policies, SSL handling, and WebChrome callbacks into clean single-responsibility components.

### 2. Network Topology & Fallback Layer (`network/`)
Implements an asynchronous network resolver using Kotlin Coroutines (`Dispatchers.IO` and `Dispatchers.Main`). Checks LAN HTTPS and Tailscale endpoints in sequence, seamlessly picking the best reachable route.

### 3. Session & Storage Layer (`auth/` & `security/`)
Maintains session cookie sync via Android `CookieManager` without exposing tokens to application logs or external storage.
