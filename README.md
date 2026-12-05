# Selah — Scripture Wallpaper & Widget Studio

An offline-first Android utility app that brings weekly Bible memory verses and your own custom scripture lists to your **Lock Screen**, **Home Screen**, or a **Home Screen Widget** every **Sunday at 12:00 AM**.

## Features (v2.0.0)
- **12 Bundled AI Cosmos & Landscape Wallpapers + Custom Photos**: 12 high-resolution `1080×1920` WebP backdrops included offline inside the APK, plus Android Photo Picker support to import your own wallpapers and optional GitHub extra gallery packs.
- **Live 5-Icon Studio Editor**:
  - **Fonts (`Tt`)**: Modern Sans, Editorial Serif, Bold Display, Minimal Mono, Airy Light
  - **Typography (`AA`)**: Left / Center / Right / Justified alignment, Line Height & Letter Spacing steppers, Font Size slider
  - **Backdrop & Position**: Backdrop picker, vertical placement (`Top`, `Mid`, `Center`, `Lower`), and **Week Number** badge (`PROMISE · WEEK 1` / `WEEK 1`)
  - **Color & Opacity**: Text color swatches, text opacity, and widget card opacity
  - **Adjust**: Background Brightness, pure-Kotlin StackBlur (`0–25`), Dark Hue/Tint swatches, and Scrim Darkness
- **Unified Verse Lists & CSV/TSV Import**: Built-in 2026 RLCF plans (`Adults & Youth`, `Primary`, `Preschool`) alongside user-created lists (`verse`, `reference`, `tags`) imported from `.csv` / `.tsv` files or added in-app with tag filtering.
- **Dual Output Modes**: Run as **Wallpaper Only**, **Widget Only**, or **Both**, with a resizable frosted **Selah Home Screen Widget** (`4×2` default, no background photo inside the widget) and Sunday 12:00 AM `AlarmManager` + `WorkManager` automation.

## Download & Install
Download the latest APK from [GitHub Releases](https://github.com/victorsamueli/selah-verse-wallpaper/releases).

## Building
```bash
cd android
./gradlew testDebugUnitTest assembleDebug
```
