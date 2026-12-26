# TJ OS Android Automated Test Report

**Execution Date:** December 2026  
**Test Runner:** Gradle JUnit 4 Engine (`:app:testDebugUnitTest`)  

---

## Test Execution Summary

```
Task: :app:testDebugUnitTest
Result: 11 passed, 0 skipped, 0 failed
Duration: 1.95s
```

### Executed Unit Tests

| Class | Method | Result | Description |
|---|---|---|---|
| `WebViewNavigationPolicyTest` | `isUrlAllowed_acceptsTrustedHosts` | **PASSED** | Verifies LAN IP (`192.168.31.210`), local hostnames (`tjos.home`, `tjos.local`), and Tailscale domain (`tj-linux.ts.net`) are accepted. |
| `WebViewNavigationPolicyTest` | `isUrlAllowed_rejectsUntrustedAndSpoofedHosts` | **PASSED** | Verifies untrusted domains (`evil.com`), spoofed Tailscale domains (`attacker.ts.net`), and external sites (`google.com`) are rejected. |
| `WebViewNavigationPolicyTest` | `isUrlAllowed_rejectsInvalidOrNullUrls` | **PASSED** | Verifies `null`, empty strings, `javascript:`, and `file://` scheme URLs are rejected. |
| `WebViewNavigationPolicyTest` | `shouldOpenInExternalBrowser_detectsExternalHttpsUrls` | **PASSED** | Verifies external HTTPS links (Google, GitHub) route to external browser. |
| `WebViewNavigationPolicyTest` | `isSafeCustomScheme_handlesSafeSchemesOnly` | **PASSED** | Verifies `tel:` and `mailto:` are allowed while `intent:` is explicitly rejected. |
| `ServerEndpointTest` | `defaultLocalLanEndpoint_isConfiguredCorrectly` | **PASSED** | Verifies Local LAN HTTPS endpoint properties. |
| `ServerEndpointTest` | `defaultTailscaleEndpoint_isConfiguredCorrectly` | **PASSED** | Verifies Tailscale HTTPS endpoint properties. |
| `ServerEndpointTest` | `jellyfinEndpoint_isLocalLanOnly` | **PASSED** | Verifies Jellyfin endpoint is configured as Local LAN Only. |
| `JellyfinManagerTest` | `checkJellyfinState_whenRemote_returnsUnavailableRemoteWithoutRequest` | **PASSED** | Verifies Jellyfin returns `UnavailableRemote` without sending remote requests when on Tailscale. |
| `JellyfinManagerTest` | `checkJellyfinState_whenLocalLanConnected_returnsJellyfinState` | **PASSED** | Verifies Jellyfin checks local network health when connected to home Wi-Fi. |
| `ExampleUnitTest` | `addition_isCorrect` | **PASSED** | Baseline JVM test. |

---

## Build Verification Summary

| Build Variant | Command | Result |
|---|---|---|
| **Debug Build** | `./gradlew app:assembleDebug` | **SUCCESS** |
| **Release Build** | `./gradlew app:assembleRelease` | **SUCCESS** |
