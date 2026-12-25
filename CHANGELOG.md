# Changelog

## 0.1.0-dev — 2026-12-25

### Added
- Confirmed permanent Android Application ID: `com.shefo511.iosweather`.
- Native Kotlin + AndroidX project foundation targeting Android API 35, with minSdk 29.
- Dark Cairo weather screen and custom numeric PIN keypad.
- First-run PIN creation/confirmation, PBKDF2-HMAC-SHA256 verifier, and Android Keystore AES-GCM protection.
- Separate private home, wallpaper, and settings screens.
- Original abstract wallpaper presets and system image import foundation.
- GitHub Releases version-check foundation.
- GitHub Actions workflow for unit tests, debug APK build, and artifact upload.

### Build status
- Initial CI attempts stopped before Gradle execution during Android SDK bootstrap. The default setup action requested the obsolete SDK package `tools`; the workflow now requests only `platform-tools` and explicitly installs API 35/build-tools 35.0.0.
- CI verification is pending. No successful APK build, device test, or GitHub Release is claimed.
- Debug APK is development-only and does not establish a stable production signing identity.
- In-app APK download/install, wallpaper preview/application, PIN throttling, and production release signing remain incomplete.
