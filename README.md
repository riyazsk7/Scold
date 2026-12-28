# Scold

A simple, modern Netflix-inspired Android streaming app compatible with **CloudStream 3 repositories and `.cs3` extensions**.

> **Note:** Scold ships with no media or sources bundled. Add any CloudStream-compatible repository (`repo.json`, `plugins.json`, or community directory URL) to browse and install extensions.

## Features

- **Modern Dark UI** — Edge-to-edge OLED/charcoal Jetpack Compose + Material 3 design with crimson accents, full-bleed hero banner, horizontal carousels, and floating bottom navigation.
- **All CloudStream Repositories** — Supports `repo.json`, direct `plugins.json` lists, GitHub repo/blob/raw links, shortcodes (`official`, `mega`, `phisher`, `csx`, `cnc`, `dogior`, `luna`), and `cloudstreamrepo://` / `scoldrepo://` deep links. Includes a progressive **All Repos** directory browser (`repos-db.json`), automatic `cdn.jsdelivr.net` mirror fallback, and built-in Cloudflare/Google DNS-over-HTTPS (DoH).
- **Email Login & Sync** — Sign in / create accounts by email to sync Watch History, My List, Recent Searches, and Settings. Supports Firebase Auth + Cloud Firestore REST cloud sync (user-configured) or instant salted local email profiles + JSON Backup Export/Import.
- **Offline Downloads** — Background downloads for direct MP4/MKV streams (HTTP Range pause/resume) and HLS `.m3u8` streams (local segment download + offline playlist), Wi-Fi-only guard, and a **Downloads** tab under **Library** with offline playback.
- **Native `.cs3` Extension Engine** — Built against `com.github.recloudstream.cloudstream:library-android:v4.8.0` with a `Plugin` compatibility bridge and Android 14+ read-only DEX loading (`DexClassLoader`).
- **Media3 ExoPlayer** — Immersive landscape video player supporting HLS, DASH, MP4, offline `file://` playback, forwarded HTTP headers (`Referer`, `User-Agent`, etc.), customizable subtitles, server/quality switching, playback speed, aspect ratio toggle, control lock, configurable seek step, and auto-next episode.
- **Expanded Settings** — 8 sections including Account & Sync, Playback, Subtitles, Downloads, Extensions, Appearance (5 live accent colors & grid columns), Network & Privacy (DoH, timeout, custom UA), and Diagnostics.

## Download

Download **`Scold.apk`** (Android 7.0+ / API 24+, ~27 MB):

- **[Direct Download — Scold.apk (v1.1.0)](https://github.com/riyazsk7/Scold/raw/main/releases/Scold.apk)**
- **SHA-256:** `79a26eee4df75731325aae3ec9c66c18ff7797e53d477e2ccf3ef161fc49bdaf`

## Building from Source

Requires JDK 17+, Android SDK (`compileSdk 36`, `targetSdk 35`, `minSdk 24`), and Gradle 8.11.1+.

```bash
gradle assembleDebug
```

The built APK will be located at `app/build/outputs/apk/debug/app-debug.apk`.
