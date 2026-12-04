# Launcher promotions

The Play screen reads `https://api.axialclient.com/launcher/promotion.json` on
opening and every five minutes while the launcher is open. Updates require no
new launcher build after players install this version. The banner crossfades
when refreshed; hover gently zooms the artwork, and an occasional light sweep
runs across the promotion. Animation pauses while Website is selected.

## First deployment

Upload the **contents of `public/launcher/`** in this directory to:

`/opt/axial-cosmetics/public/launcher/`

The existing Caddy `file_server` serves these static files; no PHP, database or
cosmetic-assignment changes are needed. The resulting JSON URL must return the
JSON document directly with HTTP 200, without a sign-in or redirect.

## Change a promotion

1. Upload a PNG or JPEG banner to that VPS folder. Recommended size: **2160 × 720**.
   Keep key artwork on the right and leave the left half quiet for the text.
   The image fills the card and crops at the edges for different window sizes.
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
