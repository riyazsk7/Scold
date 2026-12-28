# Scold

A simple, modern Netflix-inspired Android streaming app compatible with **CloudStream 3 repositories and `.cs3` extensions**.

> **Note:** Scold ships with no media or sources bundled. Add any CloudStream-compatible repository (`repo.json`, `plugins.json`, or community directory URL) to browse and install extensions.

## Features

- **Modern Dark UI** — Edge-to-edge OLED/charcoal Jetpack Compose + Material 3 design with crimson accents, full-bleed hero banner, horizontal carousels, and floating bottom navigation.
- **All CloudStream Repositories** — Supports `repo.json`, direct `plugins.json` lists, GitHub blob/raw links, and `cloudstreamrepo://` / `scoldrepo://` deep links, plus an **All Repos** directory browser (`repos-db.json`, configurable in Settings).
- **Native `.cs3` Extension Engine** — Built against `com.github.recloudstream.cloudstream:library-android:v4.8.0` with a `Plugin` compatibility bridge and Android 14+ read-only DEX loading (`DexClassLoader`).
- **Media3 ExoPlayer** — Immersive landscape video player supporting HLS, DASH, MP4, forwarded HTTP headers (`Referer`, `User-Agent`, etc.), external `.srt`/`.vtt`/`.ass` subtitles, server/quality switching, playback speed (`0.5x`–`2.0x`), aspect ratio toggle, control lock, ±10s skip, and auto-next episode.
- **Watchlist & Continue Watching** — Local persistent My List, recent searches, and resume playback progress.

## Download

Download **`Scold.apk`** (Android 7.0+ / API 24+, ~27 MB):

- **[Direct Download — Scold.apk (v1.0.0)](https://github.com/riyazsk7/Scold/raw/main/releases/Scold.apk)**
- **SHA-256:** `61b02f6068834a183c1c4dee9ce9c0ec43fc4ff65fffd4352b27317955e0bbd3`

## Building from Source

Requires JDK 17+, Android SDK (`compileSdk 36`, `targetSdk 35`, `minSdk 24`), and Gradle 8.11.1+.

```bash
gradle assembleDebug
```

The built APK will be located at `app/build/outputs/apk/debug/app-debug.apk`.
