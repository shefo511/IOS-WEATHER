# Roadmap — iOS Weather

Deliver a reliable first APK before expanding the private app collection.

## Stage 0 — Repository foundation
- [x] Public repository and product documentation.
- [x] Confirm stable Application ID: `com.shefo511.iosweather`.
- [x] Native Kotlin/AndroidX Gradle project structure.
- [x] GitHub Actions debug build and unit-test workflow added.
- [ ] Verify CI build and tests; initial runs failed in Android SDK setup before Gradle ran, and workflow has been adjusted to use runner-provided SDK tools.
- [ ] Publish installable development artifact after CI succeeds.

## Stage 1 — First usable APK
- [x] Dark iOS-inspired Liquid Glass UI foundation.
- [x] Static Cairo weather disguise screen.
- [x] Search field as custom numeric keypad entry point.
- [x] First-launch PIN creation and confirmation.
- [x] Correct PIN opens private home; incorrect PIN gives search-like no-results response.
- [x] Modular private home shell.
- [x] Original abstract wallpaper presets and image import foundation.
- [x] Settings foundation and GitHub Releases version check.
- [ ] Wallpaper image preview and apply-to-home behavior.
- [ ] Improve responsive layout, accessibility, and visual polish.
- [ ] Add update download/install flow with Android package-install permission handling.
- [ ] Real-device verification of first run, relaunch, PIN success/failure, wallpaper import, and update check.
- [ ] Establish stable production signing key and signed release workflow.

## Stage 2 — Security and storage
- [x] PBKDF2 PIN verifier encrypted with Android Keystore AES-GCM key.
- [ ] PIN attempt throttling and lockout policy.
- [ ] Security review, recovery model, and threat-model documentation.
- [ ] Encrypted private storage abstraction before private files/media are introduced.
- [ ] Import/export pipeline and plaintext temporary-file review.

## Stage 3 — Browser (deferred)
- [ ] WebView browser shell with Google search.
- [ ] Tabs, navigation, and session persistence.
- [ ] Local insertion-ordered history and independent shortcuts.
- [ ] Permitted non-DRM downloads only; no DRM/access-control bypass.

## Stage 4 — Additional private apps (deferred)
- [ ] Photos, videos, files, favorites, trash/recovery, and other user-prioritized tools.

## Release gates
1. Successful CI build and tests.
2. Install and runtime verification on a real device or emulator.
3. Verify first-run and PIN success/failure paths.
4. Verify wallpaper import and update-check behavior.
5. Update PROJECT_STATE and CHANGELOG.
6. Use a stable production signing identity for user-facing releases.
