# Security Policy

## Supported Versions

| Version | Supported |
| :--- | :--- |
| `1.1.x` | Yes |
| `1.0.x` | No |

## Reporting a Security Issue

If you find a security problem in **GotNtfy**, please do **not** post it in a public GitHub issue right away.

Instead, report it privately using GitHub Security Advisories:
- **[Report a security issue privately](https://github.com/mskian/gotntfy/security/advisories/new)**

Please include:
- A short explanation of the problem
- Steps to reproduce it
- Your Android version and GotNtfy version

We will review your report as soon as possible and work on a fix before sharing details publicly.

---

## How GotNtfy Keeps Your Data Safe

- **Secure connections only:** GotNtfy only connects over `https://` with valid, trusted security certificates. Unencrypted `http://` links and automatic redirects are blocked so your tokens cannot leak to another address.
- **Encrypted storage on your device:** Your server credentials and saved notification history are encrypted using Android's built-in Keystore security system.
- **Safe plain-text messages:** Incoming titles and messages are cleaned into plain text, removing hidden web code, scripts, and tricky text characters before showing or saving them.
- **Strict limits:** Very large messages, old messages (older than 24 hours), and unexpected file data are ignored automatically to keep the app fast and safe.
- **No cloud backups:** Android cloud backup and device transfer are disabled so your private tokens and logs stay only on your phone.
- **Hidden credentials by default:** Your server URL, topics, and tokens stay masked on screen and automatically hide again 30 seconds after you reveal them.

## Things to Keep in Mind

- Your ntfy or Gotify server must have a valid, trusted HTTPS certificate (self-signed certificates are not accepted).
- Like any app, on-device protections cannot fully protect data if the phone itself is rooted or unlocked by someone else.
