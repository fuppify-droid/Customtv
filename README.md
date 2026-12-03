# LiquidGlassTV — Android TV launcher starter

This is a clean Android project configured for the user's HiDPT SmartTV235X profile.

## Target device profile
- Android 9 Pie (API 28)
- HiSilicon Hi3751, ARM Cortex-A53, 32-bit Android mode
- 512 MB RAM
- 1080p TV output

## Build on a phone with GitHub Actions
1. Create a new GitHub repository named `LiquidGlassTV`.
2. Extract this ZIP on your phone.
3. Upload **all files and folders inside** this extracted project to the repository root. Keep the `.github/workflows/build.yml` path intact.
4. Open the repository's **Actions** tab.
5. Select **Build LiquidGlassTV APK** and press **Run workflow** (or wait for the push-triggered build).
6. Open the completed green workflow run, scroll to **Artifacts**, and download `LiquidGlassTV-debug-APK`.
7. Extract the downloaded artifact ZIP; install `app-debug.apk` on the TV.
8. Press Home on the TV and select LiquidGlassTV as the Home app.

## Build configuration
- Android Gradle Plugin 7.4.2
- Gradle 7.6.4
- Java 17 on GitHub Actions
- Compile SDK 28; target SDK 28; min SDK 21
- No native libraries or third-party dependencies; the APK is not restricted to a single CPU ABI.

## Implemented in this starter
- Android HOME / DEFAULT / LEANBACK launcher intent filters
- Landscape immersive interface
- Horizontally scrolling installed-app row
- Weather shortcut placeholder
- Control Center entries for Android Wi-Fi, Bluetooth and system settings
- Balanced Liquid Glass saved as the default performance-mode preference
- Links to Openverse and Wikimedia Commons wallpaper libraries

## Important limitations
This is a **build-ready starter project**, not a completed implementation of every requested feature. The wallpaper entries open the source websites; automatic 4K wallpaper search/download/sync is not implemented. Weather is a placeholder. The recent-app control currently opens Android Usage Access settings; it does not display or force-close background tasks. Android 9 restricts ordinary third-party apps from killing other apps, and TV input / ambient mode support depends on the TV manufacturer's firmware. Liquid Glass styling is a lightweight visual approximation suitable for a 512 MB TV, not Apple's proprietary interface or effects.

The build workflow is deliberately singular: there is no second Java 8 workflow to conflict with the Java 17 Android SDK setup.
