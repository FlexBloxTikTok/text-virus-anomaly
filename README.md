# TEXT VIRUS: ANOMALY

A landscape, first-person 3D hallway anomaly game prototype packaged as an Android WebView app.

## Build an APK
Open **Actions** → **Build Android APK** → **Run workflow**. After a successful run, download the `text-virus-anomaly-debug-apk` artifact. The repository contains source code, not a prebuilt APK. The game loads Three.js from a CDN and needs internet access when running.

## Local build
Requires JDK 17, Android SDK platform 35, build-tools 35.0.0 and Gradle 8.9. Run `gradle assembleDebug`; the APK is created at `app/build/outputs/apk/debug/app-debug.apk`.
