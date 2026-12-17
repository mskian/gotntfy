# Changelog

All notable updates to **GotNtfy** are listed here.

## [1.2.0] - 2026-12-17

### Updated
- Upgraded OkHttp from 4.12.0 to 5.5.1.
- Upgraded OkHttp SSE from 4.12.0 to 5.5.1.
- Updated Android compileSdk from 36 to 37.
- Updated versionCode to 3 and versionName to 1.2.0.

### Security
- Disabled legacy APK Signature Scheme v1.
- Retained APK Signature Scheme v2 and v3.

### Improved
- Updated HTTP response body handling for OkHttp 5 compatibility.
- Removed redundant nullable response body checks.
- Updated GitHub Actions SDK configuration.

### Fixed
- Fixed Android SDK Platform 37.0 installation in GitHub Actions.
- Corrected compileSdk validation in CI workflows.
- Updated release APK signature verification for disabled V1 signing.

### Compatibility
- Maintained minimum Android 13 (API 33) support.
- Retained targetSdk 36.

## [1.1.0] - 2026-12-14

### Added
- Multiple App ID filter support for **Gotify** using comma-separated App IDs (for example: `1,2,5`, up to 50 unique App IDs).
- Live input validation for Gotify App ID lists, catching empty commas, invalid characters, zero/negative numbers, duplicates, and oversized lists before saving.
- Updated Gotify offline catch-up so missed messages are properly fetched and filtered across multiple selected App IDs when reconnecting.
- Shows the number of active filtered apps in the live Gotify connection status when multiple App IDs are selected.

### Improved
- Updated the Gotify App ID input field to support commas smoothly on Android keyboards and added clear helper guidance.
- Tightened save validation so malformed comma lists are flagged right away instead of being silently ignored.

## [1.0.0] - 2026-12-13

### Added
- First release of **GotNtfy** for Android 13 to Android 16.
- Direct **ntfy** support with your choice of **WSS** or **SSE** connections, single or multiple comma-separated topics, and optional access token.
- Direct **Gotify** support covering all apps (or one chosen App ID) plus automatic catch-up for messages missed while offline.
- Separate saved profiles for ntfy and Gotify so switching between them keeps your saved tokens and links intact.
- **History** page that keeps your latest 100 alerts locked safely on your phone, with 10 items per page, previous/next arrows, full message view, copy button, and single-message delete with confirmation.
- Built-in checks in **Settings** for notification permission and battery settings, with quick shortcuts to adjust them.
- Optional **Auto-start after reboot** toggle in Settings.
- **Clear Notification Logs** and **Clear App Data** options in Settings with warning popups before deleting anything.
- System, Light, Dark, and wallpaper-matching color themes.

### Safety & Privacy
- Allows secure `https://` connections only and blocks unencrypted `http://` links.
- Protects saved server details and notification history using Android's built-in encryption.
- Cleans incoming messages into safe plain text before displaying or saving them.
- Turns off automatic cloud backups so your credentials and history stay only on your device.
