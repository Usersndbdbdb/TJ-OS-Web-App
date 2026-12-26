# TJ OS Application Release Checklist

## Pre-Release Security & Architecture Verification

- [x] **SSL Protocol Error Prevention:** Verified HTTPS endpoints handle TLS handshakes cleanly. SSL handshake errors cleanly caught without crashes or protocol mismatches.
- [x] **Cleartext Traffic Disabled:** Verified `android:usesCleartextTraffic="false"` in `AndroidManifest.xml`.
- [x] **Network Security Configuration:** Verified `res/xml/network_security_config.xml` disables cleartext.
- [x] **Exact Host Allowlisting:** Verified `WebViewNavigationPolicy` restricts hostnames explicitly to `192.168.31.210`, `tjos.home`, `tjos.local`, `tj-linux`, and `tj-linux.ts.net`.
- [x] **Intent Scheme Security:** Verified `intent:` scheme is removed from `SAFE_CUSTOM_SCHEMES` to eliminate Intent Redirection risks.
- [x] **Jellyfin Isolation:** Verified Jellyfin (`http://192.168.31.210:8096/`) is restricted to Local LAN connections only and disabled when remote.
- [x] **WebView Renderer Crash Recovery:** Verified `recreateWebViewInstance()` destroys crashed WebView instances and creates fresh WebView containers upon renderer process loss.
- [x] **Automated Unit Tests:** Verified 11 unit tests passing via `./gradlew test`.
- [x] **Clean Build Verification:** Verified successful execution of `./gradlew app:assembleDebug` and `./gradlew app:assembleRelease`.

---

## Post-Release Physical Device Verification

- [ ] Install release APK on physical Android device.
- [ ] Connect to local home Wi-Fi and verify TJ OS loads via Local LAN HTTPS endpoint.
- [ ] Disconnect home Wi-Fi, enable Tailscale mobile data, and verify TJ OS loads via `https://tj-linux.ts.net/`.
- [ ] Verify Jellyfin shows Local-Only status when connected remotely over Tailscale.
- [ ] Verify pull-to-refresh and back navigation.
