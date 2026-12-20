# Ehsaanplay

A native Kotlin & Jetpack Compose movie and TV series watchlist tracker (`com.ehsaan.play`), customized from [PranshulGG/WatchMaster](https://github.com/PranshulGG/WatchMaster).

## Download

Download the latest signed universal compressed release APK from the **[Releases](https://github.com/ehsaanullah0/ehsaanplay-native/releases/latest)** section.

## What's New in v1.1.0

- **Fixed built-in API search results**: Added ProGuard/R8 `-keep` rules for Gson/Retrofit DTOs so release builds preserve JSON field names and display search results properly.
- **Combined Movie & TV search**: Search now opens in combined `MULTI` mode for both movies and TV series together.
- **API Settings redesign & live Test button**: Matched the API section to standard Settings tiles, with dialogs for TMDB & OMDb (fallback) keys and live **Test** buttons.
- **Ehsaanplay home header**: Replaced `"Home"` with `"Ehsaanplay"` at the top-left of the home screen.
- **Varied changelog badge shapes**: Smaller (`42.dp`) badges with distinct shapes for each changelog item.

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
