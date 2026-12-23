# GlassOS Launcher

Lightweight, ad-free, 100% offline Android Home Screen Launcher designed with a bright **Light Apple Liquid Glass** aesthetic for the **Vivo V23e** (Android 14 / Funtouch OS 14).

- **Package Name:** `com.glassos.launcher`
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 34 (Android 14 / Funtouch OS 14)
- **Permissions:** `QUERY_ALL_PACKAGES`, optional `CAMERA` (flashlight torch), optional `WRITE_SETTINGS` (brightness). **Zero `INTERNET` permission, zero ads, zero Firebase.**

## Build the APK

### Option A — Android Studio
1. Extract this folder and open it in **Android Studio Ladybug (2024.2+)**.
2. Wait for Gradle Sync to finish.
3. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Copy `app/build/outputs/apk/debug/app-debug.apk` to your Vivo V23e and install.

### Option B — GitHub Actions (No Local Install)
1. Push this folder to a GitHub repository.
2. Open the **Actions** tab and run **Build GlassOS Launcher APK**.
3. Download `GlassOSLauncher-APK` from the finished workflow artifacts.

## Vivo V23e (Funtouch OS 14) Setup
1. Open **Settings → Apps → Default apps → Home app**.
2. Select **GlassOS Launcher**.
3. For smooth background persistence on Funtouch OS 14, open **Settings → Battery → Background power consumption management → GlassOS Launcher → Don't restrict**.
