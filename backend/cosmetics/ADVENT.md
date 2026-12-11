# 12 Days of Axial — public calendar

The normal client shows the calendar to all players when VPS visibility is enabled.
Door 1 unlocks at midnight UTC on December 14, 2026; one more unlocks each day
through door 12 on December 25. Earlier unclaimed doors remain claimable afterwards.
There is no automatic December 28 cutoff.

In VPS admin → Advent calendar, **Hide calendar for everyone** removes the icon,
closes open calendars after the next client refresh (within about 60 seconds),
and immediately blocks status and claims for everyone, including developers.
**Show calendar for everyone** restores access without changing rewards or receipts.
The visibility setting is persisted in SQLite and updates the public snapshot ETag.
It is never loaded from the client's editable disk cache.

Configure all twelve rewards on the same admin page. The public season is `2026`.
The rollout copies configured rewards from `2026-dev` only when the public season
has no saved configuration. Developer preview receipts and grants are preserved
in their original season; public players start with fresh doors. Public claims
use server UTC time even for developers. The no-grant animation preview remains
a developer tool. Updated clients are required.

Status and claims use the verified Minecraft session API at
`/v1/feedback/advent_status` and `/v1/feedback/advent_claim`. Only the authenticated
session determines the player. Claims are transactional and retries retain the
original receipt. Hiding is rechecked inside the claim transaction. Existing
purchases, manual grants, redemption codes and other seasons remain intact.

Backend tests cover every daily UTC boundary, catch-up claims after Christmas,
public access, forged account IDs, visibility toggles, receipts and resets.
Client tests cover public visibility, live entry/screen guards and packaged audio.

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

## Launcher calendar

Updated launchers include a native Advent tab. It uses the same `advent_status`
and `advent_claim` endpoints as Minecraft, so claimed doors, rewards, dates and
account receipts are shared. The selected launcher account proves ownership via
the existing challenge flow and Mojang session join; Minecraft tokens are sent
only to Mojang, and the short-lived Axial token stays in memory. Offline accounts
cannot claim. Switching accounts discards pending UI responses and resets the view.

The existing VPS visibility button controls both launcher and in-game calendars.
The launcher refreshes public visibility every minute, removes the tab and closes
an open calendar when hidden, and the backend immediately blocks new claims.
The tab stays hidden when visibility cannot be checked. Earlier doors can be
claimed after their opening date. Claiming here does not start Minecraft.
Launcher previews use the bundled cosmetic thumbnails and present artwork.
No additional VPS deployment is required. Real Microsoft sign-in and reward
claiming from the packaged launcher remain to be verified manually.
