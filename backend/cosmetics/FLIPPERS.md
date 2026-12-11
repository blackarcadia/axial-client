# Flippers

Cosmetic ID: `flippers`. Category: **Bodywear** (`Outfits` in the backend).
Slot: **Boots/feet**. PayNow product: `635218294986506240`.

Imported from the supplied `flippers.geo.json` and 32×32 PNG. All 20 elements,
including 16 zero-thickness fin planes, and their authored UVs are preserved.
Each foot follows its animated player leg. Flippers replace other footwear and
retain compatible headwear, pets and other slots. Standard ownership/revocation
and worn item-skin conflict handling apply.

The VPS catalog, thumbnail and product mapping are deployed. PayNow exposes the
product as available through the public store API. Synthetic signed purchase and
full-refund tests pass without touching live grants or making a purchase.

The neighbouring `axialclientwebsite/dist` includes the Bodywear card, product
mapping, thumbnail and native 3D preview. Its camera tilts to show the flat fins.
Upload the contents of `dist` as usual. A merged update archive is available at
`output/flippers-store-update.zip`; it also includes the pending snorkel assets.

`tools/ExportFlippers.java` exports `/private/tmp/flippers.json` from the native
client renderer. `python3 tools/RenderFlippersPreview.py` regenerates client/VPS
thumbnails. Client geometry, UV, texture, slot conflicts and wardrobe tests pass,
as do storefront/native-preview checks and the production website build.
Players need an updated client. Live Minecraft appearance and a real checkout
remain unverified.
