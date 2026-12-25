# Roadmap — iOS Weather

## Stage 0 — Foundation
- [x] Native Kotlin Android project and fixed Application ID.
- [x] CI unit tests, debug APK build and artifact upload.

## Stage 1 — First usable APK
- [x] Cairo weather disguise.
- [x] Four-digit automatic PIN setup, confirmation and unlock flow (redesign implementation; CI/device verification pending).
- [x] Animated weather scene and glass-style UI foundation (device visual verification pending).
- [x] Cloud launcher icon.
- [ ] Real-device fit, animation, keypad and PIN-flow verification.
- [ ] Wallpaper preview and apply.
- [ ] Complete update download/install flow.
- [ ] Stable production signing and signed release.

## Stage 2 — Security
- [x] PBKDF2 PIN verifier protected with Android Keystore AES-GCM.
- [ ] PIN attempt throttling and lockout.
- [ ] Security review and encrypted private storage.

## Stage 3 — Browser (deferred)
- [ ] Browser shell, tabs, history and shortcuts.

## Stage 4 — Additional private apps (deferred)
- [ ] User-prioritized photos, videos, files and other tools.

## Release gates
1. Successful CI build/tests.
2. Device or emulator installation and runtime verification.
3. Verify PIN create/confirm/success/failure paths and keypad fit.
4. Update docs and use stable production signing for public releases.
