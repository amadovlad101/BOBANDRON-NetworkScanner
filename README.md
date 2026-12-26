# LuneScan 0.5.1

Android network reachability scanner for Android 10+ (API 29). No root and no VPN service. Checks run through the phone's currently active network (including an enabled VPN, if present).

## Checks
- DNS lookup and resolved IPv4/IPv6 addresses
- Independent IPv4 and IPv6 TCP/443 checks
- TCP connection, TLS handshake and HTTPS response
- Distinguishes successful responses, HTTP 4xx/5xx, certificate errors, DNS errors and timeouts
- Response time and diagnostic log

## Android APK signing (open-source project)

Debug and release APKs are signed with the same project signing key so that one can update the other without uninstalling. The key is intentionally public and is generated once by GitHub Actions, then stored as signing/lunescan-release.jks.b64 in this repository. The public alias and password are documented in the build configuration.

SECURITY TRADE-OFF: this public key is for convenient community builds, not for proving that an APK was produced by the official maintainer. Anyone who can access the repository can reproduce the signing key and sign a modified APK. Install APKs only from sources you trust. If you have an older LuneScan installation signed with a different key, Android will require one uninstall/reinstall to switch signatures; after that, builds using this shared key can update in place.

## Build
GitHub Actions builds both debug and release APKs. The release APK is published under GitHub Releases; the debug APK is available as a workflow artifact.
