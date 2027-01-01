# TEXT VIRUS: ANOMALY

A landscape, first-person 3D hallway anomaly game prototype packaged as an Android WebView app.

## Build an APK
Open **Actions** → **Build Android APK** → **Run workflow**. After a successful run, download the `text-virus-anomaly-debug-apk` artifact. The repository contains source code, not a prebuilt APK. The game loads Three.js from a CDN and needs internet access when running.

## Local build
Requires JDK 17, Android SDK platform 35, build-tools 35.0.0 and Gradle 8.9. Run `gradle assembleDebug`; the APK is created at `app/build/outputs/apk/debug/app-debug.apk`.


## New mobile web apps

Two separate mobile-friendly browser games are included:

- **Pixel Tap: Night Shift** — [open source app](apps/pixel-tap-night-shift/index.html). Includes a clicker, upgrades, simple generated music and a hidden microphone-based horror mini-game. Microphone access requires HTTPS and permission; audio is analysed locally and is not recorded.
- **ChatGPT But Horror** — [open source app](apps/chatgpt-but-horror/index.html). A fictional creepy chat story with secrets and multiple story beats. It is not connected to the real ChatGPT service.

These are HTML browser apps, not separate APKs yet. Open them through a secure HTTPS web host to use the microphone feature in Pixel Tap.
