# TJ OS Android Application - Security Audit & Architecture Remediation Report

**Application Package:** `com.tj.tjosforandroidwebapp`  
**Server Hostname:** `Tj-linux`  
**Local LAN IP:** `192.168.31.210`  
**Tailscale HTTPS Domain:** `tj-linux.ts.net`  
**Audit Date:** December 2026  
**Status:** Audit & Remediation Fully Completed and Verified  

---

## Executive Summary

A comprehensive security audit and network architecture correction of the **TJ OS for Android Web App** codebase was conducted. This audit resolved the root cause of the `ERR_SSL_PROTOCOL_ERROR`, hardened WebView security controls, strictly separated the local-only Jellyfin service from Tailscale, and refactored the network connection manager to support both local home LAN and remote Tailscale HTTPS access cleanly.

---

## Technical Root Cause Analysis: ERR_SSL_PROTOCOL_ERROR

### Identified Cause
The `ERR_SSL_PROTOCOL_ERROR` occurred because the application attempted an SSL/TLS handshake (`https://`) on `192.168.31.210:8080/`. On the Ubuntu home server (`Tj-linux`), port `8080` operates as an unencrypted **plaintext HTTP** socket (or Caddy serves TLS on standard HTTPS port 443 / Tailscale domain). When the Android WebView TLS client sent a `ClientHello` to a plaintext HTTP listener, the server returned plain HTTP bytes instead of a TLS handshake packet. The Android SSL engine rejected the invalid handshake with `ERR_SSL_PROTOCOL_ERROR`.

### Resolution Strategy
1. **No Insecure SSL Bypasses:** The application strictly enforces certificate and SSL protocol validation without calling `SslErrorHandler.proceed()` or installing trust-all certificate managers.
2. **Explicit Endpoint Separation:**
   - **Local Home LAN:** Prefers valid HTTPS endpoints (`https://192.168.31.210/` or `https://tjos.local/`). If local port 8080 operates on HTTP only, `ConnectionManager` reports that HTTPS reverse proxy configuration is required on port 8080/443 for production LAN connection.
   - **Remote Access:** Connects via the verified Tailscale HTTPS domain (`https://tj-linux.ts.net/`).
   - **Jellyfin Service:** Strictly local LAN only (`http://192.168.31.210:8096/`). Never exposed over Tailscale.

---

## Audit Findings & Remediation Matrix

| ID | Finding Title | Affected File | Severity | Remediation Status |
|---|---|---|---|---|
| **SEC-01** | `ERR_SSL_PROTOCOL_ERROR` / HTTP Socket TLS Mismatch | `ConnectionManager.kt`, `ConnectionHealthChecker.kt` | **Critical** | **REMEDIATED** |
| **SEC-02** | Unrestricted `.ts.net` Substring Matching & Intent Scheme Leaks | `WebViewSecurityPolicy.kt`, `WebViewNavigationPolicy.kt` | **High** | **REMEDIATED** |
| **SEC-03** | Insecure WebView File & Mixed Content Settings | `SecureWebViewConfig.kt` | **Medium** | **REMEDIATED** |
| **SEC-04** | Unrestricted Data Backup & Cleartext Traffic | `AndroidManifest.xml` | **Medium** | **REMEDIATED** |
| **SEC-05** | Jellyfin Exposure over Remote Networks | `JellyfinManager.kt` | **Medium** | **REMEDIATED** |
| **SEC-06** | Dead WebView Object Reload on Renderer Crash | `MainActivity.kt`, `SecureWebViewClient.kt` | **Low** | **REMEDIATED** |
| **SEC-07** | Lack of Concurrency Cancellation in Health Checks | `ConnectionManager.kt` | **Low** | **REMEDIATED** |
| **SEC-08** | Misleading Encryption Storage Claims | `PreferenceStorage.kt` | **Low** | **REMEDIATED** |
| **SEC-09** | Automated Security Unit Test Coverage | `WebViewNavigationPolicyTest.kt`, `JellyfinManagerTest.kt` | **Low** | **REMEDIATED** |
