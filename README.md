# GotNtfy

[![Build & Test](https://github.com/mskian/gotntfy/actions/workflows/ci.yml/badge.svg)](https://github.com/mskian/gotntfy/actions/workflows/ci.yml)
[![Platform](https://img.shields.io/badge/Android-13%20to%2016-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)

**GotNtfy** is a simple, private Android app for receiving push notifications from your own **[ntfy](https://ntfy.sh/)** or **[Gotify](https://gotify.net/)** server. It works directly with your server—no Firebase, no ads, and no tracking.

- **Version:** `1.2.0`
- **Supported Android Versions:** Android 13 to Android 16
- **GitHub:** [https://github.com/mskian/gotntfy](https://github.com/mskian/gotntfy)

---

## What Is GotNtfy?

Many notification apps rely on Google's push servers or pack in lots of extra features you may never use. GotNtfy keeps things simple and focused on one job: **receiving your personal alerts safely and cleanly**.

- **Direct connection:** Talks straight to your own `ntfy` or `Gotify` server without any middleman.
- **Clean alerts only:** Shows just the notification title and message as plain text—no cluttered buttons, hidden links, or unsafe formatting.
- **Private on your phone:** Locks your server details and saved notification history safely on your device.

---

## Features

- **Works with both ntfy and Gotify:** Save details for both services and switch between them anytime without typing your tokens again.
- **Two connection options for ntfy:**
  - **WSS (Recommended):** Uses less battery and keeps the connection steady.
  - **SSE:** A good backup choice if your network or server setup blocks regular live connections.
- **Single or multiple ntfy topics:** Listen to one topic (like `my-alerts`) or several topics separated by commas (like `alerts,backups,server`). Access tokens are optional.
- **Gotify support with catch-up:** Receives alerts from all your Gotify apps—or filter by one or multiple comma-separated App IDs (like `1,2,5`)—and automatically checks for missed messages when your phone comes back online.
- **Notification history:** Keeps your latest **100 notifications** on your phone, split into easy pages of 10. Tap any message to read the full text, copy it, or delete it.
- **Helpful setup checks:** Shows right in Settings if notifications are allowed and whether battery saving might interrupt the app, with quick buttons to fix them.
- **Optional auto-start after restart:** Turn this on in Settings if you want GotNtfy to start listening again automatically after your phone reboots.
- **Clean modern look:** Supports System, Light, Dark, and wallpaper-matching colors.
- **Easy cleanup:** Clear only your notification history or reset all app data anytime with a confirmation prompt.

---

## How to Use

### 1. Add Your Server

Open **Settings → Connection** (if the listener is running, stop it from **Home** first):

**For ntfy:**
1. Pick **ntfy**.
2. Choose **WSS (Best)** (or **SSE** if your network needs it).
3. Enter your server address starting with `https://` (for example: `https://ntfy.example.com`).
4. Enter one topic name (`my-alerts`) or multiple topics separated by commas (`alerts,backups`).
5. Add an access token only if your ntfy topic requires one.
6. Tap **Validate & save**.

**For Gotify:**
1. Pick **gotify**.
2. Enter your server address starting with `https://` (for example: `https://gotify.example.com`).
3. Leave **App ID filter** empty to get messages from all apps, or enter one App ID number.
4. Enter your Gotify client token.
5. Tap **Validate & save**.

### 2. Turn On Permissions for Reliable Alerts

1. In **Settings → Notifications**, tap **Allow notifications** so alerts can show up on your phone.
2. In **Settings → Battery & Boot**, tap **Open battery settings** and set battery usage to **Unrestricted**. This stops Android from pausing the connection while your screen is off.
3. Turn on **Auto-start after reboot** if you want the app to reconnect automatically after your phone restarts.

### 3. Start Receiving Alerts

1. Open **Home** and tap **Start service**.
2. Send a test alert from your server or computer:
   ```bash
   # Test ntfy
   curl -H "Title: Hello" -d "GotNtfy is working!" https://ntfy.example.com/my-alerts

   # Test Gotify
   curl "https://gotify.example.com/message?token=YOUR_APP_TOKEN"      -F "title=Hello"      -F "message=GotNtfy is working!"
   ```
3. Check the **History** tab to view, copy, or delete past alerts.

---

## Building from Source

If you want to build the app yourself, you will need **Java 21**, **Gradle 9.6.0**, and the **Android SDK (Android 16)**.

```bash
git clone https://github.com/mskian/gotntfy.git
cd gotntfy
gradle --no-daemon :app:compileDebugSources :app:compileReleaseSources :app:testDebugUnitTest :app:lintDebug
```

To build a release APK locally:

```bash
gradle --no-daemon :app:assembleRelease
```

---

## Privacy & Security

- **No tracking or ads:** GotNtfy does not collect personal information, usage stats, or crash logs.
- **Secure connections only:** Only `https://` servers are allowed—unencrypted `http://` links are blocked.
- **Locked local storage:** Your server URLs, tokens, and saved alerts are locked using Android's built-in encryption and are never backed up to the cloud.

Read more in [PRIVACY.md](PRIVACY.md) and [SECURITY.md](SECURITY.md).

---

## Changelog

See [CHANGELOG.md](CHANGELOG.md) for what is new in each version.

---

## Credits

- **Created by:** [Santhosh Kumar (`mskian`)](https://github.com/mskian)
- **[ntfy](https://ntfy.sh/)** — Open-source push notification server
- **[Gotify](https://gotify.net/)** — Open-source self-hosted notification server
- **[OkHttp](https://github.com/lysine-dev/okhttp)** — Reliable networking library for Android
- **[Jetpack Compose](https://developer.android.com/jetpack/compose)** — Modern Android interface toolkit

---

## License

GotNtfy is free and open-source software licensed under the **GNU General Public License v3.0 (GPL-3.0)**. See [LICENSE](LICENSE) for details.
