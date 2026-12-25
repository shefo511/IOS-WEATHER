# Changelog

## 0.1.0-dev — 2026-12-25

### Added
- Confirmed permanent Android Application ID: `com.shefo511.iosweather`.
- Native Kotlin + AndroidX project foundation targeting Android API 35, with minSdk 29.
- Dark Cairo weather screen and custom numeric PIN keypad.
- First-run PIN creation and confirmation, PBKDF2-HMAC-SHA256 verifier, and Android Keystore AES-GCM protection.
- Separate private home, wallpaper, and settings screens.
- Original abstract wallpaper presets and system image import foundation.
- GitHub Releases version-check foundation.
- GitHub Actions workflow for unit tests, debug APK build, and artifact upload.

### Not yet verified / limitations
- CI result is pending; no successful build is claimed yet.
- No real-device install or runtime test has been completed.
- Debug APK is a development artifact and does not establish a stable production signing identity.
- In-app APK download/install, wallpaper preview/application, PIN throttling, and production release signing remain incomplete.
