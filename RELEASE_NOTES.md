## What's New in v3.28.0

### Startup Stability & Maximum Speed
- **Smoother app launch:** Deferred background extension initialization by `450ms` after the first frame renders, switched plugin `load()` calls off `Dispatchers.Main.immediate`, and lowered concurrent startup load pressure (`Semaphore(3)` with short yield) to prevent freezes and crashes on open.
- **Faster playback & downloads:** Added dedicated high-concurrency OkHttp dispatchers (`64` max requests, `16` per host) for streaming and downloads, configured ExoPlayer with a high initial bandwidth estimate (`50 Mbps`) and fast-start buffering (`800ms`–`1400ms`), upgraded direct downloads to **4-way parallel HTTP Range chunks** (`256 KB` buffers when supported, with seamless single-stream fallback), and upgraded HLS downloads to **6-way parallel segment fetching**.

### Smart Source Loading, Caching & Reload Dedupe
- **Sticky source starts first:** Player now starts streaming immediately as soon as the previously selected source is found during scanning, while continuing to scan remaining sources in the background. When no sticky source is saved, it scans all sources first before starting playback.
- **Session source cache:** Loaded sources for **Select Source** and **Choose Stream to Download** stay cached in memory until the app closes so reopening tabs is instant.
- **No duplicate reload entries:** Reloading sources in the Player Sidebar now uses canonical stream deduplication (collapsing identical entries like `Vidtube DUB 480p` even when CDN tokens rotate) and displays **"All sources loaded"** when no new sources are found.
- **Faster source switching:** Player switches the active stream immediately before asynchronously saving watch progress.

### Player, Details & Batch Download Fixes
- **Reliable seeking:** Extended the seek lock window to `3.5s` and removed forced CBR seeking on unknown-length streams so slow HTTP seeks no longer snap back to `0:00`.
- **Cleaner Details & Player UI:** Hid non-playable episodes (empty link data) across Details and Batch Download, switched Details hero title to PNG logo only (no text fallback), and hid the **Episodes** icon/tab in the Player and Player Sidebar when playing movies.
- **Accurate Batch Download options & size:** "Quality for All Episodes" now shows only qualities actually detected in the scanned source (no hardcoded `4K/1080p/720p/480p`), probes real HTTP sizes to display an accurate estimated total size, and remembers selected quality/source/filter/sort preferences across sessions and episodes.

### TMDB Icon & Browser Connect
- **Fixed Home pill TMDB icon:** Displays the crisp `ic_tmdb_logo` badge inside the Home top source pill instead of `TMD` text.
- **Browser-first TMDB connection:** Added **Connect via Browser** (`scold://tmdb-auth` deep link callback) as the primary option in **Settings → Home Screen → TMDB Connection**, with API key / v4 Read Access Token kept right below as Option 2.
