# WidgetCraft — Native Android Widget Maker (Jetpack Compose & Glance)

[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024%2B)-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%26%20Glance-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose/glance)
[![Privacy](https://img.shields.io/badge/Privacy-Local--First%20%26%20No%20API%20Keys-059669)](#privacy--security)
[![Release](https://img.shields.io/badge/Release-v1.0-2563EB)](#download-apk)

**WidgetCraft** is a lightweight, privacy-first **Android custom widget maker** built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Jetpack Glance**. Design, customize, preview, back up, and place crisp home screen widgets in 2×2, 4×2, 2×4, and 4×4 sizes—with **no ads, no accounts, no embedded API keys, and zero background services**.

---

## Visual Preview

| Studio Banner | Coastal Photo Widget | Warm Desert Photo Widget | Home Screen Backdrop |
| :---: | :---: | :---: | :---: |
| <img src="app/src/main/res/drawable/img_studio_hero_1797754729080.jpg" width="220" alt="WidgetCraft studio hero artwork showing floating pastel rounded Android widget tiles" /> | <img src="app/src/main/res/drawable/img_widget_photo_sample_1797754727740.jpg" width="220" alt="Minimalist coastal mountain background preset for Android photo widgets" /> | <img src="app/src/main/res/drawable/img_widget_photo_warm_1797754745172.jpg" width="220" alt="Warm sunlit architectural wall background preset for aesthetic custom widgets" /> | <img src="app/src/main/res/drawable/img_home_wallpaper_light_1797754745506.jpg" width="120" alt="Light pastel abstract wallpaper preview stage for testing Android home screen widgets" /> |

---

## Key Features

### Visual Drag-and-Drop Widget Studio
- **Live Interactive Preview:** Inspect every change in real time over a light wallpaper stage or fullscreen preview mode.
- **Drag-and-Drop Block Reordering:** Reorder content blocks via touch drag handles or accessible move arrows with Undo/Redo support.
- **Flexible Layouts & Sizes:** Build **2×2 (Small)**, **4×2 (Wide)**, **2×4 (Tall)**, and **4×4 (Large)** widgets using Column, Row, Grid, Card, Stack, List, and Rotating Slider layouts.
- **Deep Visual Styling:** Customize solid or gradient backgrounds, opacity/transparency, corner radii, borders, padding, spacing, accent/text colors, bundled Google Fonts (*Plus Jakarta Sans*, *Space Grotesk*, *JetBrains Mono*, *Playfair Display*), and zero-permission Photo Picker backgrounds.

### Rich Widget Content & Templates
- **10 Reusable Templates:** Start fast with curated presets across Focus, Time & Weather, Lifestyle, and System categories.
- **12 Content Block Types:** Digital Clock, Weather (keyless Open-Meteo), Tasks (interactive tap-to-toggle), Upcoming Events, Reminders, Calendar Mini, Sticky Notes, Countdowns, Live Battery Telemetry, Photo/Art, Progress Indicators, and Auto-Rotating Quote/Content Decks.
- **Independent Widget Configurations:** Pin widgets directly via `requestPinAppWidget` or configure each home screen instance independently with Android's `APPWIDGET_CONFIGURE` picker.

### Settings, Themes & Local Data Control
- **Light Theme Default + Dark Mode:** Clean Light theme out of the box, with instant switching between **Light**, **Dark**, and **System** persisted via **Jetpack DataStore Preferences** (with synchronized status and navigation bar icon colors).
- **Formatting & Defaults:** Configure 12-hour/24-hour clock format, date display format, Celsius/Fahrenheit weather units, and default refresh interval for new widgets.
- **Local JSON Backup & Restore:** Export and restore all saved widget designs and content hub entries via Android's Storage Access Framework (`CreateDocument` / `OpenDocument`), plus one-tap image cache clearing and confirmed data reset.
- **About & In-App Support:** Displays app name and version dynamically from `PackageManager` and includes a direct **Buy Me a Coffee** link.

### Battery, Memory & Launcher Respect
- **Event-Driven Updates:** Saving a widget, toggling a task, or reading battery level (`ACTION_BATTERY_CHANGED` sticky broadcast) triggers immediate targeted Glance updates.
- **No Unnecessary Background Services:** Periodic sync uses **WorkManager** respecting Android's 15-minute minimum interval and automatically pauses when no widgets are placed.
- **Memory-Safe Rendering:** Photo backgrounds are downsampled (`RGB_565`), rounded once, and cached in a 4 MB LRU cache outside Glance `provideContent`.
- **Transparent Placement & Removal Guides:** Built-in step-by-step instructions explain Android launcher restrictions around silent removal, pinning support, animations, and refresh frequency.

---

## Download APK

Prebuilt, signed release APKs are published automatically via GitHub Actions on every release tag:

- **Latest release tag:** `v1.0`
- **APK file:** `widgetcraft-v1.0-release.apk`
- **Checksum file:** `widgetcraft-v1.0-release.apk.sha256`

Go to the **Releases** tab on GitHub, download both files, and verify integrity before installing:

```bash
sha256sum -c widgetcraft-v1.0-release.apk.sha256
```

---

## Privacy & Security

- **Local-First Storage:** All custom widget designs, tasks, events, reminders, notes, countdowns, and preferences are stored locally on-device using **Room** and **Jetpack DataStore Preferences**.
- **Minimal Permissions:**
  - `INTERNET` & `ACCESS_NETWORK_STATE` — used strictly for optional city search and weather updates via the public, keyless [Open-Meteo API](https://open-meteo.com/).
  - **No storage, location, camera, contacts, SMS, notification listener, or accessibility permissions.** Photo selection uses the zero-permission Android Photo Picker and JSON backups use the Storage Access Framework.
- **No Embedded API Keys:** This repository uses **zero API keys**—the Secrets Gradle Plugin is removed, `buildConfig` is disabled, and the CI/CD release pipeline scans every compiled release APK to fail if any `GEMINI_API_KEY`, `MY_GEMINI_API_KEY`, or `AIza...` pattern appears.
- **No Ads or Trackers:** Zero advertising SDKs and zero analytics trackers.

---

## Tech Stack

- **Language:** Kotlin 2.4
- **UI Framework:** Jetpack Compose + Material Design 3 (Adaptive `NavigationBar` / `NavigationRail`, Edge-to-Edge)
- **Home Screen Widgets:** Jetpack Glance (`glance-appwidget`, `glance-material3`)
- **Local Persistence:** Room Database (KSP) + Jetpack DataStore Preferences
- **Background Scheduling:** AndroidX WorkManager (battery-aware periodic sync)
- **Networking & Serialization:** Retrofit, OkHttp, Moshi (KSP codegen)
- **Image Loading:** Coil Compose
- **Testing:** JUnit 4 + Robolectric

---

## Build Locally

1. Clone this repository and open it in Android Studio (JDK 21 / AGP 9.1+).
2. Run unit and Robolectric tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
3. Build a debug APK:
   ```bash
   ./gradlew :app:assembleDebug
   ```
4. To build a signed release APK locally, provide your keystore via environment variables:
   ```bash
   export KEYSTORE_PATH=/path/to/my-upload-key.jks
   export STORE_PASSWORD=your_store_password
   export KEY_PASSWORD=your_key_password
   ./gradlew :app:assembleRelease
   ```

> **CI/CD GitHub Secrets:** The release workflow (`.github/workflows/release.yml`) requires these exact 4 repository secrets: `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEYSTORE_ALIAS`, and `ANDROID_KEY_PASSWORD`.

---

## Suggested GitHub Topics

`android` `kotlin` `jetpack-compose` `jetpack-glance` `widget-maker` `home-screen-widgets` `material3` `room-database` `datastore` `workmanager` `open-meteo` `privacy-first` `offline-first`

---

## Support

Found this useful? A coffee goes a long way ☕

<a href='https://ko-fi.com/P5P21ZQGK2' target='_blank'><img height='72' style='border:0px;height:72px;' src='https://storage.ko-fi.com/cdn/kofi6.png?v=6' border='0' alt='Buy Me a Coffee at ko-fi.com' /></a>
