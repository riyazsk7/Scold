## What's New in v3.32.0

### Complete App-Wide Liquid Glass Redesign (`handset-store` Visual Language)
- **Typography & spatial grid:** Integrated `Plus Jakarta Sans`, `Space Grotesk`, and `JetBrains Mono` variable fonts with tabular numerals (`tnum`) for ratings, stats, download sizes, and playback clocks across every screen.
- **Unified geometric icon set (`ScoldIcons`):** Redesigned navigation, dock, player, header, episode, extension, and quick-action icons with crisp uniform `1.85dp` rounded geometric vector strokes.
- **120Hz stretchy motion & touch physics (`HandsetUiKit`):** Added `DampedDragAnimation` velocity squash-and-stretch springs, `InteractiveHighlight` finger-following specular light (Android 13+ AGSL `RuntimeShader` with translucent alpha fallback), staggered `Modifier.reveal` entrances, stretchy `ScoldLiquidToggle` switches, stretchy `ScoldLiquidSlider` sliders, and draggable `ScoldSegmentedTabs` sliding capsules.
- **Progressive frosted status-bar blur:** Added `ProgressiveStatusBarBlur` powered by Haze `1.7.2` `HazeProgressive.verticalGradient` (acyclic over Tier 1 `rootHazeState`).
- **Screen-by-screen polish:** Redesigned **Liquid Dock**, **Home**, **Details** (4-column `ScoldFactStrip` metric ledger + 4-column `ScoldActionTileGrid` + Horizontal/Vertical episode cards + Spoiler Shield), **Search**, **Library** (`Saved | History | Downloads` sliding capsule + `ScoldGlassDialog`), **Extensions** (`CS3 | Stremio | Discover` sliding capsule), **Profile Hub** (live stat strip), **Player** (Skip Intro pill, Boost speed badge, Pause Details card, Ends-at clock), and **Settings** (reorganized cleanly with zero duplicates).

### New Working Streaming Settings (curated from Zangetsu, streamlah & Euthopiar)
- **Motion & Tactility (Appearance):** Reduced Motion, Staggered List Animations, Global Haptic Feedback, Progressive Status-Bar Blur.
- **Details & Episodes (new section):** Details Layout Preset (`Poster Ledger` / `Classic` / `Key-Art Stage`), Episode Orientation (`Vertical` / `Horizontal`), Reverse Episodes by Default, Open Series on Episodes Tab, Hide Unwatched Spoilers.
- **Home & Search:** Content Discovery Region (`Auto`, `IN`, `US`, `GB`, `JP`, `KR`, `GLOBAL`), Search Suggestions & History Chips toggle.
- **Smart Playback Controls (Video Player):** Skip Intro Jump (`Off`, `60s`, `85s`, `90s`, `120s`), Hold-to-Boost Speed (`1.5x`–`3.0x`), End-Time Finish Clock (`Ends HH:MM`), Pause Details Overlay & Delay, Auto-Skip Outro Window, Still Watching Prompt, Skip Filler & Recap Episodes, Remember Brightness (2 hours), Dialogue Volume Boost (`LoudnessEnhancer`), Rewind Back-Buffer (`10s`–`120s`), and Show Raw Stream Names.
- **Caption Studio (Subtitles & Audio):** Font Family (`Sans`, `Display`, `Mono`, `Serif`), Edge Style (`None`, `Outline`, `Drop Shadow`, `Raised`, `Depressed`), Vertical Position (`Bottom`, `Elevated`, `Top`), and Bold Subtitles.
- **Download Queue (Downloads):** Max Concurrent Downloads (`1`–`4`) with automatic queued pump.
- **JVM safety & zero duplicates:** Nested all new preferences into `StreamingExtraSettings` (single field on `ScoldSettings`, staying strictly within the JVM 255-slot constructor limit) and verified **91/91** unique Settings search entries with zero duplicates.
