# EXHO — Native Android

EXHO is being rebuilt as a **native Android music application**.

## Technology
- Kotlin
- Jetpack Compose + Material 3
- AndroidX Media3 ExoPlayer
- Room database and DataStore
- Coroutines + Flow

## Build
Open the `android/` directory in Android Studio or run:

```bash
gradle --no-daemon -p android :app:assembleDebug
```

APK output: `android/app/build/outputs/apk/debug/app-debug.apk`.

## Product rules
- Native Android UI; no WebView or Capacitor wrapper.
- Use authorized audio URLs only; catalogue previews must be labelled as previews.
- MediaSessionService owns background playback and media controls.
- Room stores local library data. No login or custom backend is required for v1.

## Status
Native foundation established in the `native-kotlin-v1` branch. Features will be implemented incrementally and validated with Android CI.
