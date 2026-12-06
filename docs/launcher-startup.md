# Launcher startup

Opening the application shows the launcher and starts the existing release check,
transactional game-payload update, and installation check. Play becomes available
after preparation finishes. It authenticates the saved account using the existing
account selection and launches the same Fabric profile in the same client folder.
The launcher exits after starting the detached game process.

Closing during preparation lets active installation work finish before exiting.
Preparation failures offer Retry; launch failures return to Play. Preparation
never authenticates or starts Minecraft.

## Existing players

The old updater delivers the game payload, not the launcher executable. A small
JDK-only bridge in that payload finds the matching, already downloaded release
bundle and schedules a launcher upgrade after that game process exits. On the
next opening, the existing application/shortcut shows the launcher. A new player
gets this flow immediately from the new application download.

Some older launchers restore their bundled `axial-cosmetics.jar` after downloading
updates, which can erase migration code carried only in that mod. Releases now
also deliver `axial-launcher-bridge.jar`: an independently identified Fabric mod
with isolated helper classes and its own version resource. It survives that old
overwrite/cleanup path. Updated cosmetics defer handover to the separate bridge
when present, avoiding duplicate helpers. On Windows the bridge can also locate
the packaged launcher through the bundled Java runtime after its parent exits.
Tests simulate the legacy overwrite and run an actual isolated bridge/helper
process to replace a temporary packaged launcher JAR.

The upgrade keeps the installed launcher JAR filename and native launcher/runtime
configuration. It only accepts a newer numeric release from the same repository,
backs up the original JAR under the existing AxialLauncher data folder, and
re-signs macOS bundles. Signing failure restores the original JAR, executable, and
signature. Development classpaths are excluded. Failures are nonfatal to the game
and recorded in `launcher-migration.log` in the AxialLauncher data folder.

Later launcher releases schedule the same replacement from the launcher after a
successful game-payload update, waiting for the launcher process to exit. A
staged upgrade is retried on later openings if its previous handover failed.
Accounts, options, worlds and other player data are outside the replacement.

### Older Windows shortcuts

An old installation can keep launching Minecraft directly when its game payload
updates but the launcher handover cannot replace the old launcher JAR. Windows
can lock that JAR while the old launcher JVM remains alive, and Program Files
installations may require administrator permission to replace it.

The migration can identify the old packaged launcher from its parent executable
when the legacy classpath hint is absent. After the game exits, it closes only
that exact old launcher executable to release its files. If Windows then denies
the replacement, it requests UAC approval once and retries with the same backup,
repository and version checks. Declining leaves the old launcher intact. Future
Windows installers use per-user installation to avoid Program Files permissions.

The fix is delivered in the updated game payload: let the old updater complete,
close Minecraft, approve a Windows update prompt if required, then reopen the
existing shortcut. If handover still fails, install the latest Windows launcher
and open its new shortcut. Diagnostic output is in
`%APPDATA%\AxialLauncher\launcher-migration.log`. Native Windows UAC and packaged
shortcut behavior must be smoke-tested on Windows; macOS tests cover the shared
upgrade validation, argument escaping and packaged-launcher discovery.

## Verification

`./gradlew :test --tests 'org.example.launcher.*' --tests 'com.axial.cosmetics.launcher.*' verifyReleasePayload`

The tests cover the explicit Play gate, retries, duplicate clicks, closure,
minimum-window layout, packaged-launcher detection, exact release matching,
backup preservation, downgrade/repository protection and signing rollback.
Launcher layout renders are written to `build/reports/launcher/`.

A disposable macOS app has also passed an actual helper-process JAR upgrade and
strict code-signature verification.

Before publishing, smoke-test the packaged application on macOS and Windows with
a test account: normal startup/update, Play, existing account login, and one
old-to-new installation handover. Automated tests use temporary fixtures and do
not change the developer's installed launcher or Minecraft data.

## Borderless launcher

The launcher uses Axial artwork, a floating navigation bar and a bottom Play dock.
The custom controls minimise, maximise/restore, and close the window. Drag the
empty header area to move it, double-click it to maximise/restore, or drag a window
edge/corner to resize. The minimum window size is 860 × 560. Alt+F4 and the platform
menu shortcut + W use the same update-safe close handler as the close button.
Website, Discord and store buttons open the existing URLs in the default browser.
The server card copies `play.axialprisons.com` to the clipboard.

## Motion and resize rendering

Hover, press, Play readiness, progress and the artwork entrance use elapsed-time
animation on a shared, coalesced Swing pulse. The pulse stops when idle and all
animation/background work stops when the panel is removed. Clicks and keyboard
activation still change lifecycle state immediately.

Window gestures retain only the latest pending bounds per pulse and flush the
final position on release. The responsive layout interpolates continuously across
compact and normal sizes. During live resizing, optimized image rasters use fast
bilinear sampling; after 120 ms of settling, a worker renders the high-quality
background cache off the Swing event thread.

A local software-rendering benchmark of 120 changing window sizes measured median
paint time decreasing from 22.93 ms to 8.57 ms (p95: 25.57 ms to 10.07 ms). These
measurements cover panel painting, not total native window latency or a guaranteed
frame rate on every machine.

