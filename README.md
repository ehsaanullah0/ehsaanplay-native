# Ehsaanplay

A native Kotlin & Jetpack Compose movie and TV series watchlist tracker (`com.ehsaan.play`), customized from [PranshulGG/WatchMaster](https://github.com/PranshulGG/WatchMaster).

## Download

Download the latest signed universal compressed release APK from the **[Releases](https://github.com/ehsaanullah0/ehsaanplay-native/releases/latest)** section.

## What's New in v1.9.0

- **AMOLED black mode**: Toggle pure black surfaces in dark mode from Settings.
- **Custom API keys**: Optional TMDB API key and OMDb (fallback) API key input boxes in Settings.
- **Episodes & Seasons grid**: Replaced the carousel with a clean 2-column episode grid showing episode numbers, season/episode counts, checkmarks, and a **Mark All** action.
- **Separated circular action button**: Moved the circular search/`+` button out beside the bottom navigation pill.
- **More adaptive app icon**: Reduced foreground scale to 48% so the icon sits cleanly inside every launcher mask without cropping or zooming.
- **What's New changelog**: Added a full-screen changelog screen accessible from Settings.
- **Profile footer**: Added avatar and `"make with love by csehsaan"` tagline at the bottom of Settings.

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
