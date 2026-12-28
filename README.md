# Scold

A simple, modern Netflix-inspired Android streaming app compatible with **CloudStream 3 repositories and `.cs3` extensions**.

> **Note:** Scold ships with no media or sources bundled. Add any CloudStream-compatible repository (`repo.json`, `plugins.json`, or community directory URL) to browse and install extensions.

## Features

- **UI Surface Themes (`Liquid Glass`, `Frosted Glass`, `Solid`)** — Choose your preferred material live under **Settings → Appearance → UI Surface Theme** to transform panels, bars, pills, dialogs, backdrops, the floating dock, and player capsules instantly. Pairs with Dark/Light/System modes, Material You dynamic colors, 4 background styles, 6 accent themes, font scaling, UI density, reduced-motion awareness, and Android 12+ splash screen.
- **Floating Navigation & Dedicated Screens** — Exact 4-icon floating pill (**Home**, **Discover**, **Search**, **Library**) with a sliding raised circular indicator, plus a detached circular **Settings** gear button. On Home, the top floating header pairs a warm frosted **Source Switcher pill** with a **Profile / Sources double-pill**, over a full-bleed hero with middot genres and dash indicators, vertical **Keep watching** portrait cards (with inset progress bars & 3-line info), and pure **2:3** poster rails with top-left `4K` / `HD` quality badges.
- **Discover Hub with TMDB (Discover-only)** — Integrated single-header layout with **TMDB**, **Movies**, **Series**, **Anime**, and **Live TV** tabs. Bring your own free TMDB v3 API key (stored locally on device) to browse Trending, Popular Movies/TV, Top Rated, Anime, Coming Soon, and genre filters, preview details in a modal sheet, and jump straight into **Search in My Sources**. Extension-backed tabs continue working without a TMDB key.
- **Clean, Premium Search** — Source-scoped search with source count badge, focus-reactive floating search capsule with inline submit, provider filter chips, recent searches with individual remove buttons, a **From Your Catalog** preview strip, matching grid/list shimmer loaders, and toggleable **Poster Grid** / **Clean List** result views.
- **Instant Editorial Detail Page** — Full-bleed blurred ambient backdrop, zero blocking loading screen (opens immediately from preview artwork/metadata), stale-request cancellation, scroll-aware glass top bar, asymmetrical split-poster hero, official logo support, glass quick-stats strip, segmented tabs (`Overview` / `Episodes` / `Related`), season pills, cast cards, and a filterable stream selector sheet.
- **Full-Screen Cinematic Direct Play Loader & Live Source Picker** — Replaces the small loading popup with a full-screen launch screen featuring a blurred full-bleed background poster, rounded portrait poster hero, resume timestamp badge, live **Source / Quality / Size** telemetry (parsed from stream labels + async HTTP `HEAD` `Content-Length` probing), real-time discovered link streaming, and an expandable **Select Source** drawer that pauses auto-launch so you can pick any server, quality, format, or size.
- **Fast Direct Play & Sticky Source Locking** — Opens movies, series, and Continue Watching items directly with fast stream selection, persistent per-title source locks across app restarts and episodes, and a glass source-unavailable prompt when a locked source disappears.
- **All CloudStream Repositories** — Supports `repo.json`, direct `plugins.json` lists, GitHub repo/blob/raw links, shortcodes (`official`, `mega`, `phisher`, `csx`, `cnc`, `dogior`, `luna`), and `cloudstreamrepo://` / `scoldrepo://` deep links. Includes a progressive **All Repos** directory browser (`repos-db.json`), automatic `cdn.jsdelivr.net` mirror fallback, and DoH with automatic system DNS fallback.
- **Email Login, Security & Backup** — Sign in / create accounts by email to sync Watch History, My List, Recent Searches, and Settings. Supports optional user-configured Firebase Auth + Firestore REST sync or instant local email profiles protected with **PBKDF2-HMAC-SHA256** (100,000 iterations, constant-time comparison, automatic migration from legacy SHA-256) plus JSON Backup Export/Import.
- **Offline Downloads** — Background downloads for direct MP4/MKV streams (HTTP Range pause/resume) and HLS `.m3u8` streams (local segment download + offline playlist, header fallback on variant playlists and segments, encrypted HLS guard), custom User-Agent support, responsive cancellation, Wi-Fi-only guard, and a **Downloads** tab under **Library** with a Clear All confirmation dialog and offline playback.
- **Native `.cs3` Extension Engine** — Built against `com.github.recloudstream.cloudstream:library-android:v4.8.0` with full runtime compatibility bridges (`Plugin`, `CloudStreamApp`, `AcraApplication`, `CommonActivity`, and `DataStore`), ZIP/`manifest.json`/`classes.dex` validation before replacing installed extensions, Main-thread-first loading with IO fallback, Android 14+ unique read-only DEX loading (`DexClassLoader`), and complete versioned DEX/odex cache cleanup on uninstall.
- **Minimalist Adaptive Video Player (Media3 ExoPlayer)** — Floating title/logo capsule (Back + official logo/title + episode metadata + content-rating & quality badges), 5-icon top-right utility pill (**PiP**, **Aspect**, **Rotate**, **Lock**, **Next**), 3 translucent center playback circles, full-width white seek bar, bottom time pill + live green-dot source capsule + detached **Next** circle, and a **right-side split 6-tab menu panel** (**Quality**, **Sources**, **Episodes**, **Subtitles**, **Audio**, **More**) with warm cream active tab pill, grouped quality resolution list, real embedded audio track switching, pooled HTTP/2 streaming, deferred resume seek, stall watchdog, auto-retry & server fallback, external player forwarding, and brightness restoration on exit.
- **Comprehensive 10-Section Settings Hub** — Searchable drill-down grouped Settings covering **Appearance**, **Video Player**, **Streaming & Network**, **Downloads**, **Home Screen**, **Subtitles & Audio**, **Privacy**, **Notifications**, **Storage & Performance**, and **App & Extensions** with confirmation dialogs for destructive actions.

## Download

Download **`Scold.apk`** (Android 7.0+ / API 24+, ~20 MB):

- **[Direct Download — Scold.apk (v2.4.0, build 13)](https://github.com/riyazsk7/Scold/raw/main/releases/Scold.apk)**
- **SHA-256 (Release):** `a100bdfd708d4e955223568385d22d65c19c4ed31c1d1df54045da98045a78d4`
- **SHA-256 (Debug):** `6552192444368d63dfe13c8bff66d1d85923c9602abd25f8e034fe9775b78886`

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

