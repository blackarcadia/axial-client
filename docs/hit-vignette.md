# Hit Vignette

Available in the Visuals mod menu on Minecraft 1.21, 1.21.11, 26.1 and 26.2, with the supplied button artwork.

- Starts disabled, with red as the default colour and Pulse selected.
- Enable it from the mod card or configuration header. Configure offers colour, Pulse/Static animation, a preview and Reset.
- Damage activates the edge vignette only when the player's health is strictly below half their maximum health. Absorption damage can activate it through the native hurt timer even if health itself does not change.
- The overlay remains while below half health, clearing on recovery to half health, death, disconnect, world/player changes, or disabling the feature. Joining at low health alone does not activate it.
- Static opacity remains constant; Pulse varies smoothly every 1.4 seconds. The screen centre stays transparent.
- Hidden HUD and spectator mode suppress the overlay.
- Reset restores disabled/red/pulse defaults. Settings persist in `config/axial-cosmetics-hit-vignette.json`.

The alpha mask is a shared 256-pixel procedural radial gradient, tinted with the configured colour. Minecraft 1.21 scopes shader tint around the draw; newer versions use their native per-draw tint argument.

Automated checks cover the threshold, damage detection, health scaling, recovery, death/disconnect/player changes, invalid health, pulse/static output and configuration persistence. In-game visual testing remains pending.
