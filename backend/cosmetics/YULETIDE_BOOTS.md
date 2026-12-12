# Yuletide Boots

Cosmetic ID: `yuletide_boots`. Category: **Bodywear** (`Outfits` in the backend).
Slot: **Boots/feet**. PayNow product: `635289187284684800`.

Imported from `yuletideboots.geo.json` and the supplied 32×32 texture. All 24
cubes and authored UVs are retained, with twelve cubes following each animated
player leg. Equipping replaces other footwear while retaining compatible arms,
headwear, pets and other slots. Existing grant/revocation, invisibility, spectator
and worn item-skin conflict checks apply.

The VPS catalog, thumbnail and product mapping are deployed. PayNow exposes the
product as available in its public store API. Signed purchase/full-refund tests
run in an isolated database without making purchases or altering live grants.

The neighbouring `axialclientwebsite/dist` includes the Bodywear card, explicit
product mapping, thumbnail and native 3D preview. Upload its contents as usual.
`output/yuletide-boots-store-update.zip` provides a merged update including the
recent Duck Hands, Winter Boots, Flippers and snorkel assets.

`tools/ExportYuletideBoots.java` exports `/private/tmp/yuletide_boots.json` from
the native renderer. `python3 tools/RenderYuletideBootsPreview.py` regenerates
client/VPS thumbnails. Client geometry, texture, UVs, slot conflicts and wardrobe
tests pass, alongside store/native-preview checks and the production build.
Players need an updated client. Live Minecraft appearance and a real checkout
remain unverified.
