# Changelog

## 0.7.0
- New weather screen; full-screen search with iOS glass keyboard. After setup the passcode is typed in the search bar (4 digits).
- Smoother blur, theme on all screens (custom photo stays inside the vault), animations.
- Built-in ad blocker, blocks ad redirects, retry sheet on page errors.

## 0.6.0
- Tab grid with previews; history pages with Clear all.
- Better video detection, size and frame per item, small ad files hidden, unencrypted HLS.
- Thumbnails in Downloads.

## 0.5.0
- iOS-style icons, app tiles, action sheets, cleaner cards.
- Downloads (background, pause/resume, progress), direct video download, player and fullscreen with rotate.
- Start page: shortcuts, bookmarks, saved links in fixed order, previews.
- Update download runs in background with MB and percent.

## 0.4.0
- Private browser (first stage): tabs, session restore, bookmarks, history, search history, engine choice.
- Data kept in a hidden storage folder. Downloads and private tabs not included yet.

## 0.3.1
- Vault locks again when the app leaves the screen or is restarted by Android.

## 0.3.0
- Liquid Glass vault: new home, Settings, wallpapers (6 presets + own photo, now actually applied).
- iOS-style passcode screen; change passcode (requires old one).

## 0.2.0
- Signed release APK with a permanent key.
- In-app update download with SHA-256 and signer checks.
- PIN lockout; unlock input no longer shows passcode UI; no keypad on first launch.

## 0.1.1-dev — 2026-12-25

### Visual and interaction redesign
- Added animated sky background with sun glow, drifting clouds and rain.
- Replaced flat panels with translucent layered glass cards and custom glass keypad keys.
- PIN is now exactly four digits. Setup and confirmation advance automatically; no Enter/Apply key.
- Added cloud launcher icon.
- Added compact keypad rows and responsive scrollable weather content.

### Verification
- CI build and tests must pass for this commit.
- Real-device visual and interaction verification remains pending.
- Debug APK remains development-only; no production signing identity or public release is established.

### CI correction
- First redesign CI run exposed two Kotlin compile errors; fixes are being committed and require a fresh successful CI run before distributing an APK.

## 0.1.0-dev
- Initial native Android app, Cairo weather screen, PIN vault, private home, wallpaper/settings foundations and CI.
