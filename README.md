# Arena AI — Android Mobile App

A native Kotlin & Jetpack Compose Android companion app for **[https://arena.ai/](https://arena.ai/)**, styled around the custom Arena AI glowing obsidian-and-cyan emblem with mobile-first navigation, zero-permission multimodal uploads, offline resilience, a local prompt snippets library, and screen-awake controls.

## Features

- **Live `arena.ai` Mobile Experience**: Tuned Android `WebView` with persistent cookies/sessions, OAuth-friendly mobile user agent, top electric-cyan progress indicator, and system back-gesture history navigation.
- **Custom Branded Icon & Splash Screen**: Adaptive Android launcher icon and animated radial-glow splash screen built directly from the custom Arena AI emblem.
- **Adaptive Navigation & Browser Controls**: Compact bottom control bar on phones (and side `NavigationRail` on tablets/foldables) with one-tap switches for **Arena**, **Ranks (Leaderboard)**, **Prompts**, plus **Back**, **Forward**, **Reload/Stop**, and **Tools**.
- **Zero-Permission Photo & File Uploads**: Connects `WebChromeClient.onShowFileChooser` directly to Android's Photo Picker (`PickVisualMedia`) and Storage Access Framework (`OpenDocument`)—no broad storage permissions required.
- **Scroll-Aware Pull-to-Refresh & Offline Recovery**: Top-edge pull-to-refresh only activates at the top of the page so chat scrolling is never interrupted, paired with an offline fallback screen that auto-reconnects when network returns.
- **Quick Saved Prompt Snippets Drawer**: Local Room database pre-seeded with Arena evaluation templates, search, category filtering, pin/edit/delete, clipboard copy, and one-tap direct injection into Arena's active prompt field.
- **Keep Screen Awake & Desktop Layout**: Persisted via Jetpack DataStore (`FLAG_KEEP_SCREEN_ON`) so long model generations never sleep the screen, plus a desktop viewport switch for side-by-side battles.

## Tech Stack

- **Language & UI**: Kotlin, Jetpack Compose, Material Design 3
- **Architecture**: MVVM (`ViewModel`, `StateFlow`, `SharedFlow`)
- **Local Persistence**: Room (KSP) + Jetpack DataStore Preferences
- **Typography**: Locally bundled *Space Grotesk*, *Plus Jakarta Sans*, and *JetBrains Mono*
- **Testing**: JUnit 4 + Robolectric JVM tests

## Download APK from Releases

Pushing this repository to GitHub automatically triggers the **Build & Release Arena AI APK** workflow (`.github/workflows/release-apk.yml`), which builds a signed `.apk` and publishes it under the repository's **Releases** tab (`Arena-AI-v1.0.<run>.apk`).

- You can also trigger a fresh build anytime from **Actions → Build & Release Arena AI APK → Run workflow**.
- *(Optional)* To sign all future releases with the same persistent upload keystore (so updates install over previous APKs without uninstalling), add `KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` in **Settings → Secrets and variables → Actions**.

## Building & Running Locally

1. Open the project in **Android Studio** (or build from CLI).
2. Build the debug APK:
   ```bash
   gradle :app:assembleDebug
   ```
3. Run unit and Robolectric tests:
   ```bash
   gradle :app:testDebugUnitTest
   ```
