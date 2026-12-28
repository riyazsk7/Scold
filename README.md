# Scold

A simple, modern Netflix-inspired Android streaming app compatible with **CloudStream 3 repositories and `.cs3` extensions**.

> **Note:** Scold ships with no media or sources bundled. Add any CloudStream-compatible repository (`repo.json`, `plugins.json`, or community directory URL) to browse and install extensions.

## Features

- **Ultra-Realistic Liquid Glass & Fluid Appearance Theming** — Multi-layer optical glass with curved upper Fresnel crown sheen, internal bottom bounce caustic, crisp specular meniscus rim, opposing-corner cyan/violet micro chromatic dispersion, and a live **Glass Refraction** slider (`30%–150%`) inside **Appearance**. Configure **Liquid Glass / Frosted Glass / Solid**, **Obsidian / AMOLED / Midnight / Graphite** background styles (Dark & Light), **Gradients & Glow** On/Off, Dark/Light/System modes, Material You dynamic colors, 6 accent themes, font scaling, UI density, and reduced-motion awareness — applied uniformly across every screen, dialog, dock, and splash screen.
- **iOS 27 Sliding Liquid Glass Dock & Icon-Expand Transitions** — Drag/slide horizontally across the floating dock to scrub between **Home**, **Search**, and **Library** with elastic mercury droplet stretch and haptic ticks. Tabs expand directly out of their exact tapped dock icon (`Icon Expand`), with selectable **iOS 27 Slide**, **Liquid Morph**, and **Fade** modes, and **Settings** / **Repositories** / **Profile** expand out of the Settings gear icon. On Home, the top-left **Source Switcher** pill includes a **Manage Sources & Repositories** link; up to 12 real feeds per extension plus curated sections (**4K & Ultra HD**, **Trending Now**, **Latest Movies**, **TV Series & Shows**, **Anime & Animation**, **Top Rated**, **Live TV**, **Recently Added**, **More to Watch**, and dynamic genre rails) fill the screen. Clicking **View more >** on any section opens an in-Home **unlimited-scroll section page**.
- **Unlimited-Scroll Search & Detailed Sort/Filter** — Automatically paginates across all installed extension `mainPage` feeds as you scroll (with no artificial cap), plus a live **Sort & Filter** panel (replacing the old grid/list toggle) covering **Sort Order** (9 modes), **Content Type**, **Source/Provider**, **Catalog Feed**, **Video Quality**, **Minimum Rating**, **Release Year/Era**, and **dynamic Genres/Tags**, along with inline active filter chips, compact removable recent searches, and live search across all sources.
- **Instant Editorial Detail Page** — Full-bleed blurred ambient backdrop, zero blocking loading screen (opens immediately from preview artwork/metadata), stale-request cancellation, scroll-aware glass top bar, asymmetrical split-poster hero, official logo support, glass quick-stats strip, segmented tabs (`Overview` / `Episodes` / `Related`), season pills, cast cards, and a filterable stream selector sheet.
- **Full-Screen Cinematic Direct Play Loader & Live Source Picker** — Replaces the small loading popup with a full-screen launch screen featuring a blurred full-bleed background poster, rounded portrait poster hero, resume timestamp badge, live **Source / Quality / Size** telemetry (parsed from stream labels + async HTTP `HEAD` `Content-Length` probing), real-time discovered link streaming, and an expandable **Select Source** drawer that pauses auto-launch so you can pick any server, quality, format, or size.
- **Fast Direct Play & Sticky Source Locking** — Opens movies, series, and Continue Watching items directly with fast stream selection, persistent per-title source locks across app restarts and episodes, and a glass source-unavailable prompt when a locked source disappears.
- **All CloudStream Repositories** — Supports `repo.json`, direct `plugins.json` lists, GitHub repo/blob/raw links, shortcodes (`official`, `mega`, `phisher`, `csx`, `cnc`, `dogior`, `luna`), and `cloudstreamrepo://` / `scoldrepo://` deep links. Includes a progressive **All Repos** directory browser (`repos-db.json`), automatic `cdn.jsdelivr.net` mirror fallback, and DoH with automatic system DNS fallback.
- **Email Login, Security & Backup** — Sign in / create accounts by email to sync Watch History, My List, Recent Searches, and Settings. Supports optional user-configured Firebase Auth + Firestore REST sync or instant local email profiles protected with **PBKDF2-HMAC-SHA256** (100,000 iterations, constant-time comparison, automatic migration from legacy SHA-256) plus JSON Backup Export/Import.
- **Offline Downloads** — Background downloads for direct MP4/MKV streams (HTTP Range pause/resume) and HLS `.m3u8` streams (local segment download + offline playlist, header fallback on variant playlists and segments, encrypted HLS guard), custom User-Agent support, responsive cancellation, Wi-Fi-only guard, and a **Downloads** tab under **Library** with a Clear All confirmation dialog and offline playback.
- **Native `.cs3` Extension Engine** — Built against `com.github.recloudstream.cloudstream:library-android:v4.8.0` with full runtime compatibility bridges (`Plugin`, `CloudStreamApp`, `AcraApplication`, `CommonActivity`, and `DataStore`), ZIP/`manifest.json`/`classes.dex` validation before replacing installed extensions, Main-thread-first loading with IO fallback, Android 14+ unique read-only DEX loading (`DexClassLoader`), and complete versioned DEX/odex cache cleanup on uninstall.
- **Customizable Adaptive Video Player (Media3 ExoPlayer)** — Choose from **5 layout designs** (`Cinema Glass`, `Minimal Clean`, `Netflix Classic`, `Apple TV`, `Compact Pro`), **4 seek bar styles** (`Capsule White`, `Accent Glow`, `Thin Line`, `Segmented`), **3 button shapes** (`Circle`, `Rounded`, `Minimal`), **Controls Opacity**, **Center Play Size**, **Auto-Hide Timeout** (`2s–8s` / `Never`), and display toggles (**Title & Logo**, **Rating Badge**, **Live Source Pill**, **Time Remaining `-MM:SS`**, **Buffering Spinner**). Arrange all 11 action icons freely across **Top**, **Center**, **Bottom**, or **Hidden** with reordering and 6 quick presets inside **Settings → Video Player**, previewed live in an interactive 16:9 **Player Preview**. Includes **fixed Brightness & Volume sliders** (real initial system brightness, smooth float volume accumulator with `roundToInt()`, draggable vertical side sliders, On/Off toggles, and sensitivity slider), right-side split 6-tab menu panel (**Quality**, **Sources**, **Episodes**, **Subtitles**, **Audio**, **More**), real embedded audio track switching, pooled HTTP/2 streaming, deferred resume seek, stall watchdog, auto-retry & server fallback, external player forwarding, and brightness restoration on exit.
- **Comprehensive 11-Section Settings Hub** — Searchable drill-down grouped Settings with fluid spring transitions covering **Appearance** (with **Glass Refraction** slider), **Dock & Navigation** (live interactive preview & full geometry/animation controls), **Video Player** (live interactive 16:9 preview, 5 layouts, 3-section **Top / Center / Bottom** icon editor, **Brightness & Volume** slider toggles & sensitivity), **Streaming & Network**, **Downloads**, **Home Screen**, **Subtitles & Audio**, **Privacy**, **Notifications**, **Storage & Performance**, and **App & Extensions**.

## Download

Download **`Scold.apk`** (Android 7.0+ / API 24+, ~20 MB):

- **[Direct Download — Scold.apk (v2.9.0, build 18)](https://github.com/riyazsk7/Scold/raw/main/releases/Scold.apk)**
- **SHA-256 (Release):** `78cadf49d4eaaa6c433b8b356cacd0e216b5c7810d426c1f2ef3180eab7c14d5`
- **SHA-256 (Debug):** `c2dc6fd9585611efe0102a87102cfb42a46bbf3e13b3ffa70661617b73200f69`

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

