# Selah — *Pause. Behold. Remember.*

**Keep God's Word before your eyes all day so you can familiarize and memorize Scripture effortlessly.**

Selah is an offline-first Android utility app that renews your **Lock Screen**, **Home Screen**, and **Home Screen Widget** with curated or custom scripture verses on your chosen schedule (defaulting to **Sunday at 12:00 AM**).

## Features (v4.0.0)
- **Focused Home Tab (Tab 1)**: Shows **Selah**, catchphrase & intent, live **Wallpaper** preview with On/Off switch and **Lock Screen | Home Screen | Both** target controls directly below, plus live **Home Screen Widget** preview with On/Off switch.
- **Automatic Widget Removal Sync**: Manually removing the Selah widget from your Android Home Screen automatically switches **Home Screen Widget** to **OFF** inside the app.
- **5-Icon Studio Editor (Tab 2)**:
  - **Fonts (`Tt`)**: Modern Sans, Editorial Serif, Bold Display, Minimal Mono, Airy Light
  - **Typography (`AA`)**: Left / Center / Right / Justified alignment, Line Height & Letter Spacing steppers, Font Size
  - **Backdrops & Position**: Pinned `+ Photo` picker paired with an **infinite wrap-around horizontal carousel** of bundled `1080×1920` AI cosmos wallpapers + custom photos, vertical safe-zone placement & **Week #** badge (`PROMISE · WEEK 1` / `WEEK 1`)
  - **Color & Opacity**: Text colors, text opacity, and widget card opacity
  - **Adjust**: Brightness, pure-Kotlin StackBlur (`0–25`), Dark Hue/Tint swatches, and Scrim Darkness
- **Curated & Custom Scripture Database (Tab 3)**:
  - **Predefined Curated Lists Catalog**: Preview full read-only CSV tables for **Adults & Youth**, **Primary**, and **Preschool** before adding them to **Your Databases** (predefined verses cannot be modified)
  - **Direct Bible App Share (`ACTION_SEND`)**: Share a verse from YouVersion, Bible Gateway, or any Bible app directly into Selah
  - **Smart Paste & Manual Entry**: Paste copied verses (auto-extracts verse, reference, and translation) or add manual entries with `#tags` into Custom Databases
  - **CSV/TSV Import & Sample Template**: Import `verse, reference, tags` files or share a sample CSV
- **Schedule Tab (Tab 4)**: Configure **Weekly** or **Daily** auto-change cadence, pick change day (`Sun` default) and time (`12:00 AM` default), grant Exact Alarm / Unrestricted Battery permissions, manually apply active verses, and download optional extra GitHub wallpaper packs.
- **Settings & Community (`⚙️`) & Guided Tour (`?`)**: 5-step interactive onboarding walkthrough, direct link to this GitHub repository, and an in-app **Suggest an Improvement** form opening a pre-filled GitHub Issue.

## Download & Install
Download the latest APK from [GitHub Releases](https://github.com/victorsamueli/selah-verse-wallpaper/releases).

## Building
```bash
cd android
./gradlew testDebugUnitTest assembleDebug
```
