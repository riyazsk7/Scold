## What's New in v3.29.0

### Unified AndroidLiquidGlass + Haze Design System
- **Integrated `Kyant0/AndroidLiquidGlass` (`io.github.kyant0:backdrop:1.0.4`) + `chrisbanes/haze` (`dev.chrisbanes.haze:haze:1.7.2`, `haze-materials:1.7.2`):** Upgraded Compose BOM to `2026.01.01` and unified both open-source engines inside a single `GlassSystem.kt` architecture with **zero duplicate blur passes**.
- **Real optical refraction + real-time background blur:**
  - Focal floating chrome (`LiquidGlassDock`, detached Settings button, `GlassCircleButton`, `Dynamic Island` toast pill, floating dialogs `AddRepoDialog` / `AddStremioAddonDialog` / `Source Unavailable`, and selected pills) renders via **`AndroidLiquidGlass` (`drawBackdrop`)** on Android 13+ with AGSL `lens()` refraction, `vibrancy()`, `blur()`, `HighlightStyle.Default`, `Shadow`, and `InnerShadow`.
  - Panels, bars, cards, sheets, sidebars, and modal scrims (`LiquidGlassPanel`, `LiquidGlassPill`, `LiquidModalBackdrop`, `DetailsScreen` artwork layers, `StreamPickerBottomSheet`, `BatchEpisodeDownloadSheet`, `PlayerSidebar`, etc.) render real-time background blur via **`Haze` (`hazeEffect` / `hazeSource`)**, cleanly clipping rounded corners so only the background behind glass blurs—never foreground text or icons.
  - Graceful fallback to crisp multi-layer translucent glass on older Android versions (`< API 31`) or when blur is turned off.

### 4 Performance Profiles & Live Settings Controls
- Added a dedicated **Liquid Glass & Haze Engine** section inside **Settings → Appearance** with a live dual-engine preview (`LiquidGlassLivePreview`):
  - **Performance profiles:** `High Quality` (AGSL dispersion + full-res Haze blur), `Balanced` (AGSL lens + `65%` Haze scale), `Performance` (`45%` Haze scale, no AGSL shader), and `Battery Saver` (zero GPU blur passes).
  - **Persistent live controls:** Enable/Disable Liquid Glass, Background Blur (Haze) toggle, Battery Saver toggle, Glass Theme (`Auto` / `Light` / `Dark`), Blur Intensity, Transparency, Tint Strength, Border Intensity, Highlight Intensity, Shadow Intensity, Corner Radius, Animation Duration, and Animation Intensity.
- All changes apply live across the app without recreating activities and persist automatically via `ScoldStore`.
