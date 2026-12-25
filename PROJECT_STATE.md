# Project state (read this first)

## Decisions
- All UI is Apple Liquid Glass, dark only. Weather screen is static decoration, forever.
- Passcode: 4 digits, iOS lock-screen style, custom number pad only. No city-search keyboard.
- Vault home is iOS-like with only Settings (wallpaper, change passcode, updates).
- Wallpapers: original presets or user photo, applied inside the vault only.
- Browser: ACTIVE (full spec from user). 0.4.0 released early at user request.
- Storage: hidden /.iosweather in shared storage (.nomedia), survives uninstall; media not encrypted, only extension changed; index/history scrambled.
- Done: engine, address bar, tabs + restore, bookmarks, history, search history, engine choice.
- Done in 0.5.0: downloads, direct video, fullscreen, start page, previews, UI pass (needs device feedback).
- Todo: private tabs, browser settings, tab previews, bookmark folders/rename, multi-delete, suggestions, site permissions, file upload, offline/SSL error page, Safari glass polish.
- Later: Photos (import), Camera, same folder, keep media order.

## Release
- Bump versionCode/versionName, add `[release]` to the commit message.
- Signed with a permanent key from GitHub Secrets (ANDROID_*).

## Pending
- Verify 0.3.1 auto-lock on device (Home, recents, photo picker, update install).
- Real-device check on Galaxy A15; end-to-end in-app update test.
- Security review.
