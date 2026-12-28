# Scold

A simple, modern Netflix-inspired Android streaming app compatible with **CloudStream 3 repositories and `.cs3` extensions**.

> **Note:** Scold ships with no media or sources bundled. Add any CloudStream-compatible repository (`repo.json`, `plugins.json`, or community directory URL) to browse and install extensions.

## Features

- **iOS 26-Inspired Liquid Glass Design System** — Multi-layer translucent glass surfaces (`LiquidGlassPanel`, `LiquidGlassPill`, `LiquidAtmosphereBackdrop`, specular top sheens, chromatic hairline rims), Android 12+ real-time blurred backdrops, electric blue → iris violet accent theme, reduced-motion awareness, tactile spring press animations with haptics, Android 12+ splash screen + cold-launch reveal, Dark/Light/System modes, Material You dynamic colors, 4 background styles, 6 accent themes, font scaling, and UI density.
- **Floating 5-Tab Liquid Glass Navigation & Dedicated Screens** — Pill-shaped floating dock (**Home**, **Movies**, **Series**, **Search**, **Profile**) with a sliding spring-animated selection indicator, horizontal spring page transitions, dedicated **Movies** and **TV Series** browse screens (with dynamic genre chips, Top Rated rail, sort modal, and responsive grid), **Profile Hub** (account card, 1-tap **Sources** & **Settings** tiles, embedded **Saved / History / Downloads** library), and slide-in **Repositories** & **Settings** overlays.
- **Instant Editorial Detail Page** — Full-bleed blurred ambient backdrop, zero blocking loading screen (opens immediately from preview artwork/metadata), stale-request cancellation, scroll-aware glass top bar, asymmetrical split-poster hero, official logo support, glass quick-stats strip, segmented tabs (`Overview` / `Episodes` / `Related`), season pills, cast cards, and a filterable stream selector sheet.
- **Fast Direct Play & Sticky Source Locking** — Opens movies, series, and Continue Watching items directly with fast stream selection, persistent per-title source locks across app restarts and episodes, and a glass source-unavailable prompt when a locked source disappears.
- **All CloudStream Repositories** — Supports `repo.json`, direct `plugins.json` lists, GitHub repo/blob/raw links, shortcodes (`official`, `mega`, `phisher`, `csx`, `cnc`, `dogior`, `luna`), and `cloudstreamrepo://` / `scoldrepo://` deep links. Includes a progressive **All Repos** directory browser (`repos-db.json`), automatic `cdn.jsdelivr.net` mirror fallback, and DoH with automatic system DNS fallback.
- **Email Login, Security & Backup** — Sign in / create accounts by email to sync Watch History, My List, Recent Searches, and Settings. Supports optional user-configured Firebase Auth + Firestore REST sync or instant local email profiles protected with **PBKDF2-HMAC-SHA256** (100,000 iterations, constant-time comparison, automatic migration from legacy SHA-256) plus JSON Backup Export/Import.
- **Offline Downloads** — Background downloads for direct MP4/MKV streams (HTTP Range pause/resume) and HLS `.m3u8` streams (local segment download + offline playlist, header fallback on variant playlists and segments, encrypted HLS guard), custom User-Agent support, responsive cancellation, Wi-Fi-only guard, and a **Downloads** tab under **Profile** with a Clear All confirmation dialog and offline playback.
- **Native `.cs3` Extension Engine** — Built against `com.github.recloudstream.cloudstream:library-android:v4.8.0` with full runtime compatibility bridges (`Plugin`, `CloudStreamApp`, `AcraApplication`, `CommonActivity`, and `DataStore`), ZIP/`manifest.json`/`classes.dex` validation before replacing installed extensions, Main-thread-first loading with IO fallback, Android 14+ unique read-only DEX loading (`DexClassLoader`), and complete versioned DEX/odex cache cleanup on uninstall.
- **Minimalist Liquid Glass Video Player (Media3 ExoPlayer)** — Pooled HTTP/2 streaming client, hardware acceleration with fallback, configurable buffering profiles (`Low Latency` / `Balanced` / `Smooth`), adaptive ABR + audio language track selection, Wi-Fi/Mobile/Data-Saver stream preferences, isolated subtitle routing, deferred resume seek, buffering stall watchdog, custom slim `NuvioSeekBar`, translucent Liquid Glass bottom dock & luminous Play lens, auto-retry & server fallback, working **External** default player routing (forwarding all sanitized headers), brightness restoration on exit, gestures, in-player glass sheets, and Up Next glass card.
- **Comprehensive 10-Section Glass Settings Hub** — Searchable drill-down grouped Liquid Glass Settings covering **Appearance**, **Video Player**, **Streaming & Network**, **Downloads**, **Home Screen**, **Subtitles & Audio**, **Privacy**, **Notifications**, **Storage & Performance**, and **App & Extensions** with confirmation dialogs for destructive actions.

## Download

Download **`Scold.apk`** (Android 7.0+ / API 24+, ~20 MB):

- **[Direct Download — Scold.apk (v2.0.0, build 9)](https://github.com/riyazsk7/Scold/raw/main/releases/Scold.apk)**
- **SHA-256 (Release):** `e47b47f0d79b10da1dc490841abef990e10490f5be85a496a85ec4d9b66cc9af`
- **SHA-256 (Debug):** `a6a5d93ed38141668727c3c7ff82a9e67e79c049086546f34397719a6da4c373`

## Building from Source

Requires JDK 17+ and Android SDK (`compileSdk 36`, `targetSdk 35`, `minSdk 24`). The repository includes a Gradle 8.11.1 wrapper (`./gradlew` / `gradlew.bat`), so no global Gradle installation is required.

```bash
# Build Debug APK
./gradlew assembleDebug

# Build Release APK
./gradlew assembleRelease

# Build both
./gradlew assembleDebug assembleRelease
```

Built APKs are written to:

- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release: `app/build/outputs/apk/release/app-release.apk` (also published at `releases/Scold.apk`)

> **Signing & R8 note:** `release` is currently signed with the debug signing config for seamless upgrades over existing builds and keeps `isMinifyEnabled = false` so dynamically loaded CloudStream `.cs3` extensions continue resolving runtime classes via reflection.

## Installation

Install directly on an Android device (enable *Install unknown apps* if sideloading) or via ADB:

```bash
adb install -r releases/Scold.apk
```

