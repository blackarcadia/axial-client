# 12 Days of Axial — developer preview

The calendar covers 14–25 December. A gift icon on the main title screen
opens its own evergreen panel, over a solid dark-green background with darker fir silhouettes drifting diagonally upward. It is absent from the
mod menu, quick bar and settings. Entry, rendering, interaction and claims all
require a VPS developer role. Revocation closes an open calendar on the next tick.

## Setup on the VPS

1. Open `/admin?page=developers`, paste a full Minecraft UUID and grant access.
   Clients refresh the role within 60 seconds. Revoke access from the same page.
2. Open `/admin?page=advent` and choose all twelve real cosmetic rewards. Nothing
   is granted for an unconfigured day. Reward settings are kept in SQLite.
3. Ship the updated client, then use the gift icon. All test dates are unlocked
   for developers; a real claim persists once per account/day/season and grants
   the configured cosmetic. Existing receipts retain their original cosmetic
   even if a day is reconfigured. The separate **Preview opening** button lets
   developers replay the visual/audio sequence without granting anything.

The current season is `2026-dev`. Public access is deliberately disabled in both
the client and authenticated backend. This is not a public event rollout. Rewards
have not been selected by default. `advent.json` defines the date schedule and
preview mode; public access cannot be enabled by changing this file alone.

The server uses the existing verified Minecraft session API. Status and claims
are `/v1/feedback/advent_status` and `/v1/feedback/advent_claim`. The latter accepts
an integer `day`; the account comes only from the authenticated session. SQLite
serializes claims and role revocation, keeps unique receipts, and exposes awards
through `effective_grants`. Retries return the original receipt. Existing grant,
PayNow and redemption records are preserved. Dates use UTC.

The calendar uses the supplied red-and-gold gift artwork, layered into a box and
bow-topped lid. Evergreen cards, burgundy selections, cream type and gold accents
provide a Christmas theme. The full-screen backdrop replaces the normal menu
panorama and blur with solid dark green and a subtle, seamless thirty-second
upward-diagonal fir-tree loop. The present shakes and
its lid launches upward, drifts sideways and spins away before the reward card and existing redeem
unlock stamp appear. Original synthesized paper rustle/tear and chime sounds are
routed through Minecraft's UI sound category and master volume. Regenerate with
`python3 tools/GenerateAdventSounds.py` (NumPy and ffmpeg with Vorbis required).

Backend tests cover developer access, forged account IDs, dates, configuration,
real cosmetic grants and duplicate claims. Client tests cover reveal ordering,
packaged audio, live role guards and existing wardrobe flows. Live in-game visual
and audio review remains to be done by an assigned developer.

The main-menu present stays fixed in place. Hovering or keyboard focus smoothly
extends its green box downward to show “2026 ADVENT CALENDAR” in the custom Axial
font. The expanded caption is clickable, remains open while hovered, and retracts
when the pointer leaves. It never appears on the pause screen.

Every door has a clipped diagonal corner ribbon reading `DAY 1` through `DAY 12`
in the custom font. Doors enter in a short stagger, lift with time-based easing
and keep their click regions aligned to the visible position. Selected rewards
crossfade and slide, presents float subtly, progress and buttons ease between
states, and closing/reward-to-calendar transitions fade smoothly.

While the calendar is open on the main menu, the normal menu stream stops and
“Christmas Parade” by Home for the Holidays plays on repeat at 40% track volume
(respecting Minecraft’s master volume). Leaving the calendar stops the Christmas
track and restarts the usual custom menu music at its saved volume. Joining a
world stops both menu tracks. The calendar music does not overwrite the saved
menu-volume preference. Audio is streamed from the supplied MP3 converted to Ogg.


## Reset testing progress

In VPS admin → Advent calendar, use **Reset a player’s calendar**. Enter the
current Java Edition name or Minecraft UUID, check the acknowledgement and click **Reset player calendar**.
This clears only that player's current-season claims. Close and reopen the client
calendar to reload its doors. Cosmetics sourced only from those claims are
removed; independent purchases, manual grants, redeemed codes, other seasons
and other players remain intact. Resets are transactional, audited and protected
by the existing admin session and CSRF token. No reset has been run automatically.

Gift artwork varies by door: days 3, 6 and 9 use the purple present with a silver
ribbon; day 12 uses the yellow present with a red ribbon. Remaining days use
the original red/gold present. Door thumbnails, selected-day previews and the
opening animation share the same design, including separately animated lids.

The gift sound effects now use the supplied `opensound.mp3` and `shimmer.mp3`,
converted to stereo Ogg/Vorbis as `advent/opening.ogg` and `advent/reveal.ogg`.
The gift shakes for 1.34 seconds, allowing the complete 1.332-second opening
clip to play. Shimmer triggers once as the lid starts lifting, before the reward
card appears. Both real claims and animation previews use the same timing.

Reward model viewports now apply the same GUI transform as the calendar and
card animation before entering Minecraft's native entity queue. Their pixel
scale follows the panel/reveal scale and their drawing is clipped to the card's
model area. Pet framing leaves room for both the mannequin and taller pets.
