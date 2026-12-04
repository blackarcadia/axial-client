# Launcher promotions

Manage promotions directly in the admin panel: **Launcher promotions** in the
sidebar, or `https://api.axialclient.com/admin?page=promotions`. Upload a banner,
edit the wording and click **Save slide**. No SFTP is needed.

The Play screen reads `https://api.axialclient.com/launcher/promotion.json` on
opening and every five minutes while the launcher is open. Updates require no
new launcher build after players install this version. The banner crossfades
when refreshed; hover highlights the frame, and an occasional light sweep
runs across the promotion. Animation pauses while Website is selected.

## First deployment

Upload the **contents of `public/launcher/`** in this directory to:

`/opt/axial-cosmetics/public/launcher/`

The existing Caddy `file_server` serves these static files; no PHP, database or
cosmetic-assignment changes are needed. The resulting JSON URL must return the
JSON document directly with HTTP 200, without a sign-in or redirect.

## Change a promotion

1. Upload a PNG or JPEG banner to that VPS folder. Recommended size: **1880 × 384**.
   Keep key artwork on the right and leave the left half quiet for the text.
   The full image fits inside the card without cropping at any window size.
   Images with different proportions have a dark background around the unused space.
2. Edit `promotion.json`: `eyebrow`, `title`, `description`, `button`, `link`, and
   `banner` can all be changed independently. `banner` may be a relative filename
   in this folder or a full HTTPS URL. `link` is the HTTPS destination opened in
   the user's normal browser when they click the promotion button.
3. Upload the banner **first**, then replace the JSON using a temporary filename
   and rename it to `promotion.json` so players never read a partly uploaded file.
4. Open the JSON URL in your browser to check it. Open launchers pick it up within
   five minutes; reopening the launcher checks immediately. Use a new banner
   filename for each campaign, such as `winter-2026.png`, to avoid CDN image caches.

Example:

```json
{
  "eyebrow": "WINTER COSMETICS",
  "title": "Bring the festive spirit.",
  "description": "Discover seasonal pets, headwear and backpacks. Find your new favourite.",
  "button": "Shop winter cosmetics ↗",
  "link": "https://axialclient.com/store/",
  "banner": "winter-2026.png"
}
```

Text is plain text, not HTML. Limits: eyebrow 40 characters, title 80,
description 180, button 32. Short titles (around 35 characters) work best; longer
titles shrink to fit and descriptions wrap across two lines. Keep the description
concise for smaller windows. URLs are limited to 2048 characters and must use
HTTPS. JSON is limited to 16 KB. Images are limited to 8 MB, 4096 pixels wide,
2048 pixels high, and 8 megapixels. PNG/JPEG are supported; animated GIF/video
playback is not included. The launcher supplies its own motion effects.

Omit any text field to use its bundled default. Omit `banner` to use the bundled
artwork. Failed requests or invalid content retain the last working promotion;
a local disk cache restores it on the next launch. Before the first successful
fetch, the launcher uses its bundled promotion. This is a public read-only feed;
keep credentials and private material outside `public/`.

## Admin panel uploader

Sign in at `https://api.axialclient.com/admin?page=promotions` and choose
**Launcher promotions** in the sidebar. Edit the five text fields, optionally
choose a PNG/JPEG banner, then click **Publish launcher promotion**. Leaving the
file field empty preserves the current image. The published banner appears below
the form. Saves use the existing admin session and CSRF protection.

For deployment, update `LauncherPromotions.php`, `AdminDashboard.php`,
`public/index.php`, `public/admin.css`, and `views/promotions.php`. The
`public/launcher` directory must be writable by `www-data`; only that directory
needs upload write access. Set Caddy's request limit to 10 MB and PHP-FPM's
`upload_max_filesize` to 8M and `post_max_size` to 10M, then validate/reload Caddy
and reload PHP-FPM. The example Caddyfile includes the upload request limit.

## Five-slide rotation

The admin page contains five numbered slide slots. Each has independent text,
button destination, banner upload and an **Enable this slide** checkbox. Save each
slot separately. Disabled slides retain their content but do not appear in the
launcher. Keep at least one slide enabled. To show three promotions, enable three
slots and disable the other two. Slides rotate in slot order every eight seconds,
with a crossfade and position dots. Hovering over the promotion or focusing its
button pauses rotation; rotation also pauses while the Website view is showing.

The public JSON now includes a `slides` array (at most five objects, each with
`enabled` plus the usual promotion fields). Older launchers continue to show the
first enabled slide using the legacy fields mirrored at the top level. Existing
single-promotion JSON is read as slide 1, with slots 2–5 disabled, so deploying
this admin update preserves the live promotion. The rotating slideshow requires
the updated launcher; future slide edits refresh within five minutes.

## Optional Christmas launcher style

At the top of **Launcher promotions**, use **Launcher appearance** → **Christmas
style** → **Save launcher style**. Check it for falling snow, snow caps/icicles
on buttons and holly on LAUNCH; uncheck it for the exact original appearance.
This setting is independent of all five promotional slides.

Updated launchers read `/launcher/style.json` immediately on opening and every
60 seconds. The public setting is `{"christmas":true}` or `{"christmas":false}`.
Normal style is the default. On first launch, an unavailable or invalid setting
keeps the normal style; during a session, failed requests retain the last valid
setting. The seasonal state is not restored from a disk cache.

Snow uses 56 reusable particles with a 30 FPS cap and pauses in the Website view,
when minimized or when the launcher is hidden. Turning Christmas off stops its
animation timer and removes all snow decorations. Hover/launch animations and
the normal artwork and promotion settings are preserved.

Deploy the updated PHP helper, dashboard, controller and view. Install
`public/launcher/style.json` only if it does not already exist; never overwrite an
operator's live style choice during a later deployment. The launcher must be
updated once to support this feature; future on/off changes need no client build.
