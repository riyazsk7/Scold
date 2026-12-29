# Scold

A simple, modern Netflix-inspired Android streaming app compatible with **CloudStream 3 repositories and `.cs3` extensions**.

> **Note:** Scold ships with no media or sources bundled. Add any CloudStream-compatible repository (`repo.json`, `plugins.json`, or community directory URL) to browse and install extensions.

## Features

- **Ultra-Realistic 5-Layer Liquid Glass Across All Pages** — Every screen (**Home**, **Search**, **Library**, **HomeSectionPage**, **Details**, **DirectPlayLoadingScreen**, **Player**, **Extensions**, **Profile**, **Settings**, dialogs, dock, and splash) renders 5-layer optical glass: curved upper Fresnel crown sheen, concentrated top specular meniscus arc, subtle lower internal lens depth, soft bottom bounce caustic, cyan/violet micro chromatic dispersion rim, and a diagonal refractive caustic light ribbon across the backdrop — all scaled live by the **Glass Refraction** slider (`30%–150%`). Configure **Liquid Glass / Frosted Glass / Solid**, **Obsidian / AMOLED / Midnight / Graphite** background styles (Dark & Light), **Gradients & Glow** On/Off, Dark/Light/System modes, Material You dynamic colors, 6 accent themes, font scaling, UI density, and reduced-motion awareness.
- **Immersive Customizable Home Screen & iOS 27 Sliding Dock** — Redesigned edge-to-edge **Home** with **3 Hero Styles** (`Cinematic`, `Editorial Card`, `Minimal`), **4 Hero Heights** (`Compact`, `Standard`, `Immersive`, `Full`), **4 Slide Indicators** (`Pill`, `Dash`, `Dots`, `Hidden`), metadata glass chips, synopsis, **Watch Now / + Watchlist / Info** glass buttons, **Wide Backdrop** / **Portrait** Keep Watching rail, optional **Your Watchlist** rail, **4 Section Header Styles** (`Accent Bar`, `Classic`, `Pill`, `Minimal`), **3 Card Styles** (`Poster 2:3`, `Backdrop 16:9`, `Square`), **3 Card Sizes**, custom corner radius (`8–24 dp`), **Title Position** (`Below`, `Overlay`, `Hidden`), toggleable **Quality / Rating / Source / Year** badges, **Top-10 Rank Numbers**, floating **Source Switcher** (with **Manage Sources & Repositories**) + optional **Quick Search** shortcut, and **unlimited-scroll section pages** (**View more >**). All paired with the **iOS 27 Sliding Liquid Glass Dock** (`Home`, `Search`, `Library` + optional Settings gear) and `Icon Expand` / `iOS 27 Slide` / `Fade` transitions.
- **Unlimited-Scroll Search & Detailed Sort/Filter** — Automatically paginates across all installed extension `mainPage` feeds as you scroll (with no artificial cap), plus a live **Sort & Filter** panel (replacing the old grid/list toggle) covering **Sort Order** (9 modes), **Content Type**, **Source/Provider**, **Catalog Feed**, **Video Quality**, **Minimum Rating**, **Release Year/Era**, and **dynamic Genres/Tags**, along with inline active filter chips, compact removable recent searches, and live search across all sources.
- **Instant Liquid Glass Detail Page & Cast Profiles** — Opens instantly from an in-memory 64-entry LRU cache with preview metadata seeding and parallel enrichment — **Watch Now**, **Choose Source**, and **Download** stay immediately tappable (no disabled `"Loading…"` wall), accompanied only by a subtle non-blocking shimmer line during background sync. Upgraded with 5-layer Liquid Glass optics, full-bleed blurred backdrop, floating bevel poster, **fixed transparent Title PNG logos** (`ScoldLogoImage` with zero background fill + styled text fallback, also applied in the Video Player), streamlined hero year metadata, clean glass quick-stats strip (`Rating`, `Year`, `Runtime`/`Episodes`), `Overview | Episodes | Related` segmented tabs, horizontal **Cast photo rail** in Overview with real actor portraits & character roles, and a full-screen **Cast Profile** overlay featuring biography, birth/origin details, stats, **Watch Now on Scold** extension matches, and filterable complete **Movies & Series** filmography powered by Cinemeta, MetaHub, TVmaze, Wikipedia, Wikidata, and installed `.cs3` extensions.
- **Clean Download & Select Source Sheets (`StreamPickerSheet.kt`)** — Theme-adaptive bottom sheets for both **Choose Stream to Download** and **Select Source** matching the Player Sidebar aesthetic with dedicated **Quality**, **Size**, and **Format** icon labels, live async HTTP `HEAD` size probing, **Quality & Size sorting** (`↓`/`↑` toggle), codec/HDR micro tags, and a dedicated **Direct** category filter & grouped **Direct** / **Adaptive (HLS / DASH)** section headers.
- **Clean Horizontal Full-Screen Poster Loading Screen** — Redesigned full-bleed edge-to-edge poster launch screen (`DirectPlayLoadingScreen.kt`) with transparent Title PNG support, minimal floating top bar, sleek horizontal bottom glass dock displaying inline **Source • Quality • Size • Resume** icon chips, slim animated shimmer line, and expandable **Select Source** drawer — shown automatically when watching a title for the first time, or anytime by **holding (long-pressing) the Play / Resume button**.
- **Atomic Temp-File Source Persistence & Seamless Resume / Episode Switching** — Stores ALL selected data (source key, host family, quality, format, size, episode state, subtitle/audio/speed/aspect preferences, and resume progress) inside a crash-safe atomic temp file (`cacheDir/scold_selected_data.tmp`, protected during temp cache cleanup). **Resume**, **Continue Watching**, and **Episode Changes** skip the first-time loading screen and automatically play your **exact previously selected source** using bracket-safe host+quality matching (with extended `6.5s` wait timeout and zero global cross-show pollution).
- **All CloudStream Repositories** — Supports `repo.json`, direct `plugins.json` lists, GitHub repo/blob/raw links, shortcodes (`official`, `mega`, `phisher`, `csx`, `cnc`, `dogior`, `luna`), and `cloudstreamrepo://` / `scoldrepo://` deep links. Includes a progressive **All Repos** directory browser (`repos-db.json`), automatic `cdn.jsdelivr.net` mirror fallback, and DoH with automatic system DNS fallback.
- **Google Sign-In & Drive App Data Sync** — Removed the manual Firebase Cloud Sync setup panel and replaced it with **Google Sign-In (`play-services-auth`)** storing ALL user data (**Watch History, My List, Recent Searches, Repositories, Saved Per-Title Sources & Preferences, Installed Plugin metadata, and Settings**) privately inside the signed-in user's Google Drive **`appDataFolder`** (`scold_sync.json`). Also includes **offline PBKDF2-HMAC-SHA256 local email profiles** (100,000 iterations, constant-time comparison) and **JSON Backup Export/Import**. *(To activate cross-device Google Sign-In in your build, enable **Google Drive API** and create an Android OAuth 2.0 Client ID in Google Cloud Console for package `com.scold.app` and SHA-1 `8F:E6:0E:1F:9B:32:AC:1C:6F:67:DB:51:91:B6:DB:DA:17:AD:D1:FA`.)*
- **Offline Downloads** — Background downloads for direct MP4/MKV streams (HTTP Range pause/resume) and HLS `.m3u8` streams (local segment download + offline playlist, header fallback on variant playlists and segments, encrypted HLS guard), Pixeldrain `/u/` → `/api/file/` normalization, cookie-free HTTP/1.1 + media-player UA fallback, official Pixeldrain mirror domain fallback, accurate HTTP 403 error diagnosis (rate-limit/Cloudflare/hotlink), custom User-Agent support, responsive cancellation, Wi-Fi-only guard, and a **Downloads** tab under **Library** with a Clear All confirmation dialog and offline playback.
- **Native `.cs3` Extension Engine** — Built against `com.github.recloudstream.cloudstream:library-android:v4.8.0` with full runtime compatibility bridges (`Plugin`, `CloudStreamApp`, `AcraApplication`, `CommonActivity`, and `DataStore`), ZIP/`manifest.json`/`classes.dex` validation before replacing installed extensions, Main-thread-first loading with IO fallback, Android 14+ unique read-only DEX loading (`DexClassLoader`), and complete versioned DEX/odex cache cleanup on uninstall.
- **Customizable Adaptive Video Player (Media3 ExoPlayer + Bundled FFmpeg Audio)** — Bundled with `org.jellyfin.media3:media3-ffmpeg-decoder` (`libffmpegJNI.so`) for smooth software decoding of **E-AC3 (Dolby Digital Plus), AC3, DTS, and TrueHD** audio tracks, automatic audio-track fallback switching, **smart HTTP 403 diagnosis & auto-failover** (1-byte Range probe distinguishes Pixeldrain rate-limit/captcha JSON & Cloudflare challenges to skip slow retries immediately; otherwise tries cookie-free HTTP/1.1, media-player UA `VLC/3.0.20`, native Android `DefaultHttpDataSource`, and official Pixeldrain mirrors `pixeldrain.com` / `.net` / `pixeldra.in`, then auto-switches to the next working server and updates your saved source automatically so dead 403 sources stop repeating!), play-state-gated buffering stall indicator (visible even when controls auto-hide), PiP-safe UI hiding, concise readable error messages, and a scrollable landscape-safe error card. Choose from **4 layout designs** (`Cinema Glass`, `Minimal Clean`, `Netflix Classic`, `Apple TV`), **4 seek bar styles** (`Capsule White`, `Accent Glow`, `Thin Line`, `Segmented`), **Controls Opacity**, **Center Play Size**, **Auto-Hide Timeout** (`2s–8s` / `Never`), and display toggles (**Title & Logo**, **Rating Badge**, **Live Source Pill**, **Time Remaining `-MM:SS`**, **Buffering Spinner**). Arrange all 11 action icons freely across **Top**, **Bottom**, or **Hidden** with reordering and 5 quick presets inside **Settings → Video Player**, previewed live in an interactive 16:9 **Player Preview**. Includes **fixed Brightness & Volume sliders**, a **theme-adaptive floating Player Sidebar** (`PlayerSidebar.kt`) with 6 tabs (**Quality**, **Sources**, **Episodes**, **Subtitles**, **Audio**, **More**), **Sources categories** with **grouped section headers**, **Quality & Size icon labels** (with live async HTTP `HEAD` size probing), and smart codec/HDR/audio tags (`HDR`, `10-bit`, `HEVC`, `WEB-DL`, `DDP`, `AAC`, `Dual Audio`).
- **Grouped White-Icon Settings Hub & Premium About** — Organized into **PERSONALIZE** (`Appearance`, `Dock & Navigation`, `Home Screen`), **PLAYBACK & MEDIA** (`Video Player`, `Subtitles & Audio`, `Streaming & Network`, `Downloads`), and **SYSTEM & DATA** (`Privacy`, `Notifications`, `Storage & Performance`, `About & Extensions`) with crisp **white icons** inside dark translucent glass badges, live **Home** / **Dock** / **Player** previews, and a redesigned **About Scold** hero card featuring a glowing glass emblem, version/build pill, 4-tile live stats strip (`Sources`, `Plugins`, `Android`, `Theme`), **Updates / GitHub / Diagnostics** buttons, and grouped **Legal & Credits**.

## Download

Download **`Scold.apk`** (Android 7.0+ / API 24+, ~26 MB):

- **[Direct Download — Scold.apk (v3.7.0, build 28)](https://github.com/riyazsk7/Scold/raw/main/releases/Scold.apk)**
- **SHA-256 (Release):** `2d8616f8912afa5afada5d1abc70c91626d72764278ed2e9ae1f048ae1580894`
- **SHA-256 (Debug):** `69de968a7173b79564655f90966afe50ab41dd195af38223415fe7a68ba70f8c`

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

