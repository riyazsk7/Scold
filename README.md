# Scold

A simple, modern Netflix-inspired Android streaming app compatible with **CloudStream 3 repositories and `.cs3` extensions**.

> **Note:** Scold ships with no media or sources bundled. Add any CloudStream-compatible repository (`repo.json`, `plugins.json`, or community directory URL) to browse and install extensions.

## Features

- **120Hz Nuvio-Inspired Adaptive UI** — Automatic 90/120Hz display refresh rate selection, Dark/Light/System theme modes, Android 12+ Material You dynamic colors, 4 background styles (`Obsidian`, `AMOLED`, `Midnight`, `Graphite`), 6 accent themes, font scaling, UI density, floating capsule glass dock, and swipeable featured hero carousel.
- **Instant Editorial Detail Page** — Zero blocking loading screen (opens immediately from preview artwork/metadata with inline loading state), scroll-aware glass top bar, asymmetrical split-poster hero, official logo support, glass quick-stats strip, segmented tabs (`Overview` / `Episodes` / `Related`), season pills, cast cards, and a filterable stream selector sheet.
- **All CloudStream Repositories** — Supports `repo.json`, direct `plugins.json` lists, GitHub repo/blob/raw links, shortcodes (`official`, `mega`, `phisher`, `csx`, `cnc`, `dogior`, `luna`), and `cloudstreamrepo://` / `scoldrepo://` deep links. Includes a progressive **All Repos** directory browser (`repos-db.json`), automatic `cdn.jsdelivr.net` mirror fallback, and DoH with automatic system DNS fallback.
- **Email Login & Sync** — Sign in / create accounts by email to sync Watch History, My List, Recent Searches, and Settings. Supports Firebase Auth + Cloud Firestore REST cloud sync (user-configured) or instant salted local email profiles + JSON Backup Export/Import.
- **Offline Downloads** — Background downloads for direct MP4/MKV streams (HTTP Range pause/resume) and HLS `.m3u8` streams (local segment download + offline playlist, encrypted HLS guard), Wi-Fi-only guard, and a **Downloads** tab under **Library** with offline playback.
- **Native `.cs3` Extension Engine** — Built against `com.github.recloudstream.cloudstream:library-android:v4.8.0` with full runtime compatibility bridges (`Plugin`, `CloudStreamApp`, `AcraApplication`, `CommonActivity`, and `DataStore`), Main-thread-first loading with IO fallback, and Android 14+ unique read-only DEX loading (`DexClassLoader`).
- **Optimized Media3 ExoPlayer Watching Page** — Pooled HTTP/2 streaming client, hardware acceleration with fallback, configurable buffering profiles (`Low Latency` / `Balanced` / `Smooth`), adaptive ABR + audio language track selection, Wi-Fi/Mobile/Data-Saver stream preferences, isolated subtitle routing, deferred resume seek, buffering stall watchdog, custom slim `NuvioSeekBar`, auto-retry & server fallback, external player launcher, gestures, in-player glass sheets, and Up Next card.
- **Comprehensive 10-Section Settings Hub** — Searchable drill-down Settings covering **Appearance**, **Video Player**, **Streaming & Network**, **Downloads**, **Home Screen**, **Subtitles & Audio**, **Privacy**, **Notifications**, **Storage & Performance**, and **App & Extensions** with confirmation dialogs for every destructive action.

## Download

Download **`Scold.apk`** (Android 7.0+ / API 24+, ~28 MB):

- **[Direct Download — Scold.apk (v1.4.0)](https://github.com/riyazsk7/Scold/raw/main/releases/Scold.apk)**
- **SHA-256:** `cec97f07931d1d963783ceca2ee45411c7a9db0cdeae6c56c4cca761ddd114a9`

## Building from Source

Requires JDK 17+, Android SDK (`compileSdk 36`, `targetSdk 35`, `minSdk 24`), and Gradle 8.11.1+.

```bash
gradle assembleDebug
```

The built APK will be located at `app/build/outputs/apk/debug/app-debug.apk`.
