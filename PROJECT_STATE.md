# Project state (read this first)

## Decisions
- All UI is Apple Liquid Glass, dark only. Weather screen is static decoration, forever.
- Passcode: 4 digits, iOS lock-screen style, custom number pad only. No city-search keyboard.
- Vault home is iOS-like with only Settings (wallpaper, change passcode, updates).
- Wallpapers: original presets or user photo, applied inside the vault only.
- Browser: deferred.

## Release
- Bump versionCode/versionName, add `[release]` to the commit message.
- Signed with a permanent key from GitHub Secrets (ANDROID_*).

## Pending
- Verify 0.3.1 auto-lock on device (Home, recents, photo picker, update install).
- Real-device check on Galaxy A15; end-to-end in-app update test.
- Security review.
