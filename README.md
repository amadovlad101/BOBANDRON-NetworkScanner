# LuneScan

Android network diagnostics app. Android 10+ (API 29), Java, no root, no VPN mode.

## Current checks
- DNS resolution and returned IPv4/IPv6 addresses
- TCP port 443 connectivity check
- HTTPS response and TLS handshake check
- Up to 10 parallel checks
- Import up to 10,000 domains from a text/CSV file
- Export results to CSV
- Detects Wi-Fi/mobile transport and whether Android reports a VPN transport

LuneScan checks ordinary public endpoints using the device's current network route. A successful HTTPS check does not imply that a service permits hosting a proxy or relay.

## Build
GitHub Actions builds a debug APK on push to `main`. Download it from Actions → latest successful workflow run → Artifacts.
