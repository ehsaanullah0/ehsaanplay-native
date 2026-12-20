# Ehsaanplay

A native Kotlin & Jetpack Compose movie and TV series watchlist tracker (`com.ehsaan.play`), customized from [PranshulGG/WatchMaster](https://github.com/PranshulGG/WatchMaster).

## Download

Download the latest signed universal compressed release APK from the **[Releases](https://github.com/ehsaanullah0/ehsaanplay-native/releases/latest)** section.

## What's New in v1.1.1

- **TMDB search fix**: Switched API endpoint to `api.tmdb.org` (avoiding ISP timeouts) and verified live search results return `HTTP 200 OK`.
- **In-app GitHub updater**: Added update check, auto-update toggle, and themed Material 3 install prompt directly from GitHub Releases.
- **Material 3 Changelog**: Updated the **What's New** page to use dynamic Material 3 colors and shapes.
- **Subtle animations & Reduce animations toggle**: Added smooth fade/slide animations with a toggle under **Settings → App looks**.

## Building from Source

1. Create `local.properties` in the project root with your Android SDK path and TMDB API key:
   ```properties
   sdk.dir=YOUR_ANDROID_SDK_PATH
   TMDB_API_KEY=YOUR_TMDB_API_KEY
   ```
2. Build the signed release APK:
   ```bash
   ./gradlew assembleRelease
   ```
   Output: `app/build/outputs/apk/release/app-release.apk`
