# Cosmetic changes in replays

New recordings embed `axial/cosmetics-v1.json` in the Replay Mod archive. The
track stores complete cape, aura and accessory loadouts for each loaded player,
including explicit empty/off states. It captures the local player's wardrobe
changes immediately and samples observed appearances every client tick. Stable
loadouts do not produce redundant events. This runs whenever Replay Mod records,
independently of developer-only NPC director controls.

Viewing, editing and video export resolve those appearances using Replay Mod's
recording timestamp. Seeking backwards restores earlier loadouts. Recorded
cosmetics do not depend on today's local selections, live relay state or current
VPS ownership; this is visual playback and does not grant anything to the wardrobe.
Unknown cosmetic IDs are ignored. A corrupt cosmetic track hides its cosmetics
instead of falling back to live selections.

Replay Mod cut/split processing retains both the existing emote track and the new
cosmetic track. Each retained span begins with its original loadout, including
off states, and later changes move to the corresponding output timestamp.
Archive writes use Replay Mod's save executor. Cosmetic tracks are bounded to
256 actors, 16,384 changes and 4 MiB, with at most sixteen accessories per loadout.

This records Axial wardrobe appearances as observed by the recording client.
Vanilla player skins, capes, armor and equipment continue through Minecraft's
normal replay packets. No VPS deployment is required. Record and view with an
updated client. Old recordings without the cosmetic entry retain their previous
fallback behavior; unrecorded historical cosmetic changes cannot be reconstructed.

Regression checks cover on/off/on changes, multiple players, backward seeks,
current grant revocation, trimming across off states, native archive save/reopen,
and cosmetic-only recordings passing through Replay Mod processing. Live in-game
recording, playback and video-export review remains to be done.
