## What's New in v3.27.0

### Faster Startup & Smoother Performance
- **Fixed multi-second startup freeze & lag:** Parallelized all initial `ScoldStore` reads in `ScoldViewModel.init`, moved CS3 DEX extraction and `DexClassLoader` initialization outside the global `loadMutex`, and loaded enabled extensions concurrently (bounded to 4 at a time).
- **Higher network throughput for source discovery:** Added a dedicated high-concurrency OkHttp `Dispatcher` (`128` max requests, `16` per host) and larger `ConnectionPool` (`24` connections) so parallel extractors no longer queue behind OkHttp's default 5-per-host cap.

### Complete & Fast Source Loading
- **Load all sources before starting playback:** Player now waits for all available sources to finish loading (without competing HEAD size probes stealing bandwidth during discovery), then starts playback with the complete source list.
- **No more hidden or dropped sources:** Normalized protocol-relative (`//...`) URLs, accepted `content://` URIs in `MediaRepository.loadLinks`, increased discovery window to `30s`, and removed the 6-host chip cap in both the Player Sidebar and Stream/Download Picker sheet.

### Player Fixes
- **Hidden loading status pill:** Hid the centered `"Found X sources · loading more..."` pill below the spinner while keeping the underlying state and code intact so it can be re-enabled anytime.
- **Fixed stuck `"Server error (500) — retrying cleanly..."` screen:** HTTP `500/502/503/504` now fails over immediately to the next working server whenever alternatives exist, and the buffering watchdog auto-fails over after `10s` if a fallback retry stalls.

### TMDB Home Catalog
- **Replaced Movie Database (IMDb/Cinemeta) with TMDB (The Movie Database):** Added a crisp TMDB vector logo icon (`ic_tmdb_logo.xml`) above all providers in the Home Switch Source popup, automatically migrating any saved `"Movie Database"` selection to `"TMDB"`.
- **Official TMDB v3/v4 API support:** Fetches trending movies, TV shows, now playing, top rated, popular series, action, sci-fi, and animation rails via your free TMDB v3 API key or v4 Bearer token (**Settings → Home Screen → TMDB API Key / Token**). Tapping any TMDB title searches your active extensions using strict `TitleMatcher`.
