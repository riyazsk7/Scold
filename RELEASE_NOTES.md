## What's New in v3.31.0

### Player Source Scanning, Movie Playback & Anti-Buffering Auto Quality
- **Wait until scan completes before selecting source:** The player sidebar no longer highlights source #0 while scanning is still in progress; auto-selection waits for the full source scan to finish, then picks the best healthy source.
- **Fixed movies not playing after selecting a source:** Tapping any source or quality tier in the sidebar now clears `waitForAllSourcesBeforePlay`, resets `lastPreparedMediaKey`, and starts playback immediately. Pre-picked movie launches now explicitly enter `LOADED` state.
- **Advanced Anti-Buffering Auto (Recommended) selector:** Added `StreamUrlHelper.pickBestAutoStreamIndex(...)` which excludes failed and buffering streams, penalizes congested hosts and oversized remuxes, favors fast reliable CDNs and adaptive HLS/DASH, and respects Wi-Fi/mobile quality & data-saver settings. The buffering stall watchdog now tracks slow URLs (`bufferingStreamUrls`) and switches automatically even on default header mode.

### Player Sidebar & Up Next Redesign
- **Fixed Player Sidebar background glitch:** Isolated `PlayerOverlay` from the parent Home/Details `HazeState` and `LayerBackdrop` so hidden screen artwork never bleeds through the sidebar over the video player.
- **Removed the Reload button** from the Sources tab header (Image 1).
- **Redesigned the Up Next episode card:** Deduplicated labels like `"S1 E3 • S1E3"` → `"S1 E3"`, fixed low-contrast `"Play"` button text, added episode thumbnail preview, dismiss (`×`) button, auto-play countdown progress strip, and full support for all Appearance themes (`Liquid Glass` / `Solid`, Dark / Light / AMOLED, and accent palettes).

### Pull-to-Refresh & Search Filter Performance
- **Pull-to-refresh icon only shows when pulling:** Fixed `ScoldPullToRefresh` so initial/background loading on Home and Details never floats the spinner at the top of the screen unless the user pulls down to refresh.
- **Fixed Search Sort & Filter sheet lag:** Eliminated 35+ redundant nested `Haze` blur passes inside `DetailedSortFilterSheet` by isolating its inner environment and switching `FilterChipGroup` pills to fast GPU-free translucent theme chips.
