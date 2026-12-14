# Changelog

All notable updates to **GotNtfy** are listed here.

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
