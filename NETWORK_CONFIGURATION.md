# TJ OS Network Configuration & Topology Guide

## Overview

The TJ OS Android application supports two secure network topologies:

1. **Local Home Network (LAN):** Connects to the local home server via HTTPS when on the home Wi-Fi.
2. **Remote Tailscale Network:** Connects via Tailscale domain (`*.ts.net`) when away from home.

---

## Configured Endpoints

| Topology | Target Endpoint | Transport Security |
|---|---|---|
| **Local Home LAN** | `https://192.168.31.210:8080/` | TLS / HTTPS |
| **Tailscale Network** | `https://tjos.ts.net/` | Tailscale HTTPS |

---

## Health Check & Automatic Resolver Workflow

```
[ App Started ]
       │
       ▼
[ NetworkMonitor: Active Connection Check ]
       │
       ├──► (Offline) ──► Show Connection Error UI with Retry Button
       │
       └──► (Online)
               │
               ▼
   [ ConnectionHealthChecker ]
   ├── Try Local LAN Endpoint (Timeout: 3000ms)
   │     ├── Reachable ──► Load Local LAN Endpoint
   │     └── Failed
   │
   └── Try Tailscale Endpoint (Timeout: 3000ms)
         ├── Reachable ──► Load Tailscale Endpoint
         └── Failed ──► Default to Last Known Active Endpoint
```

---

## Infrastructure Requirements (Server Side)

1. **Reverse Proxy (Caddy / Nginx):**
   - Must expose valid TLS certificates (e.g. Let's Encrypt or Tailscale HTTPS certificate).
2. **Tailscale Serve:**
   - Use `tailscale serve https:443 / http://localhost:8080` on the Ubuntu home server for secure remote access without exposing public router ports.
