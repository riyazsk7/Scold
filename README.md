# Scold

A simple, modern Netflix-inspired Android streaming app compatible with **CloudStream 3 repositories and `.cs3` extensions**.

> **Note:** Scold ships with no media or sources bundled. Add any CloudStream-compatible repository (`repo.json`, `plugins.json`, or community directory URL) to browse and install extensions.

## Features

- **iOS 26-Inspired Liquid Glass Design System** — Multi-layer translucent glass surfaces (`LiquidGlassPanel`, `LiquidGlassPill`, `LiquidAtmosphereBackdrop`, specular top sheens, chromatic hairline rims), Android 12+ real-time blurred backdrops, electric blue → iris violet accent theme, reduced-motion awareness, tactile spring press animations with haptics, Android 12+ splash screen + cold-launch reveal, Dark/Light/System modes, Material You dynamic colors, 4 background styles, 6 accent themes, font scaling, and UI density.
- **Floating Liquid Glass Navigation & Dedicated Screens** — Exact 4-icon floating glass pill (**Home**, **Discover** with Movies/Series/Anime/Live TV, **Search**, **Library**) with a sliding raised circular glass indicator, plus a detached circular glass **Settings** gear button. On Home, the top floating header pairs a warm frosted **Source Switcher pill** with a **Profile / Sources double-pill**, over a full-bleed hero with middot genres and dash indicators, vertical **Keep watching** portrait cards (with inset progress bars & 3-line info), and pure **2:3** poster rails with top-left `4K` / `HD` quality badges.
- **Instant Editorial Detail Page** — Full-bleed blurred ambient backdrop, zero blocking loading screen (opens immediately from preview artwork/metadata), stale-request cancellation, scroll-aware glass top bar, asymmetrical split-poster hero, official logo support, glass quick-stats strip, segmented tabs (`Overview` / `Episodes` / `Related`), season pills, cast cards, and a filterable stream selector sheet.
- **Fast Direct Play & Sticky Source Locking** — Opens movies, series, and Continue Watching items directly with fast stream selection, persistent per-title source locks across app restarts and episodes, and a glass source-unavailable prompt when a locked source disappears.
- **All CloudStream Repositories** — Supports `repo.json`, direct `plugins.json` lists, GitHub repo/blob/raw links, shortcodes (`official`, `mega`, `phisher`, `csx`, `cnc`, `dogior`, `luna`), and `cloudstreamrepo://` / `scoldrepo://` deep links. Includes a progressive **All Repos** directory browser (`repos-db.json`), automatic `cdn.jsdelivr.net` mirror fallback, and DoH with automatic system DNS fallback.
- **Email Login, Security & Backup** — Sign in / create accounts by email to sync Watch History, My List, Recent Searches, and Settings. Supports optional user-configured Firebase Auth + Firestore REST sync or instant local email profiles protected with **PBKDF2-HMAC-SHA256** (100,000 iterations, constant-time comparison, automatic migration from legacy SHA-256) plus JSON Backup Export/Import.
- **Offline Downloads** — Background downloads for direct MP4/MKV streams (HTTP Range pause/resume) and HLS `.m3u8` streams (local segment download + offline playlist, header fallback on variant playlists and segments, encrypted HLS guard), custom User-Agent support, responsive cancellation, Wi-Fi-only guard, and a **Downloads** tab under **Library** with a Clear All confirmation dialog and offline playback.
- **Native `.cs3` Extension Engine** — Built against `com.github.recloudstream.cloudstream:library-android:v4.8.0` with full runtime compatibility bridges (`Plugin`, `CloudStreamApp`, `AcraApplication`, `CommonActivity`, and `DataStore`), ZIP/`manifest.json`/`classes.dex` validation before replacing installed extensions, Main-thread-first loading with IO fallback, Android 14+ unique read-only DEX loading (`DexClassLoader`), and complete versioned DEX/odex cache cleanup on uninstall.
- **Minimalist Liquid Glass Video Player (Media3 ExoPlayer)** — Floating dark glass title/logo capsule (Back + official logo/title + episode metadata + content-rating & quality badges), 5-icon top-right glass utility pill (**PiP**, **Aspect**, **Rotate**, **Lock**, **Next**), 3 translucent center playback circles, full-width white seek bar, bottom time pill + live green-dot source capsule + detached **Next** circle, and a **right-side split 6-tab menu panel** (**Quality**, **Sources**, **Episodes**, **Subtitles**, **Audio**, **More**) with warm cream active tab pill, grouped quality resolution list, real embedded audio track switching, pooled HTTP/2 streaming, deferred resume seek, stall watchdog, auto-retry & server fallback, external player forwarding, and brightness restoration on exit.
- **Comprehensive 10-Section Glass Settings Hub** — Searchable drill-down grouped Liquid Glass Settings covering **Appearance**, **Video Player**, **Streaming & Network**, **Downloads**, **Home Screen**, **Subtitles & Audio**, **Privacy**, **Notifications**, **Storage & Performance**, and **App & Extensions** with confirmation dialogs for destructive actions.

## Download

Download **`Scold.apk`** (Android 7.0+ / API 24+, ~20 MB):

- **[Direct Download — Scold.apk (v2.2.0, build 11)](https://github.com/riyazsk7/Scold/raw/main/releases/Scold.apk)**
- **SHA-256 (Release):** `c60ea9d3a6143965c279ee71382b2037303c614bcf476c178ec0feb7309f030f`
- **SHA-256 (Debug):** `d2e3fadcd3f7d6d151d09bd6035ee7ec794547d6fa3dd17f5454bc77ae7202e0`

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

