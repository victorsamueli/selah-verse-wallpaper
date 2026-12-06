# Selah — *Pause. Behold. Remember.*

**Keep God's Word before your eyes all day so you can familiarize and memorize Scripture effortlessly.**

Selah is an offline-first Android utility app that renews your **Lock Screen**, **Home Screen**, and **Home Screen Widget** with weekly Bible memory verses or your own custom scripture databases every **Sunday at 12:00 AM**.

## Features (v3.0.0)
- **Focused Home Tab**: Shows **Selah**, catchphrase & intent, live **Wallpaper** preview with an On/Off switch, and live **Home Screen Widget** preview with an On/Off switch.
- **First-Startup Guided Tour**: 5-step interactive onboarding walkthrough on first launch (replayable anytime via `?`).
- **5-Icon Studio Editor (Tab 2)**:
  - **Fonts (`Tt`)**: Modern Sans, Editorial Serif, Bold Display, Minimal Mono, Airy Light
  - **Typography (`AA`)**: Left / Center / Right / Justified alignment, Line Height & Letter Spacing steppers, Font Size
  - **Backdrops & Position**: 12 bundled `1080×1920` AI cosmos wallpapers + Android Photo Picker custom images + vertical safe-zone placement & **Week #** badge (`PROMISE · WEEK 1` / `WEEK 1`)
  - **Color & Opacity**: Text colors, text opacity, and widget card opacity
  - **Adjust**: Brightness, pure-Kotlin StackBlur (`0–25`), Dark Hue/Tint swatches, and Scrim Darkness
- **Custom Scripture Database (Tab 3)**:
  - Built-in 2026 RLCF plans (`Adults & Youth`, `Primary`, `Preschool`) plus unlimited **Custom Databases**
  - **Direct Bible App Share (`ACTION_SEND`)**: Share a verse from YouVersion, Bible Gateway, or any Bible app directly into Selah
  - **Smart Paste & Manual Entry**: Paste copied verses (auto-extracts verse, reference, and translation) or add manual entries with `#tags`
  - **CSV/TSV Import & Sample Template**: Import `verse, reference, tags` files or share a sample CSV
- **Schedule & Output Settings (`⚙️`)**: Lock/Home/Both target, **Add Selah Widget to Home Screen**, Sunday 12:00 AM `AlarmManager` + `WorkManager` scheduling, and optional GitHub wallpaper packs.

## Download & Install
Download the latest APK from [GitHub Releases](https://github.com/victorsamueli/selah-verse-wallpaper/releases).

## Building
```bash
cd android
./gradlew testDebugUnitTest assembleDebug
```
