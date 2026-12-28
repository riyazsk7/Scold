# Scold

A simple, modern Netflix-inspired Android streaming app compatible with **CloudStream 3 repositories and `.cs3` extensions**.

> **Note:** Scold ships with no media or sources bundled. Add any CloudStream-compatible repository (`repo.json`, `plugins.json`, or community directory URL) to browse and install extensions.

## Features

- **Nuvio-Inspired Obsidian Glass UI** — Edge-to-edge dark obsidian Jetpack Compose + Material 3 design with a floating capsule glass dock (spring-animated active pill), swipeable featured hero carousel, shimmer skeleton loading, horizontal carousels, and 6 curated accent themes (`Arctic`, `Crimson`, `Emerald`, `Violet`, `Amber`, `Rose`).
- **Unique Editorial Detail Page** — Asymmetrical split-poster hero with atmospheric blurred backdrop, official logo support, glass quick-stats strip, segmented tabs (`Overview` / `Episodes` / `Related`), season pills, cast cards, and a filterable stream selector sheet.
- **All CloudStream Repositories** — Supports `repo.json`, direct `plugins.json` lists, GitHub repo/blob/raw links, shortcodes (`official`, `mega`, `phisher`, `csx`, `cnc`, `dogior`, `luna`), and `cloudstreamrepo://` / `scoldrepo://` deep links. Includes a progressive **All Repos** directory browser (`repos-db.json`), automatic `cdn.jsdelivr.net` mirror fallback, and DoH with automatic system DNS fallback.
- **Email Login & Sync** — Sign in / create accounts by email to sync Watch History, My List, Recent Searches, and Settings. Supports Firebase Auth + Cloud Firestore REST cloud sync (user-configured) or instant salted local email profiles + JSON Backup Export/Import.
- **Offline Downloads** — Background downloads for direct MP4/MKV streams (HTTP Range pause/resume) and HLS `.m3u8` streams (local segment download + offline playlist, encrypted HLS guard), Wi-Fi-only guard, and a **Downloads** tab under **Library** with offline playback.
- **Native `.cs3` Extension Engine** — Built against `com.github.recloudstream.cloudstream:library-android:v4.8.0` with full runtime compatibility bridges (`Plugin`, `CloudStreamApp`, `AcraApplication`, `CommonActivity`, and `DataStore`), Main-thread-first loading with IO fallback, and Android 14+ unique read-only DEX loading (`DexClassLoader`).
- **Resilient Media3 ExoPlayer Watching Page** — Dedicated video HTTP client with cookie jar, sanitized headers + automatic `Origin` derivation, isolated subtitle routing (prevents subtitle errors from crashing video playback), deferred resume seek (waits for `STATE_READY`), buffering stall watchdog, custom slim `NuvioSeekBar`, auto-retry without subtitle/forced MIME, auto server fallback, external player launcher, double-tap seek & vertical brightness/volume gestures, in-player glass sheets (Sources, Subtitles, Speed, Episodes), and Up Next card.
- **Expanded Settings** — 8 sections including Account & Sync, Playback (with auto-fallback toggle), Subtitles, Downloads, Extensions, Appearance, Network & Privacy (DoH + fallback, timeout, custom UA), and Diagnostics.

## Download

Download **`Scold.apk`** (Android 7.0+ / API 24+, ~27 MB):

- **[Direct Download — Scold.apk (v1.3.0)](https://github.com/riyazsk7/Scold/raw/main/releases/Scold.apk)**
- **SHA-256:** `826c057015c85052a1977371e5d3b96d3663f1c866dedce6e29cbc8b6545149c`

## Building from Source

Requires JDK 17+, Android SDK (`compileSdk 36`, `targetSdk 35`, `minSdk 24`), and Gradle 8.11.1+.

```bash
gradle assembleDebug
```

The built APK will be located at `app/build/outputs/apk/debug/app-debug.apk`.
