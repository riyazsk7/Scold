## What's New in v3.26.0

### Player Stability, Seeking & Performance
- **Fixed "Seeking is not supported for this stream" on VOD sources:** Seeking now works across MP4, MKV, TS, HLS, and DASH VOD streams even when ExoPlayer transiently reports non-seekable metadata, backed by constant-bitrate and edit-list-tolerant extractors.
- **Fixed HTTP 500 & "Unexpected runtime error" crashes:** Added retry-once clean fallback and automatic server failover for HTTP 500/5xx (including `ts.fuckingfast.net`), 400/408/451, and unexpected runtime errors, plus clearer error diagnostics.
- **Faster stream start & smoother slow-network buffering:** Movies and initial plays start immediately on the first resolved stream while remaining sources keep populating live in the sidebar. Tuned `DefaultLoadControl` with larger smooth buffers and a 15-second back-buffer for instant backward seeks.
- **Player Sidebar Reload icon:** Added a Refresh button in the Sources tab header (next to Sort and Close) to reload remaining sources without interrupting or resetting the current playback position.

### Home Catalog, Source Persistence & Matching
- **Fixed Home launch empty-state glitch:** Shows a clean loading shimmer instead of flashing the empty-repos onboarding screen while cached catalogs and extensions initialize.
- **Movie Database source option:** Added **Movie Database** (IMDb / Cinemeta public catalog) at the top of the Home Switch Source popup above all providers.
- **Persistent Home source & Default Source setting:** Closing and reopening Scold now preserves your selected Home source until you change it. Added a **Default Source** selector in Settings → Home Screen.
- **Fixed Details Switch Source picking wrong movies:** Replaced loose title matching with strict title, year, and type scoring (`TitleMatcher`). When a title isn't found on the target provider, Scold clearly reports it instead of opening an unrelated movie.

### Downloads & Offline Player
- **Offline episode switching:** Playing a downloaded series now loads all completed downloaded episodes into the player sidebar and enables Next Episode / Up Next offline.
- **Offline watch history & resume:** Downloaded movies and episodes now save and restore watch progress through the centralized `WatchProgressRepository`.
- **Online streaming options inside offline player:** Added **Load Online Sources** in the offline player sidebar to fetch and switch to online streams and subtitles without leaving playback.
- **More reliable downloads:** Added HTTP 5xx retries, 3-attempt HLS segment retries with backoff, and missing-file checks before skipping completed downloads.

### CS3 Extensions
- **Fixed `AK47SportsProvider` cast error:** Passed the live `AppCompatActivity` context (`CommonActivity.activity`) during plugin initialization instead of the `Application` context.
- **Fixed Extensions download freeze & crash:** Bounded plugin download timeouts, stabilized Compose list keys, prevented double-tap install races, deduplicated installed entries, and guarded plugin loading cleanup.
