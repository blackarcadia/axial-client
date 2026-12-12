# Winter Boots

Cosmetic ID: `winter_boots`. Category: **Bodywear** (`Outfits` in the backend).
Slot: **Boots/feet**. PayNow product: `635251559818596352`.

Imported from `winterbootsnew.geo.json` and the supplied 32×32 texture. All six
cubes and authored UVs are retained, with three cubes attached to each animated
player leg. Winter Boots replace other footwear and retain compatible headwear,
pets and other slots. Standard ownership/revocation and item-skin conflict
handling apply.

The VPS catalog and versioned `winter_boots_v2.png` thumbnail are deployed.
The existing product mapping is retained. Synthetic signed
purchase and full-refund tests run in an isolated database without changing live
grants or making a purchase.

The neighbouring `axialclientwebsite/dist` includes the Bodywear card, product
mapping, v2 thumbnail and v2 native 3D preview assets. Upload its contents as usual.
`output/winter-boots-store-update.zip` provides a merged update including the
recent Flippers and snorkel assets.

`tools/ExportWinterBoots.java` exports `/private/tmp/winter_boots.json` from the
native client renderer. `python3 tools/RenderWinterBootsPreview.py` regenerates
client/VPS thumbnails. Client geometry, UV, texture, slot and wardrobe checks
pass, alongside storefront/native-preview checks and the production website
build. Players need an updated client. Live Minecraft appearance and a real
checkout remain unverified.
