## What's New in v3.34.0

### Player Seeking, Buffering, Lock & Source Sorting
- **HTTP Range seeking fix:** Forced explicit `Accept-Encoding: identity` on both player OkHttp clients (`playerHttpClient` and `playerFallbackHttpClient`) and removed `setConstantBitrateSeekingAlwaysEnabled(true)` so CDNs return `206 Partial Content` on seeks instead of `200 OK` resets to `0:00`.
- **Faster start & buffering recovery:** Tuned `DefaultLoadControl` buffer durations (`Balanced`: `18s/95s/750ms/1.5s`, `Smooth`: `30s/130s/1s/2.2s`), switched to `SeekParameters.DEFAULT`, and tightened player HTTP connect/read timeouts (`<=14s` connect / `+20s` read).
- **Best source shown first:** Default sort across all `PlayerSidebar` Sources tabs now ranks working/non-buffering servers first, then highest quality tier, format reliability (`Direct` > `HLS` > `DASH`), and largest valid file size.
- **Lock pill animation, auto-hide & vignette removal:** Kept the Lock button anchored in place at `CenterEnd`, animating smoothly from a circular icon into the `"Tap to unlock"` pill, removing the dark gradient vignette while locked, and auto-hiding after `2.5s`.
- **Animated modern Player icons:** Added spring Play ↔ Pause morph (`AnimatedContent`) and `360°` spin-kick animations on `-10s`/`+10s` skip buttons.

### Popups, Details Performance & Theme Consistency
- **Long-press popups everywhere:** Added `onLongClick` support to `MediaPosterCard` and wired `PosterQuickActionsModal` onto **Search** posters and **Details → Related** posters (alongside Home).
- **Details speed & PNG logo loading:** Removed the redundant second full-width `Offscreen` `BlendMode.DstIn` continuation image on the Details hero; seeded Details immediately with poster/title while prefetching the resolved PNG `logoUrl` before emitting state so PNG titles load alongside posters.
- **Full Appearance theme adaptation:** Updated the Details `4K HDHUB ↓` provider badge pill, Home header source switcher pill, and both Home Hero CTA button rows (`Watch Now`, `+`, `i`) to adapt across all surface styles, accents, gradients, and Light/Dark/AMOLED modes.
- **Removed white square around Dock Settings gear:** Replaced the detached gear `Surface` with a `CircleShape`-clipped `Box` using shape-aware `liquidPress`, eliminating the square translucent box behind the gear icon.

### Extensions, TMDB Browser Connect, Animated Dock & New Styles
- **TMDB Connection inside Settings → Extensions:** Added the TMDB Connection card inside `Extensions` with primary browser sign-in button and optional API key/v4 token input.
- **Auto-update sources toggle:** Added a working **Auto-update sources** toggle in `Extension Settings` (`StreamingExtraSettings.autoUpdateSources`) that quietly downloads and reloads newer `.cs3` source updates on launch.
- **Animated modern Dock icons:** Added spring bounce/lift/tilt animations for active tabs and a smooth `90°` spring spin on the Settings gear button.
- **More unique Hero & Dock styles:** Exposed `Spotlight Fade`, `Poster Split`, `Magazine Banner`, `Neon Frame`, and `Glass Card` Hero styles, plus `Neon Rail`, `Orbital Island`, and `Crystal Notch` Dock styles in Settings.
