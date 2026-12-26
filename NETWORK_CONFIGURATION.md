# TJ OS Network Architecture & Infrastructure Configuration

## Server Infrastructure Details

- **Server Hostname:** `Tj-linux`
- **Local LAN IP:** `192.168.31.210`
- **Tailscale HTTPS Domain:** `tj-linux.ts.net`
- **Tailscale HTTPS Port:** `443`
- **Jellyfin Local Port:** `8096` (Local LAN Only)
- **Caddy Reverse Proxy:** Handles TJ OS frontend and `/api/*` backend routes.

---

## Connectivity Rules & Service Separation

| Service | Supported Networks | Endpoint URL | TLS Required |
|---|---|---|---|
| **TJ OS Local LAN** | Home Wi-Fi (`192.168.31.210`) | `https://192.168.31.210/` / `https://tjos.local/` | **YES** |
| **TJ OS Remote Access** | Tailscale Network | `https://tj-linux.ts.net/` | **YES** |
| **Jellyfin Local Media** | Home Wi-Fi ONLY | `http://192.168.31.210:8096/` | Local LAN |

---

## Health Check & Automatic Resolver Workflow

```
[ App Started ]
       │
       ▼
[ NetworkMonitor: Active Connection Check ]
       │
       ├──► (Offline) ──► Show Connection Error UI
       │
       └──► (Online)
               │
               ▼
   [ ConnectionHealthChecker ]
   ├── 1. Try Local LAN HTTPS (https://192.168.31.210/ or https://tjos.local/)
   │        ├── Reachable ──► Load Local LAN Endpoint (Jellyfin Enabled)
   │        ├── SSL Protocol Mismatch (Port 8080 HTTP-only) ──► Prompt HTTPS Infrastructure Required
   │        └── Unreachable
   │
   └── 2. Try Tailscale HTTPS (https://tj-linux.ts.net/)
            ├── Reachable ──► Load Tailscale Endpoint (Jellyfin Disabled/Remote)
            └── Unreachable ──► Show Connection Failed UI
```

---

## Recommended Infrastructure Action (Server Side)

If port 8080 on the server (`Tj-linux`) currently listens over plaintext HTTP:
- Configure Caddy on `Tj-linux` to proxy HTTPS requests on port 443 or port 8080 using local TLS certificates or Tailscale Serve (`tailscale serve https:443 / http://localhost:8080`).
- This completes full end-to-end HTTPS security on both LAN and remote Tailscale connections.
