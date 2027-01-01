# Selah — *Pause. Behold. Remember.*

**Keep God's Word before your eyes all day so you can familiarize and memorize Scripture effortlessly.**

Selah is an offline-first Android utility app that renews your **Lock Screen**, **Home Screen**, and **Home Screen Widget** with curated or custom scripture verses on your chosen schedule (defaulting to **Sunday at 12:00 AM**).

## Features (v4.3.0)
- **Focused Home Tab (Tab 1)**: Shows **Selah**, catchphrase & intent, live **Wallpaper** preview with On/Off switch and **Lock Screen | Home Screen | Both** target controls directly below, plus live **Home Screen Widget** preview with On/Off switch (both start **OFF** on fresh install).
- **Automatic Widget Removal Sync**: Manually removing the Selah widget from your Android Home Screen automatically switches **Home Screen Widget** to **OFF** inside the app.
- **4-Tab Revamped Studio Editor (Tab 2)**:
  - **Font & Color (`Tt`)**: Text color swatches, text opacity slider, 6 built-in offline fonts, plus **8 downloadable Google Fonts** (*Spectral*, *Shrikhand*, *Playfair Display*, *Allura*, *Lora*, *Cinzel*, *Cormorant Garamond*, *Dancing Script*) cached locally for offline use.
  - **Layout & Position (`AA`)**: Alignment (`Left | Center | Right | Justify`), Font Size, Line Height, Letter Spacing, and (in Wallpaper mode) `Top | Mid | Center | Lower` presets, **Fine Y Nudge**, and **Side Margin** sliders.
  - **Top Bar Badge Framing**: Show/Hide top bar, counter mode (**Auto from Schedule**, **Week #**, **Day #**, **Year**, **Date**, **None**), curated **Promise / Command** (or `#tag`) toggle, and framing styles (**Filled Pill**, **Outlined Pill**, **Accent Bar**, **Minimal Text**).
  - **Scene**: In Wallpaper mode, finite strip of bundled `1080×1920` cosmos wallpapers + `+ Photo` picker, Brightness, StackBlur (`0–25`), Dark Hue swatches, and Scrim Darkness; in Widget mode, **Card Colour** swatches and **Card Opacity** slider.
- **Curated & Custom Scripture Database (Tab 3)**:
  - **Predefined Curated Lists Catalog**: Includes **Adults & Youth · RLCF 2027** (52 weekly NASB verses, default starter plan) alongside the 2026 **Adults & Youth**, **Primary**, and **Preschool** plans; preview full read-only CSV tables before adding them to **Your Databases**, or delete any added list down to `0` active lists.
  - **Direct Bible App Share (`ACTION_SEND`)**, **Smart Paste & Manual Entry**, and **CSV/TSV Import & Sample Template**.
- **Schedule Tab (Tab 4)**: Configure **Weekly** or **Daily** auto-change cadence, pick change day (`Sun` default) and time (`12:00 AM` default), grant Exact Alarm / Unrestricted Battery permissions, and apply active verses immediately.
- **Settings & Community (`⚙️`) & Guided Tour (`?`)**: **System / Light / Dark** appearance modes paired with **Highlight & Secondary Colour** swatches (*Gold*, *Indigo*, *Teal*, *Emerald*, *Rose*, *Violet*), 5-step onboarding tour, GitHub repository link, and **Suggest an Improvement** composer opening a pre-filled GitHub Issue.

## Download & Install
Download the latest APK from [GitHub Releases](https://github.com/victorsamueli/selah-verse-wallpaper/releases).

## Building
```bash
cd android
./gradlew testDebugUnitTest assembleDebug
```
