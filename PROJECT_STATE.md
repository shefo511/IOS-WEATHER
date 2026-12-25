# Project State — iOS Weather

Last updated: 2026-12-25

## 1. Project identity

- GitHub repository: https://github.com/shefo511/IOS-WEATHER
- Android application name: **iOS Weather**
- Product concept: a private vault presented as a weather application.
- Repository is owned by `shefo511`.
- Default branch: `main`.
- Repository visibility: Public.
- Current state: documentation initialized; repository was previously empty. No app source code, CI workflow, or APK exists yet.

## 2. Product goal

Create an Android application whose ordinary visible interface is a convincing, static weather app. A private area is opened by entering the correct numeric PIN into the weather screen's search field. Build the first APK with the foundational experience, then add internal apps and advanced features incrementally.

This is a privacy-oriented product. Do not add misleading claims about security; implement actual secure storage and document limitations.

## 3. Confirmed UX decisions

### Disguise / entry flow
- The app's public-facing identity is **iOS Weather**, not Vault.
- Initial setup: user creates a numeric PIN and confirms it.
- On normal launches after setup, show the weather screen.
- The weather screen is a static Cairo weather-style interface; no weather API or live weather network request is required.
- The top search field is the PIN entry point. It is not a separate password prompt.
- Tapping the search field opens a custom numeric keypad styled after recent iOS.
- Correct PIN opens the private home screen.
- Incorrect PIN behaves like an ordinary city search; do not reveal that a vault exists.
- One PIN for the whole app. No guest, decoy, or multiple vault profiles.
- Weather UI elements other than the search field should not accidentally reveal or open the private area.

### Private area / design
- Private home should resemble an iPhone home screen, but include useful internal tools only.
- Each internal tool should have its own screen and modular implementation.
- Visual direction: dark-only, iOS-inspired Liquid Glass throughout; translucent/frosted surfaces, blur, restrained reflections, rounded corners, depth, and smooth spring-like transitions.
- Do not implement a light mode.
- Avoid decorative iOS imitation that has no useful function.
- Target Android 10 through Android 17.
- Performance and compatibility matter; avoid unnecessary heavyweight effects.

### Wallpapers
- Include a built-in wallpaper library inspired by iPhone wallpapers, using assets that are legally usable or properly licensed. Do not bundle copyrighted Apple wallpaper collections without permission.
- Let the user import a wallpaper from their own device.
- Include preview and apply flows.
- Design wallpaper storage so more wallpaper packs can be added later.
- Wallpaper selection should affect the private home screen/background as appropriate.

### Updates
- Include a **Check for Updates** option from the first practical release.
- Use GitHub Releases as the update source.
- Show current version and available version, release notes, download progress, and clear install action.
- Android may require user confirmation and permission to install APKs from this source; explain and handle that flow.
- Do not require users to uninstall the existing app for normal updates.
- Preserve app data during updates.
- Keep the same application ID/package name and signing identity across releases. Losing/changing the signing key will prevent in-place updates.
- Never commit signing keystore files or passwords to the public repository. Use GitHub Actions Secrets or another secure signing setup. For an early debug APK, clearly label it as non-production and do not treat it as the long-term update channel.

## 4. Browser feature — planned, not implemented

The first planned internal app after the foundational APK is Browser. Confirmed requirements:
- Real browser based on Android System WebView (Chromium-based), with Google as the search engine.
- Do not describe WebView as the full Chrome browser.
- Multiple tabs.
- Back, forward, reload.
- Persist tabs/session sufficiently to restore the last session after force close/relaunch, subject to Android and site limitations.
- Save entered URLs/searches when Enter is pressed.
- Locally managed history list; no Google suggestions or third-party history suggestion service.
- No autocomplete or live matching suggestions under the address field. Keep input behavior static.
- History ordering is insertion order: adding a new history item appends it; opening an existing item does not reorder it. Deleting an item removes it and naturally closes the gap.
- Duplicate-entry behavior has not yet been decided; ask before implementing if it affects the design.
- Each history item should have a small site/video thumbnail where obtainable; fallback to favicon. Cache locally. Metadata fetching should be limited to pages the user visits and must not upload browsing history to third parties.
- Shortcuts on the browser start/new-tab page, separate from history: add custom name + URL, icon/thumbnail, edit, delete, manual ordering.
- Clearing history must not delete shortcuts.
- Download manager with queue, progress, pause/resume/retry where supported, and encrypted-vault destination.
- Video downloads should support accessible, non-DRM direct media and supported HLS/DASH streams where permitted. Never bypass DRM, paywalls, authentication controls, or site access restrictions. Do not promise every website or protected video can be downloaded.
- Browser history, shortcuts, and metadata should be stored locally within the app's protected data model.

