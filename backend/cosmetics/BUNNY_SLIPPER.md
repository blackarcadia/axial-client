# Bunny Slipper

Cosmetic ID: `bunny_slipper`. Category: **Bodywear** (`Outfits` in the backend).
Slot: **Boots/feet**. PayNow product: `635367610283724800`.

Imported from `bunnyslippers.geo.json` and the supplied 16×16 PNG. All 42 cubes
and authored UVs are preserved, with 21 cubes following each animated player leg.
The renderer uses the model's 16-unit texture layout. Equipping replaces other
footwear while retaining compatible headwear, pets and other slots. Existing
grant/revocation, invisibility, spectator and item-skin conflict rules apply.

The VPS catalog, thumbnail and product mapping are deployed. The public store
API returns this product as available under the name “Bunny Slippers”. Both
singular/plural names map to the same cosmetic. Signed purchase and full-refund
checks use an isolated database without changing live grants or making purchases.

The neighbouring `axialclientwebsite/dist` includes the Bodywear card, explicit
product mapping, thumbnail and native 3D preview. Upload its contents as usual.
`output/bunny-slipper-store-update.zip` is a merged update including recent
cosmetics and Steggy's animated backpack preview.

`tools/ExportBunnySlipper.java` exports `/private/tmp/bunny_slipper.json` from
the native renderer; `python3 tools/RenderBunnySlipperPreview.py` generates the
client/VPS thumbnails. Client geometry, texture, UVs, ownership and slot checks
pass, alongside storefront/native-preview checks and the production build.
Players need an updated client. Live Minecraft appearance and a real checkout
remain unverified.

## Model refresh — 12 December 2026

Updated from `bunnyslippersnew.geo.json` and the supplied replacement 16×16 PNG.
The source adds 0.01 inflation to two cubes; all 42 cubes and authored UVs remain.
Regenerated the native mesh and both client/catalog thumbnails. Store source and
dist use version 2 mesh, texture and thumbnail URLs to refresh cached assets.
The VPS thumbnail was deployed with a dated backup and verified by SHA-256.
Focused BunnySlipperTest, storefront and model tests pass; website production
build passes with existing asset-size warnings. Store upload bundle:
`output/bunny-slipper-model-update.zip`. Players need the updated client.
