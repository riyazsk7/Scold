## What's New in v3.30.0

### Crash-Free Liquid Glass + Haze Architecture (Fixed Every Tab, Page & Popup)
- **Eliminated cyclic `GraphicsLayer` crashes:** Separated background capture into a strictly acyclic **Two-Tier DAG** across `MainActivity`, `DetailsScreen`, `HomeScreen`, `SearchScreen`, `CastProfileScreen`, and the `Repositories` / `Profile` / `Settings` overlays so no glass composable ever reads a `HazeState` or `LayerBackdrop` that wraps itself.
- **Working real-time Haze blur everywhere:** Floating dock, toast pills, Settings/Extensions/Profile cards, Details top bar & Switch Source popup, Home Source Switcher / Quick-Actions modals, and Search Filter/Sort sheet now blur live content behind them smoothly with zero recursion.
- **Hardened `drawBackdrop` shader safety:** Added minimum-dimension guards, clamped AGSL `lens()` radii and `blurPx`, removed duplicate shadows/clips, and eliminated per-pill/per-button `RuntimeShader` allocations.

### Extreme Performance Optimization (Low-End Device Ready)
- Automatic **low-end device detection** (`isLowRamDevice`, RAM `<= 4.6 GB`, or `<= 4` CPU cores) auto-throttles `High Quality`/`Balanced` to the lightweight `Performance` glass profile (max `18dp` blur, zero AGSL lens shaders, zero noise pass) and scales Coil memory/disk caches (`14%` RAM / `150 MB` disk on low-end vs `22%` / `250 MB` standard).
- Eliminated per-card `animateFloatAsState` / `animateDpAsState` allocations in scrolling lists and capped modal backdrop blur & input scale (`0.35–0.75`).

### Synchronized Title PNG + Poster & Source-Filtered Home Hero Banner
- **Title PNG loads simultaneously with poster:** `ScoldLogoImage` now uses explicit memory/disk cache keys with zero crossfade delay; `ScoldViewModel` carries cached hero logos immediately into Movie Details and prefetches hero backdrops and title PNGs together.
- **Selected-source Home hero banner + Settings toggle:** The Home hero banner now shows only the selected source's banners by default. Added **Settings → Home Screen → Hero Banner → All Sources Banner** to opt into banners from all sources.

### Streamlined Settings UI Cleanup
- **UI Surface Theme:** Kept **Liquid Glass** and **Solid** (removed `Soft Glass`, `Smoky Glass`, and `Frosted Glass`, auto-migrating legacy saved values to `Liquid Glass`).
- Removed the **Background Image** settings card and backdrop layer.
- Removed **Gradients**, **Glow & Ambient**, **Glow Intensity**, **Glow Spread Area**, and **Optical Sheen** toggles/sliders from Theme & Palette.
- Removed the duplicate **Glass Refraction** slider above Liquid Glass & Haze Engine.
- Removed the **Email Cloud Account / Setup Needed / Configure Firebase Cloud Sync / Open Email Sign In** setup block from Account & Cloud Sync (kept Auto-sync, Export File, and Import File).
- Removed **ColorOS Fluid** and **ColorOS Pill** from Video Player Seek Bar Styles (auto-migrating legacy values to `Frosted Glass`).
