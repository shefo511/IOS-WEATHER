# Project State — iOS Weather

Last updated: 2026-12-25

## Identity
- Repository: https://github.com/shefo511/IOS-WEATHER
- Application ID: `com.shefo511.iosweather` (permanent).
- Kotlin + AndroidX; min Android 10 / API 29; compile/target SDK 35.
- Current milestone: visual redesign and fixed four-digit automatic PIN flow.

## Product decisions
- Static Cairo weather disguise; no live weather API.
- Dark iOS-style weather surface with translucent glass cards, animated sun/cloud/rain backdrop, and a custom numeric keypad.
- Exactly 4 PIN digits. First entry transitions automatically to confirmation; second matching entry saves automatically. No Enter/Apply key.
- Correct PIN opens Private Space; incorrect PIN remains a search-like no-results interaction.
- Cloud-themed launcher icon.
- Browser and additional private apps remain deferred.
- Original artwork only; no bundled Apple-owned wallpapers.

## Implemented foundation
- Native Kotlin Android app; Application ID fixed.
- PBKDF2-HMAC-SHA256 PIN verifier protected with Android Keystore AES-GCM.
- Private home, wallpaper, and settings foundations.
- GitHub Actions unit tests + debug APK build + artifact upload.

## Current visual redesign commit
- Reworked Cairo weather screen with animated sky, moving clouds, sun glow and rain streaks.
- Replaced plain cards with translucent layered glass styling and fine highlights.
- Redesigned compact iOS-inspired keypad: 4 digits only, 3x4 layout, all keys visible, automatic create/confirm/verify, no confirmation button.
- Added cloud launcher vector icon.
- Device rendering, animation smoothness, and small-screen fit still require real-device verification.

## Latest CI result
- Redesign commit `297002857a5f4d8fb5abef3b2a9dfa1795dbe4f9` failed Kotlin compilation in `GlassUi.kt` and `WeatherActivity.kt`; both compiler errors are being corrected in the next commit. No APK was produced for this redesign.

## Outstanding
- Validate build and tests after redesign.
- Install and inspect on user's Galaxy A15; no device test claimed yet.
- Refine blur/material response based on device; current glass treatment is layered translucent UI, not a guaranteed system backdrop blur on every Android version.
- PIN rate limiting, wallpaper preview/apply, robust in-app APK update, production signing key and signed release.
- Keep debug artifacts separate from production releases.

## Handoff
1. Read this file, ROADMAP.md, CHANGELOG.md and README.md before changes.
2. Inspect source and latest Actions run before modifying.
3. Verify CI and runtime before claiming success.
4. Update docs for every milestone.
5. Never change Application ID or production signing identity after release.
