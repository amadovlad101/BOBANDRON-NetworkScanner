# LuneScan 0.2.0

Android network reachability scanner for Android 10+ (API 29). No root and no VPN service. Checks run through the phone's currently active network (including an enabled VPN, if present).

## Checks
- DNS lookup and resolved IPv4/IPv6 addresses
- TCP connection to port 443
- HTTPS/TLS response and HTTP status
- Response time
- Human-readable states: Доступен, Ограничен, Недоступен

## Use
- Add a domain manually or import a text/CSV list (up to 10,000 domains).
- Run a scan (up to 10 parallel checks).
- Tap a result for DNS/IP, TCP, HTTPS and timing details.
- Export the latest scan to CSV.

A successful HTTPS response confirms that the host responded over HTTPS from the current network. It does not prove that every page or service feature is usable. A failed check may be temporary or caused by filtering, DNS, routing, or the remote host.

## Build
GitHub Actions builds a debug APK on pushes to main. Download the LuneScan-debug artifact from the latest successful workflow run.
