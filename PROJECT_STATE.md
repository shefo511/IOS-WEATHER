# Project State — iOS Weather

Last updated: 2026-12-25

## 1. Project identity
- Repository: https://github.com/shefo511/IOS-WEATHER (public, default branch `main`).
- App name: **iOS Weather**.
- Confirmed Android Application ID: **com.shefo511.iosweather** (fixed; do not change).
- Native Android implementation: Kotlin + AndroidX, modular Activity/feature structure.
- Minimum SDK: Android 10 / API 29. Compile/target SDK: 35 (Android 15); newer Android releases rely on platform compatibility and require follow-up device testing.
- Current milestone: initial Android source foundation committed; CI workflow is being stabilized.
- No production APK release or production signing identity has been established.

## 2. Product and UX decisions
- Public-facing app is a static Cairo weather interface. No live weather API is used.
- Search field opens a custom numeric keypad. First launch requests PIN creation and confirmation.
- PIN length: 4–8 digits. Correct PIN opens Private Space; incorrect PIN displays a normal-looking no-results search response.
- One PIN; no guest/decoy profiles. Weather controls must not open the private area.
- Dark-only iOS-inspired Liquid Glass styling. No light mode.
- Private home is a modular shell; Browser and future apps are not part of this first implementation.
- Wallpapers use original abstract color presets and user-selected images; no Apple-owned wallpaper collection is bundled.
- Settings includes app version and GitHub Releases check. Current update foundation opens the release page; in-app APK download/install is not implemented yet.

## 3. Current implementation
- [x] Application ID set to `com.shefo511.iosweather`.
- [x] Android native Gradle project, Kotlin, AndroidX, Material Components, minSdk 29.
- [x] Weather screen with static Cairo presentation and search entry.
- [x] Custom numeric keypad and first-run PIN setup/confirmation.
- [x] PIN verifier uses PBKDF2-HMAC-SHA256 with per-install random salt; verifier encrypted with AES-GCM using an Android Keystore key. PIN is not stored as plaintext.
- [x] Correct PIN opens separate PrivateHomeActivity; incorrect PIN follows a search/no-results response.
- [x] Separate wallpaper, settings, private-home, and security source packages.
- [x] Original abstract wallpaper presets and system image-picker import foundation.
- [x] GitHub latest-release check foundation.
- [x] GitHub Actions workflow added for tests, debug APK build, and artifact upload.
- [ ] CI build and tests verified. Initial CI attempts stopped before Gradle: the Android setup action requested the obsolete SDK package `tools`, and a manual SDK bootstrap attempt did not complete. Workflow now configures the Android setup action to install only `platform-tools`; verification is pending.
- [ ] Real-device install, UI, PIN success/failure, wallpaper import, and update behavior verified.
- [ ] Production signing key custody and signed release workflow.
- [ ] Update client direct APK download, install-permission handling, progress, and release notes.
- [ ] Wallpaper preview and applying selected image as private-home background.
- [ ] PIN attempt throttling/lockout and security review.

## 4. Security limitations
- Android Keystore protects the AES key; the app does not claim invisibility or protection against a compromised/rooted device.
- PIN is a short, user-chosen secret. PBKDF2 and Keystore encryption mitigate offline extraction, but do not make a weak PIN strong.
- Attempt throttling/lockout is not yet implemented.
- Android backup is disabled. Reinstall/device migration and key recovery are not supported.
- Private file encryption is not yet implemented because the first milestone does not yet store private files.

## 5. Architecture
```
app/
  src/main/java/com/shefo511/iosweather/
    security/PinVault.kt
    ui/GlassUi.kt
    ui/WeatherActivity.kt
    ui/PrivateHomeActivity.kt
    ui/WallpapersActivity.kt
    ui/SettingsActivity.kt
```
Features have separate Activities and reusable UI/security classes. Keep future tools in separate feature packages/modules; do not combine everything into WeatherActivity.

## 6. Build and release
- CI uses JDK 17, Gradle 8.9, and Android SDK 35.
- Debug APK artifact is for development/testing only. CI-generated debug signing is not a stable production signing identity and must not be used as the update channel.
- Never commit keystores, signing passwords, tokens, or private user data.
- Production release must use a stable signing key stored outside the repository (for example GitHub Actions Secrets). Preserve both Application ID and signing identity after distribution.
- A successful compilation alone is not release completion; require install/runtime and flow verification.

## 7. Future stages (not implemented)
- Browser (WebView), media, files, downloads, and additional private apps remain deferred until explicitly prioritized.
- See `ROADMAP.md`.

## 8. Handoff rules
1. Read this file, ROADMAP, CHANGELOG, and README before work.
2. Inspect repository, latest Actions run, and Releases before changes.
3. Do not claim build/test/device verification without actual evidence.
4. Update project documentation with every milestone.
5. Never change Application ID or production signing identity after release without a migration plan.
