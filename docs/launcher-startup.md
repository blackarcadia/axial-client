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

## Website view

Website opens `https://axialprisons.com/` inside the same launcher window using a
JavaFX WebView. The header stays visible with back/forward/reload and an optional
Open in browser action. The launcher animates to the monitor's usable desktop
area, keeping the OS menu/taskbar available. Play restores its earlier size,
position and maximised state; switching tabs never starts Minecraft.

The page and its history are retained when switching to Play and back. Rapid tab
changes cancel the old size transition and preserve the original Play bounds.
Browser storage lives separately under `website-browser-javafx` in AxialLauncher
application data. No Microsoft sign-in, game installation or account-selection
behaviour changes. Rendering initializes only after the first Website expansion.
The forum defaults to its native dark variation because WebView does not inherit
the desktop colour-scheme preference. An explicit site variation is preserved;
the default applies only to axialprisons.com and www.axialprisons.com.
The embedded forum also reduces CSS animations/transitions and disables backdrop
blur to reduce rendering work. Switching to Play detaches the JavaFX scene and
hides the WebView while retaining the document and history; returning reattaches
the same scene. This suspends rendering, not the site's JavaScript timers.
Release verification checks both the WebView classes and the platform's WebKit
native library. A live macOS smoke test verified page rendering, internal
navigation, Back, exact Play bounds restoration and retaining the same engine.
