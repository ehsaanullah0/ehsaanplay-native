# Ehsaanplay

A native Kotlin & Jetpack Compose movie and TV series watchlist tracker (`com.ehsaan.play`), customized from [PranshulGG/WatchMaster](https://github.com/PranshulGG/WatchMaster).

## Download

Download the latest signed universal compressed release APK (~4.82 MB, R8 minified & resource-shrunk) from the **[Releases](https://github.com/ehsaanullah0/ehsaanplay-native/releases/latest)** section.

## What's Changed

- **New identity & package**: Renamed app to **Ehsaanplay** with package name `com.ehsaan.play`.
- **Redesigned Home screen**:
  - **Your library** summary card with dynamic pill counters (`Saved`, `In progress`, `Watched`, `Favorites`).
  - **Recently added** horizontal poster carousel (`Your latest additions to Ehsaanplay`).
- **Custom launcher icon**: Properly padded adaptive & legacy PNG icons across `mdpi`–`xxxhdpi` with `#D0B4F8` background so the icon is not cropped or zoomed.
- **Separate release signing**: Signed with its own release keystore (`app/ehsaanplay-release.jks`, alias `ehsaanplay`).
- **Build upgrades**: Updated Gradle wrapper to `9.3.1` (for AGP `9.1.0`) and enabled `isMinifyEnabled = true` and `isShrinkResources = true` for smaller APK size.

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
