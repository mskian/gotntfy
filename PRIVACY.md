# Privacy Policy

**Effective Date:** December 13, 2026
**App:** GotNtfy
**Website:** [https://github.com/mskian/gotntfy](https://github.com/mskian/gotntfy)

## Simple Summary

GotNtfy is built for privacy. It has **no ads**, **no trackers**, **no Firebase**, and **no developer server**. Your notifications stay between your phone and the server you choose.

## What We Do Not Collect

GotNtfy never collects, tracks, or shares:
- Your name, email, phone number, or account details
- Analytics, app usage stats, or crash reports
- Location, contacts, photos, or other apps on your phone
- Your server links, tokens, or notification messages

## Where Your Data Goes

GotNtfy only connects to the `https://` server address you enter in Settings (`ntfy` or `Gotify`).

- All connections are encrypted using HTTPS.
- Your access token or client token is sent only to your own server to sign in and read your messages.
- How your server handles messages depends on your own server's settings.

## What Is Saved on Your Phone

Everything GotNtfy saves stays strictly on your phone inside the app's private storage:

- **Server Settings:** Your server link, topics, and tokens are encrypted using Android's built-in security storage.
- **Notification History:** Up to your last 100 notifications are saved in encrypted form on your device so you can read them later.
- **App Preferences:** Your chosen theme (Light/Dark), auto-start choice, and recent message IDs (used to avoid showing the same alert twice).
- **No Cloud Backups:** Cloud backup and device transfer are turned off so your tokens and message history are not copied off your phone.

## Permissions We Ask For

- **Internet & Network Status:** Needed to connect to your server and reconnect automatically when Wi-Fi or mobile data changes.
- **Background Service:** Needed to keep listening for new alerts while the app is closed.
- **Notifications:** Needed to show incoming alerts and a small status notification while listening.
- **Start on Boot:** Used only if you turn on **Auto-start after reboot** in Settings.

## Removing Your Data

You can erase your data at any time:
- **Delete one alert:** Tap the delete icon on any notification in the **History** tab.
- **Delete all alerts:** Go to **Settings → Clear Notification Logs**.
- **Delete everything:** Go to **Settings → Clear App Data** (or uninstall the app) to erase all saved settings, tokens, and alerts.

## Questions

If you have any questions about privacy, please open an issue on GitHub: [https://github.com/mskian/gotntfy/issues](https://github.com/mskian/gotntfy/issues).
