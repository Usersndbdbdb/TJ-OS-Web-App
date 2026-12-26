# TJ OS Security Fixes Documentation

## Overview of Corrected Vulnerabilities & Security Hardening

### 1. SSL Protocol Error Diagnosis & Secure Connection Fallback
- **Files Modified:** `app/src/main/java/com/tj/tjosforandroidwebapp/network/ConnectionHealthChecker.kt`, `ConnectionManager.kt`
- **Fix Details:**
  - `ConnectionHealthChecker` catches `SSLHandshakeException` and `SSLException` during health checks, returning a structured `HealthCheckResult.SslProtocolError`.
  - Distinguishes plaintext HTTP sockets on port 8080 from verified HTTPS endpoints.
  - If local port 8080 operates on HTTP only, `ConnectionManager` displays a clear prompt explaining that Caddy HTTPS reverse proxy configuration is required on port 8080/443 for production secure LAN connections.

### 2. Tailscale Hostname Allowlisting & Scheme Security
- **Files Modified:** `app/src/main/java/com/tj/tjosforandroidwebapp/webview/WebViewSecurityPolicy.kt`, `WebViewNavigationPolicy.kt`
- **Fix Details:**
  - Removed broad `.ts.net` wildcard host matching.
  - Restricted allowed hostnames explicitly to `192.168.31.210`, `tjos.home`, `tjos.local`, `tj-linux`, and `tj-linux.ts.net`.
  - Removed `intent:` from `SAFE_CUSTOM_SCHEMES` to eliminate Intent Redirection / Application Hijacking risks. Only `tel:` and `mailto:` remain allowed.

### 3. Jellyfin Local-Only Isolation
- **File Created:** `app/src/main/java/com/tj/tjosforandroidwebapp/network/JellyfinManager.kt`
- **Fix Details:**
  - Jellyfin (`http://192.168.31.210:8096/`) is strictly restricted to home LAN connections.
  - When outside the home network (remote/Tailscale), `JellyfinManager` immediately returns `JellyfinState.UnavailableRemote` without sending inaccessible remote requests or hanging TJ OS startup.

### 4. WebView Renderer Crash Recovery
- **File Modified:** `app/src/main/java/com/tj/tjosforandroidwebapp/MainActivity.kt`
- **Fix Details:**
  - When `onRenderProcessGone` is triggered, `recreateWebViewInstance()` removes the dead `WebView` object from the layout container, calls `destroy()`, instantiates a fresh new `WebView`, re-applies secure settings, and reloads the current active URL.

### 5. Preference Storage Honesty
- **File Renamed:** `app/src/main/java/com/tj/tjosforandroidwebapp/security/PreferenceStorage.kt`
- **Fix Details:**
  - Renamed from `SecureStorage` to `PreferenceStorage` to accurately describe standard Android `SharedPreferences` usage for non-sensitive configuration, avoiding misleading security claims. Session cookies remain isolated in Android `CookieManager`.
