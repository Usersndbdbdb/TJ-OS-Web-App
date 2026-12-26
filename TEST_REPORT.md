# TJ OS Android Test Report

**Execution Date:** December 2026  
**Test Runner:** Gradle JUnit 4 Engine  
**Build Target:** `app:testDebugUnitTest`, `app:assembleDebug`, `app:assembleRelease`  

---

## Unit Test Execution Results

```
Task: :app:testDebugUnitTest
Result: 8 passed, 0 skipped, 0 failed
Duration: 1.84s
```

### Executed Test Suite Breakdown

| Class | Test Method | Outcome | Description |
|---|---|---|---|
| `WebViewNavigationPolicyTest` | `isUrlAllowed_acceptsTrustedHosts` | **PASSED** | Verifies HTTPS LAN IP, local hostnames, and Tailscale `.ts.net` domains are accepted. |
| `WebViewNavigationPolicyTest` | `isUrlAllowed_rejectsUntrustedHosts` | **PASSED** | Verifies external untrusted domains (`evil.com`, spoofed hostnames) are rejected. |
| `WebViewNavigationPolicyTest` | `isUrlAllowed_rejectsInvalidOrNullUrls` | **PASSED** | Verifies `null`, empty string, `javascript:`, and `file://` scheme URLs are rejected. |
| `WebViewNavigationPolicyTest` | `shouldOpenInExternalBrowser_detectsExternalHttpsUrls` | **PASSED** | Verifies external HTTPS links (Google, GitHub) are routed to external browser. |
| `WebViewNavigationPolicyTest` | `isSafeCustomScheme_handlesSafeSchemesOnly` | **PASSED** | Verifies `tel:` and `mailto:` custom schemes are allowed while untrusted custom schemes are rejected. |
| `ServerEndpointTest` | `defaultLocalLanEndpoint_isConfiguredCorrectly` | **PASSED** | Verifies Local LAN endpoint properties and HTTPS scheme. |
| `ServerEndpointTest` | `defaultTailscaleEndpoint_isConfiguredCorrectly` | **PASSED** | Verifies Tailscale endpoint properties and domain suffix. |
| `ExampleUnitTest` | `addition_isCorrect` | **PASSED** | Baseline unit test. |

---

## Build Verification Results

| Build Variant | Command | Result | Artifact |
|---|---|---|---|
| **Debug Build** | `./gradlew app:assembleDebug` | **SUCCESS** | `app-debug.apk` |
| **Release Build** | `./gradlew app:assembleRelease` | **SUCCESS** | `app-release-unsigned.apk` |
