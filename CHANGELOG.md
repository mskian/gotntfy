# Changelog

All notable updates to **GotNtfy** are listed here.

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
