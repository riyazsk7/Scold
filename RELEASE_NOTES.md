## What's New in v3.36.0

### Home Hold-Poster Popup Fix
- **Fixed misplaced `AnimatedVisibility` brace in `HomeScreen.kt`:** Both `KeepWatchingOptionsModal` and `PosterQuickActionsModal` were accidentally nested inside `AnimatedVisibility(visible = providerMenuExpanded)`, so holding any Home section poster, hero banner, or Keep Watching card never composed the popup unless the Switch Source dialog was already open. Moved the closing brace up so Home hold popups now always display above all content and navigation chrome.

### Movies4u & MKV Seeking Fixes
- **Recursive MKV `SeekHead` / rear-`Cues` extractor (`UpdatedMatroskaExtractor` + `ScoldExtractorsFactory`):** Integrated CloudStream's Media3-compatible `UpdatedMatroskaExtractor` (Apache-2.0, fixes recursive `SeekHead` traversal) so MKV streams from **Movies4u**, HubCloud, FSL, Pixeldrain, and other providers whose `Cues` index sits behind chained `SeekHead` elements at the end of the file now build a valid seek map instead of reporting unseekable or restarting from `0:00`.
- **Eliminated premature `"This server doesn't support seeking"` false positives:**
  - `StreamUrlHelper.isRangeResponseSeekable` no longer rejects progressive streams solely because the initial `GET` (`position == 0`) sent `Accept-Ranges: none`, since some CDN proxies still honor real `Range: bytes=N-` seek requests.
  - Added `Content-Type` awareness (`mpegurl`, `m3u8`, `dash+xml`, `text/plain`) so extensionless adaptive playlists are never misclassified as non-seekable progressive downloads.
  - Updated `MediaRepository` `ExtractorLink` mapping to use `StreamUrlHelper.isHlsStreamUrl` / `isDashStreamUrl`, and treated `exoPlayer.currentManifest != null` as adaptive inside `PlayerScreen.computeIsStreamSeekable()`.
