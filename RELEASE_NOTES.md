## What's New in v3.33.0

### Theme & Visual Fixes
- **Long-press quick action popup:** Replaced hardcoded dark/amber colors in `PosterQuickActionsModal` and `KeepWatchingQuickActionsModal` with full `ScoldColors` + `unifiedGlassSurface` theming so every Appearance theme, surface style, accent, gradient, and Light/Dark/AMOLED mode applies accurately.
- **Sliding capsule tabs (Home & Library):** Unified `HomeCategorySlidingPill` (`Movies | Anime | Series`) with Library's raised frosted-glass sliding capsule design (`ScoldSegmentedTabs`), including stretchy motion, crisp top rim, and full Appearance theme adaptation across both pills.
- **Home header above status-bar blur:** Tightened `ProgressiveStatusBarBlur` (`extraHeight = 4.dp`) so the Home brand icon and active source pill remain crisp and unblurred.
- **Action tile white halo fix:** Clipped `Modifier.liquidPress(shape = ...)` strictly inside each tile, pill, and circle button shape so the specular touch highlight never bleeds outside rounded borders.
- **Search bar tint fix:** Removed the pale focused wash from `SearchScreen`'s `LiquidGlassPanel` and replaced it with a subtle accent focus border.
- **Cleaner player UI:** Removed the `"Saved source: ..."` toast pill shown after selecting a stream.

### Player & Episode Fixes
- **Manual source lock & Quality isolation:** Manually selecting a source in the player sidebar now locks that source against scan-completion auto-picks, buffering-stall watchdogs, and error auto-failover. The Quality tab no longer highlights or overrides a manually locked source, and clearly indicates when a manual source is locked.
- **Full sidebar theming:** Applied explicit theme-adaptive fill and border opacity across `PlayerSidebar` panels for `Liquid Glass`, `Frosted Glass`, `Soft Glass`, `Smoky Glass`, `Solid`, Light, Dark, and AMOLED modes.
- **Pause overlay fix:** The `PAUSED` details card now appears only when a loaded video (`STATE_READY` with a rendered frame or non-zero position) is genuinely paused by the user—never on a black loading screen at `0:00`.
- **Background playback fix:** Added a lifecycle observer in `PlayerScreen` so minimizing the app or locking the screen outside PiP pauses playback and saves progress immediately.
- **Seeking reliability:** Enabled `SeekParameters.CLOSEST_SYNC`, `DefaultExtractorsFactory.setConstantBitrateSeekingAlwaysEnabled(true)`, and an extended `5s` seek-lock window so seeks stop jumping back to `0:00` on stubborn streams.
- **Hide non-playable episodes:** Filtered archive files (`.zip`, `.rar`, `.7z`, `.torrent`, subtitles), season packs, and raw release-dump entries (e.g., `S01 - Dark S01 2160p NF WEB-DL SDR 10bit HEVC`) out of the Details episode list via `StreamUrlHelper.isPlayableEpisode`.

### Performance Optimization (Low-End Devices)
- **Fixed low-end device detection:** Called `detectLowEndDevice()` in `ScoldApp.onCreate()` (previously unused) so devices with <=4.6GB RAM, <=4 cores, or `isLowRamDevice` automatically throttle AGSL refraction, dispersion, and blur radius.
- **Faster glass & Details scrolling:** Skipped `AndroidRuntimeShader`, outer shadows, and inner sheen passes on `PERFORMANCE`/`BATTERY_SAVER` profiles; removed an unused extra `HazeState` recording wrapper around Details' `LazyColumn`; and replaced per-episode `LiquidGlassPanel` blur passes with lightweight theme-adaptive translucent card surfaces.
