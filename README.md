# EXHO — Native Music App

EXHO is being rebuilt as a native Android music application using Kotlin and Jetpack Compose. It is not a website wrapped in a WebView.

## Android stack
- Kotlin + Jetpack Compose + Material 3
- AndroidX Media3 ExoPlayer + MediaSessionService for background playback
- Room for the local library, favorites, playlists, and search history
- DataStore for user preferences
- iTunes Search API for catalogue metadata and preview URLs
- Coil for artwork

## Current playback/source scope
The iTunes Search API provides catalogue metadata and short preview URLs where available. It does **not** grant full-track streaming access. EXHO labels those results as previews. Full-length playback currently works for audio files the user opens from their device. Additional remote providers must supply authorized playable audio URLs and comply with their own licensing and terms.

EXHO does not scrape protected services, bypass DRM, or defeat access controls.

## Build
```bash
gradle --no-daemon -p android :app:assembleDebug
```

APK output: `android/app/build/outputs/apk/debug/app-debug.apk`.

## Reference material
ArchiveTune and Velune were supplied as feature and architecture references. Their source is GPL-3.0; EXHO's implementation is being written independently around comparable native Android patterns. Their names, logos, and branding are not used.
