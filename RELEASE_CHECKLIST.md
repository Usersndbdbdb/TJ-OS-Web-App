# TJ OS Application Release Checklist

## Pre-Release Verification

- [x] **Cleartext Traffic:** Verified `android:usesCleartextTraffic="false"` in `AndroidManifest.xml`.
- [x] **Network Security Config:** Verified `res/xml/network_security_config.xml` disables cleartext.
- [x] **WebView Security:**
  - `allowFileAccess = false`
  - `mixedContentMode = MIXED_CONTENT_NEVER_ALLOW`
  - `safeBrowsingEnabled = true`
  - `setAcceptThirdPartyCookies(webView, false)`
- [x] **WebView Debugging:** Restricted `setWebContentsDebuggingEnabled(BuildConfig.DEBUG)` strictly to debug builds.
- [x] **SSL Error Handling:** Verified `handler.cancel()` in `onReceivedSslError`. No `handler.proceed()`.
- [x] **Code Shrinking & R8:** Verified `isMinifyEnabled = true` and `isShrinkResources = true` in release build config.
- [x] **Secrets & Credentials:** Verified zero hardcoded signing keys, passwords, or tokens in source code.
- [x] **Automated Tests:** Verified unit test suite passing (`./gradlew test`).
- [x] **Clean Release Assembly:** Verified successful build output via `./gradlew app:assembleRelease`.

---

## Post-Release Physical Device Checklist

- [ ] Install release APK on physical Android device.
- [ ] Connect to local home Wi-Fi and verify login page load.
- [ ] Disconnect Wi-Fi, enable mobile data with Tailscale active, and verify automatic endpoint fallback.
- [ ] Test pull-to-refresh swipe gesture.
- [ ] Test back button browser history navigation.
- [ ] Test external links opening in system browser.
