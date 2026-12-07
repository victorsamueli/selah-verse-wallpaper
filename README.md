# Selah — *Pause. Behold. Remember.*

**Keep God's Word before your eyes all day so you can familiarize and memorize Scripture effortlessly.**

Selah is an offline-first Android utility app that renews your **Lock Screen**, **Home Screen**, and **Home Screen Widget** with curated or custom scripture verses on your chosen schedule (defaulting to **Sunday at 12:00 AM**).

## Features (v4.1.0)
- **Focused Home Tab (Tab 1)**: Shows **Selah**, catchphrase & intent, live **Wallpaper** preview with On/Off switch and **Lock Screen | Home Screen | Both** target controls directly below, plus live **Home Screen Widget** preview with On/Off switch.
- **Automatic Widget Removal Sync**: Manually removing the Selah widget from your Android Home Screen automatically switches **Home Screen Widget** to **OFF** inside the app.
- **4-Tab Revamped Studio Editor (Tab 2)**:
  - **Font & Color (`Tt`)**: Text color swatches, text/card opacity sliders, 6 built-in offline fonts, plus **8 downloadable Google Fonts** (*Spectral*, *Shrikhand*, *Playfair Display*, *Allura*, *Lora*, *Cinzel*, *Cormorant Garamond*, *Dancing Script*) cached locally for offline use.
  - **Layout & Position (`AA`)**: Alignment (`Left | Center | Right | Justify`), Font Size, Line Height, Letter Spacing, `Top | Mid | Center | Lower` presets, plus **Fine Y Nudge** (`-18%..+18%`) and **Side Margin** (`5%..22%`) sliders.
  - **Top Bar Badge Framing**: Show/Hide top bar, counter mode (**Auto from Schedule**, **Week #**, **Day #**, **Year**, **Date**, **None**), curated **Promise / Command** (or `#tag`) toggle, and framing styles (**Filled Pill**, **Outlined Pill**, **Accent Bar**, **Minimal Text**).
  - **Scene (`Backdrops & Adjust`)**: Pinned `+ Photo` picker with an **infinite wrap-around horizontal carousel** of bundled `1080×1920` AI cosmos wallpapers + custom photos, plus Brightness, StackBlur (`0–25`), Dark Hue swatches, and Scrim Darkness.
- **Curated & Custom Scripture Database (Tab 3)**:
  - **Predefined Curated Lists Catalog**: Preview full read-only CSV tables for **Adults & Youth**, **Primary**, and **Preschool** before adding them to **Your Databases** (predefined verses cannot be modified).
  - **Direct Bible App Share (`ACTION_SEND`)**, **Smart Paste & Manual Entry**, and **CSV/TSV Import & Sample Template**.
- **Schedule Tab (Tab 4)**: Configure **Weekly** or **Daily** auto-change cadence, pick change day (`Sun` default) and time (`12:00 AM` default), grant Exact Alarm / Unrestricted Battery permissions, manually apply active verses, and download optional extra GitHub wallpaper packs.
- **Settings & Community (`⚙️`) & Guided Tour (`?`)**: **App Theme Colour** palettes (*Cosmos Gold*, *Ocean Teal*, *Forest Emerald*, *Crimson Rose*, *Royal Violet*, *AMOLED Black*), 5-step onboarding tour, GitHub link, and **Suggest an Improvement** composer opening a pre-filled GitHub Issue.

## Download & Install
Download the latest APK from [GitHub Releases](https://github.com/victorsamueli/selah-verse-wallpaper/releases).

## Building
```bash
cd android
./gradlew testDebugUnitTest assembleDebug
```
