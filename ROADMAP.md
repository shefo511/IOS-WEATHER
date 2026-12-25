# Roadmap — iOS Weather

This roadmap is staged deliberately: deliver a reliable first APK before expanding into a large collection of internal apps.

## Stage 0 — Repository and engineering foundation
- [x] Create public repository.
- [x] Record product decisions and handoff documentation.
- [ ] Choose and document stable Android application ID/package name.
- [ ] Add native Android project structure and Gradle wrapper.
- [ ] Add GitHub Actions debug build workflow.
- [ ] Verify a clean build and publish first installable development APK artifact.

## Stage 1 — First usable APK (MVP)
- [ ] Dark iOS-inspired Liquid Glass design system and app navigation foundation.
- [ ] Weather disguise screen with static Cairo presentation.
- [ ] First-launch numeric PIN creation and confirmation.
- [ ] Custom numeric keypad opened from the weather search field.
- [ ] Correct PIN opens private home; incorrect PIN follows ordinary search-like behavior without revealing the vault.
- [ ] Private home shell with a small number of useful, clearly labeled placeholders only where needed.
- [ ] Wallpaper library foundation, legally usable starter assets, and import-from-device flow.
- [ ] Settings screen foundation.
- [ ] Local version display and Check for Updates UI foundation.
- [ ] Add GitHub Actions release workflow and document release process.
- [ ] Verify install, first-run setup, relaunch, PIN success/failure paths, wallpaper selection/import, and update-check behavior.
- [ ] Publish a versioned APK release after signing strategy is safely established.

## Stage 2 — Security and storage foundation
- [ ] Secure PIN derivation, throttling, and lockout policy.
- [ ] Android Keystore-backed key protection.
- [ ] Encrypted private storage abstraction.
- [ ] Safe import/export pipeline and plaintext temporary-file review.
- [ ] Media indexing exclusion and permission review.
- [ ] Recovery and encrypted backup design before promising reinstall/device migration.

## Stage 3 — Browser
- [ ] WebView-based browser shell with Google search.
- [ ] Multi-tab management and navigation controls.
- [ ] Session/tab persistence.
- [ ] Local insertion-ordered history with explicit duplicate policy.
- [ ] Site thumbnails/favicon fallback.
- [ ] Independent editable/reorderable shortcuts.
- [ ] Download manager for permitted accessible content.
- [ ] Supported non-DRM direct/HLS/DASH download paths; no DRM or access-control bypass.
- [ ] Browser tests across Android 10–17 and representative sites.

## Stage 4 — Additional private apps
Add only after the user specifies and prioritizes them:
- [ ] Photos
- [ ] Videos / media player
- [ ] Files
- [ ] Favorites
- [ ] Trash / recovery
- [ ] Storage management
- [ ] Further user-requested apps

Each app should have its own documented scope, UI, storage behavior, permissions, and tests.

## Stage 5 — Reliability and release quality
- [ ] Accessibility and touch-target review.
- [ ] Performance/memory profiling on lower-end Android hardware.
- [ ] Crash reporting/log export policy with user consent.
- [ ] Update rollback/failure handling.
- [ ] Release signing and key backup procedure.
- [ ] Final compatibility matrix and release notes.

## Release gates

A stage is not complete merely because code was committed. Require:
1. Successful CI build.
2. Relevant automated/manual tests.
3. Install/upgrade verification on a real Android device or emulator.
4. Updated `PROJECT_STATE.md` and `CHANGELOG.md`.
5. A GitHub Release for user-facing APK milestones, with the same package ID and signing identity for upgrades.
