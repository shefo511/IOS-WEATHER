# iOS Weather

Native Android privacy-oriented app presented as a Cairo weather interface with an iOS-inspired glass visual direction.

- Application ID: `com.shefo511.iosweather` (permanent).
- Kotlin + AndroidX; minimum Android 10 / API 29.
- Four-digit automatic PIN setup/confirmation and private-home entry.
- Animated weather background, translucent glass-style UI and cloud launcher icon.
- PIN verifier protected using PBKDF2-HMAC-SHA256 and Android Keystore AES-GCM.
- GitHub Actions builds a development-only debug APK and runs unit tests.

See [PROJECT_STATE.md](PROJECT_STATE.md), [ROADMAP.md](ROADMAP.md) and [CHANGELOG.md](CHANGELOG.md) for current status and release gates.

A successful build does not replace device verification. Debug artifacts are not production-signed update packages.