## 5. Video playback / downloading constraints

- Support ordinary direct media formats where accessible.
- HLS/DASH downloads may be supported when the stream is not DRM-protected and the user is authorized to download it.
- DRM-protected content may be played through its authorized playback/licensing path where supported, but DRM must not be stripped, bypassed, or decrypted to create an unauthorized download.
- Authenticated downloads are only acceptable where the site's permissions and access rules allow them.
- Use temporary files carefully and avoid leaving plaintext copies outside the protected storage area.

## 6. Security requirements

These are requirements for implementation, not claims that the current repository already satisfies them:
- Never store the PIN as plaintext.
- Use a memory-hard/appropriately salted password derivation scheme for PIN verification, with throttling and secure handling of attempts. A short PIN has a limited search space; mitigate online/offline guessing risks and communicate the limitations.
- Use Android Keystore to protect encryption key material.
- Encrypt private files at rest using a vetted authenticated encryption design (for example AES-GCM with unique nonces); do not invent cryptography.
- Keep private media out of public MediaStore/Gallery indexing.
- Avoid plaintext temporary files and clean up safely after failures.
- Plan recovery/backup carefully: encrypted backups must have a documented key-recovery model; do not silently make data unrecoverable after reinstall or device change.
- Apply least privilege; request permissions only when a feature needs them.
- Do not claim the app is invisible or impossible to discover. Package/app labels, installed-app lists, permissions, storage use, and Android settings can expose it.

## 7. Architecture guidance

- Prefer native Android development (Kotlin + AndroidX) unless the implementing agent identifies a concrete reason to choose otherwise and documents it.
- Keep modules/features separated: disguise/entry, private home, security/key management, wallpapers, settings, browser, media/files, downloads, update client.
- Establish stable interfaces and persistent data models early, but do not over-engineer the first APK.
- Keep package/application ID stable once the first installable build is distributed.
- Set min SDK to Android 10 (API 29) and target a currently supported SDK after checking the available Android build environment.
- Use GitHub Actions for reproducible builds and attach APK artifacts to GitHub Releases.
- Verify builds and tests before calling a milestone complete.

## 8. Not yet decided

Do not invent answers; ask the user when a decision becomes necessary:
- Exact package/application ID.
- Final app icon and weather-screen visual details.
- Exact first-release feature scope beyond PIN setup, weather disguise, private home shell, wallpaper support, and update-check foundation.
- Wallpaper pack selection and sourcing.
- Whether duplicate history entries are retained or deduplicated.
- Detailed backup/restore and recovery UX.
- Final names and order of future internal apps.
- Production signing-key custody and release process.

## 9. Handoff rules for future chats

1. Read this file, `ROADMAP.md`, and `CHANGELOG.md` before proposing or changing implementation.
2. Inspect the current repository and latest GitHub Actions run/release before coding.
3. Treat the repository as the source of truth; update these docs whenever decisions or implementation status change.
4. Do not claim code, build, tests, release, or installation succeeded unless verified from actual tool output.
5. Build the smallest reliable first APK, then add features incrementally.
6. Do not ask the user to repeat decisions already recorded here.
7. Never change application ID or release signing identity after distributing an APK without an explicit migration plan.
8. Do not commit secrets, keystores, passwords, tokens, or private user data.
