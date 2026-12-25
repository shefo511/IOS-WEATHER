# iOS Weather

A native Android privacy-oriented app presented as a static Cairo weather interface, with a dark iOS-inspired Liquid Glass visual direction.

## Identity
- Application ID: `com.shefo511.iosweather` (permanent; do not change).
- Kotlin + AndroidX.
- Minimum Android version: Android 10 / API 29.
- Compile/target SDK: 35.
- Current version: 0.1.0 development.

## Current foundation
- Static Cairo weather screen.
- Search-field numeric keypad entry.
- First-run 4–8 digit PIN creation and confirmation.
- PIN verifier derived with PBKDF2-HMAC-SHA256 and encrypted using AES-GCM with an Android Keystore key.
- Private home shell, wallpaper presets/import, Settings, and GitHub Releases check foundation.
- GitHub Actions builds a debug APK and runs unit tests.

## Build
CI currently uses JDK 17, Gradle 8.9, and Android SDK 35:
```bash
gradle testDebugUnitTest
gradle assembleDebug
```

The Actions artifact is a development-only debug APK. It is not a production-signed update package. Production signing must be configured securely outside the public repository before publishing user-facing releases.

## Scope
Browser and other future internal apps are intentionally deferred. See [ROADMAP.md](ROADMAP.md), [PROJECT_STATE.md](PROJECT_STATE.md), and [CHANGELOG.md](CHANGELOG.md).

## Important security note
The app does not claim to be invisible or resistant to a compromised device. A short PIN has limited entropy. PIN throttling, encrypted private file storage, recovery, and production hardening remain future work.