Startup loads the bundled fonts, skull, banner and rocket before creating the
window. Promotion networking initializes its TLS client on a fetch worker.
Skull and banner animations reuse fitted image rasters, including device-scale
rasters for high DPI displays. The first background cache starts immediately;
later resize caches retain the settling delay. Repeated identical preparation
messages are discarded before posting UI updates, so update download chunks do
not flood the Swing event queue.

A local headless 1120 × 720 rendering probe with the bundled artwork measured UI
construction decreasing from 425.55 ms to 53.51 ms (408.59 ms of artwork loading
moved before the UI), and uncached animation paint median decreasing from
13.74 ms to 8.71 ms, with p95 decreasing from 21.13 ms to 12.96 ms. This isolates
construction and software painting; it does not measure native startup latency,
installation I/O or actual on-screen frame rate.

## Account picker

The Playing as/name control in the launch dock opens a popup above the button.
It lists saved accounts, marks the active account, and offers Add Microsoft
account through the existing isolated Microsoft sign-in process. Selection saves
to `active-account.path` and is restored next time. Account reads and sign-in run
on a separate worker, so preparation and window interaction can continue.
Launch and account switching pause while account changes are saving or sign-in
is active. A cancelled sign-in preserves the previous account and removes the
temporary sign-in files. Signing in again to the same UUID replaces that saved
account rather than adding a duplicate. If the selected account cannot refresh,
the launcher reports the failure instead of silently launching another account.
The selected player's avatar replaces the initial in the dock. Faces load on
background workers using the same UUID-based avatar service as the older launcher
UI, with a memory/disk cache under `account-faces`. A cached face stays available
offline; the initial remains a fallback when no image is available. Late responses
from a previously selected account are ignored. Face rendering uses nearest-neighbor
scaling to keep the skin pixels crisp.

## Player settings

The Settings tab saves per-player preferences automatically in
`AxialLauncher/launcher-settings.json` in application data. Initial and maximum
RAM sliders replace the version profile's JVM heap flags on the next launch.
Maximum RAM defaults to 4 GB (bounded by detected system memory), reserves 2 GB
for the operating system, and caps at 32 GB. Initial RAM cannot exceed maximum.
Window width and height are editable, with 720p, 900p, 1080p and 1440p presets.
These set Minecraft's startup window size; Minecraft retains its fullscreen setting.

Game files shows selectable paths and Open folder buttons for the game directory
and launcher application data. Six independent sound sliders control Axial menu
music, menu clicks, Advent music, opening, reveal and selection. They default to
100% of the existing sound level, support mute, and multiply the existing in-game
volume controls. Settings apply on the next game launch. Website and Settings
share the header; switching back to Play restores the launch view without starting
Minecraft. Seasonal snow pauses while Settings is open.

## Website view

The Play view uses a wide cosmetics promotion in place of the server address and
community cards. Its image, wording and store destination refresh from
`https://api.axialclient.com/launcher/promotion.json` every five minutes, off the
UI thread, with a bundled fallback and last-working local cache. See
[`LAUNCHER_PROMOTIONS.md`](../backend/cosmetics/LAUNCHER_PROMOTIONS.md) for the VPS
upload location, editable fields and banner sizing. Motion is limited to brief
hover transitions, refresh fades and occasional highlight sweeps.
An optional Christmas style is controlled independently at `/launcher/style.json`
through Launcher appearance in the VPS promotions admin page. It defaults off and
refreshes every minute. When enabled, 56 snow particles render at up to 30 FPS,
with snowy button caps and holly on LAUNCH. Snow pauses in Website view and while
minimized/hidden; disabling the style stops its timer and restores the original
rendering. A pixel-comparison test verifies that restoration.

Website opens `https://axialprisons.com/` in the same launcher window using a
native, windowed Chromium view. Chromium renders into its native component rather
than copying JavaFX WebView frames into Swing. Runtime extraction and browser
startup run off Swing's event thread. The header retains back/forward/reload and
Open in browser. Website expands to the monitor's usable desktop; Play restores
its earlier bounds without starting Minecraft.

The same browser, document and navigation history are retained across tab changes.
Play hides the native browser component. Browser storage lives separately under
`website-browser-chromium` in AxialLauncher application data; previous WebView
cookies are not migrated, so an existing forum session requires signing in again.
Microsoft sign-in remains in its own process with its own browser profile.
The forum defaults to its native dark variation when no explicit variation is set.
The page's normal animations and effects are retained.
The embedded forum removes the CLIENT and WIKI navigation entries, including
mobile menu copies. File downloads are cancelled by the embedded browser's download
handler. These restrictions do not change the public website or an external browser.

The macOS app image and Gradle application launch include Chromium's required
`java.desktop` package opens. Release verification checks for the Chromium API,
native bundle loader and native archive. JavaFX remains bundled for the startup
video, but is no longer used by the website view.
Older macOS bundles may retain a jpackage configuration without those options.
Before opening any UI, the launcher checks the running JVM and relaunches once
with the required package opens when necessary. This also covers direct JAR
launches. Browser startup errors include the full cause in the launcher log.
The recovery JVM retains the AxialLauncher Dock name, and startup explicitly sets
the bundled skull as its Dock icon so direct Java launches keep the same branding.
