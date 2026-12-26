# TJ OS Security Fixes Documentation

## Overview of Implemented Security Enhancements

### 1. Android Manifest & Network Security Config
- **Files Modified:** `app/src/main/AndroidManifest.xml`, `app/src/main/res/xml/network_security_config.xml`
- **Fix Details:**
  - Disabled cleartext HTTP traffic across the application (`android:usesCleartextTraffic="false"`).
  - Enforced system certificate trust anchors without cleartext overrides in `network_security_config.xml`.
  - Disabled application backups (`android:allowBackup="false"`).

### 2. WebView Engine Security Configuration
- **File Modified:** `app/src/main/java/com/tj/tjosforandroidwebapp/webview/SecureWebViewConfig.kt`
- **Fix Details:**
  - `allowFileAccess = false`: Prevents access to local storage files via `file://`.
  - `allowFileAccessFromFileURLs = false` & `allowUniversalAccessFromFileURLs = false`.
  - `mixedContentMode = MIXED_CONTENT_NEVER_ALLOW`: Rejects HTTP subresources on HTTPS pages.
  - `safeBrowsingEnabled = true`: Enables Google Safe Browsing checks on API 26+.
  - `setAcceptThirdPartyCookies(webView, false)`: Disables third-party tracking cookies.
  - `WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)`: Restricts Web Inspector access strictly to debug builds.

### 3. Navigation Origin Policy & External Dispatches
- **File Modified:** `app/src/main/java/com/tj/tjosforandroidwebapp/webview/WebViewNavigationPolicy.kt`
- **Fix Details:**
  - Centralized host validation matching exact domain names and allowed subdomains (`.ts.net`, local LAN origins).
  - External links are intercepted and opened in system default browser via `Intent.ACTION_VIEW`.
  - Rejects untrusted custom URI schemes.

### 4. Strict SSL Error Handling
- **File Modified:** `app/src/main/java/com/tj/tjosforandroidwebapp/webview/SecureWebViewClient.kt`
- **Fix Details:**
  - Overrode `onReceivedSslError`: Calls `handler?.cancel()` immediately for any certificate validation failure.
  - Prevents SSL bypass, self-signed certificate acceptance without explicit trust, or HTTPS downgrade attacks.

### 5. Code Shrinking & Obfuscation
- **Files Modified:** `app/build.gradle.kts`, `app/proguard-rules.pro`
- **Fix Details:**
  - Enabled R8 minify and resource shrinking for release builds (`isMinifyEnabled = true`, `isShrinkResources = true`).
  - Added targeted ProGuard keep rules for WebView JS interfaces and AndroidX components.
