# RLCF Verse Wallpaper (2026)

A minimal, offline-first Android utility app that updates your **Lock Screen**, **Home Screen**, or **Both** every **Sunday at 12:00 AM** with weekly Bible memory verses from the [2026 RLCF Memory Verses Plan](https://rlcf.church/memory-verses/plan/2026/).

## Features
- **All Three 2026 RLCF Plans**: Switch between **Adults & Youth (52)**, **Primary (48)**, and **Preschool (52)** plans.
- **152 AI-Generated HD 9:16 Cosmos & Landscape Artworks**: Stored cleanly in this repository (`wallpapers/`) and packaged into per-plan offline ZIPs (`packages/`).
- **On-Device Typography Composition**: Clean modern sans-serif verse overlay with `PROMISE` / `COMMAND` badges, customizable background scrim & font size, and top/bottom lock-screen clock safe zones.
- **Dual-Target Wallpaper Engine**: Apply to Lock Screen, Home Screen, or Both identically via Android `WallpaperManager`.
- **Sunday 12:00 AM Auto-Switch**: `AlarmManager` exact-alarm scheduling backed by `WorkManager` and boot/timezone receivers.

## Repository Structure
- `android/` — Kotlin + Jetpack Compose Material 3 Android app (`minSdk 26`, `targetSdk 35`)
- `tools/` — Python scripts for fetching RLCF verse JSON and packaging WebP wallpaper bundles
- `wallpapers/` — Optimized 1080×1920 WebP background artworks organized by plan (`adult/`, `primary/`, `preschool/`)
- `packages/` — Pre-built plan ZIP archives (`adult-2026.zip`, `primary-2026.zip`, `preschool-2026.zip`) downloaded by the app

## Configuration
Set `ASSET_BASE_URL` in `android/gradle.properties` to point to your public GitHub repository raw URL (for example: `https://raw.githubusercontent.com/<your-username>/<your-repo>/main`).

## Building
```bash
cd android
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
