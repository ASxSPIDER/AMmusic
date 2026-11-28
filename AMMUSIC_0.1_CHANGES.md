# AMmusic 0.1 — current redesign pass

This source tree was reconstructed from the five latest project archives supplied for the redesign:
`app.rar`, `feature.rar`, `core.rar`, `data.rar`, and `New folder.rar`.

## Changes in this pass

- Added a short branded AMmusic startup handoff to replace the plain black first frame.
  - Uses the existing AMmusic launcher artwork.
  - Uses a restrained purple/cyan glow and glass-like logo tile.
  - Adapts to the resolved light/dark Compose theme.
  - Fades out after a short ~0.8 s presentation.
  - Does not gate playback, networking, or the background media service.
  - The activity window now has a branded drawable starting background so the first frame is not black.
- Set the public app version to **0.1** while keeping the existing version code (`161`) to avoid disturbing update/state integrations.
- Polished Settings > About:
  - Added an AMmusic product description.
  - Added an explicit source/acknowledgements entry.
  - Version fallback is now `0.1`.
- Restored the GPL-3.0 `LICENSE` and added an accurate `NOTICE.md` explaining the AMmusic/Stash relationship and retained third-party notices.

## Existing redesign preserved

The source already contains the larger Liquid Glass work from the supplied project, including the glass chrome, light/dark palettes, ambient/album-aware visuals, and the redesigned Now Playing/Home/Settings components. This pass is layered on top of that source rather than replacing those systems.

## Validation

- Changed Android XML resources were parsed successfully.
- Resource references for the new splash and startup UI were checked.
- A full Gradle compile could not be run in this environment because the Gradle wrapper distribution is not cached here and outbound access to `services.gradle.org` is unavailable. The final compile should therefore be done on the Windows development machine with the project's existing Android/Gradle setup.
