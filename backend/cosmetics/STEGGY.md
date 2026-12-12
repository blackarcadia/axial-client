# Steggy

Cosmetic ID: `steggy`. Category: **Bodywear** (`Outfits` in the backend).
Slot: **Torso/chest**. PayNow product: `635335842696531968`.

Imported from `steggymodel.geo.json` and the supplied 32×32 PNG. All eleven
cubes, authored UVs and torso anchoring are preserved. This is a static dinosaur
tail; no animation was supplied. It follows the animated torso and replaces
other torso-slot cosmetics such as Ribcage, retaining boots, arms, headwear and
pets. Standard grant/revocation, invisibility, spectator and worn item-skin
conflict rules apply. Cape obstruction handling prevents overlapping capes.

Wardrobe previews face the player's back and provide extra room for the long
tail. The shared native torso renderer still supports Ribcage unchanged.

The VPS catalog, thumbnail and product mapping are deployed. PayNow returns the
product as available in its public store API. Signed purchase and full-refund
checks use an isolated database and do not alter live grants or make purchases.

The neighbouring `axialclientwebsite/dist` includes the Bodywear card, explicit
product mapping, thumbnail and native 3D preview from a rear angle. Upload its
contents as usual. `output/steggy-store-update.zip` includes the recent boots,
Duck Hands, Flippers and snorkel assets as a merged upload.

`tools/ExportSteggy.java` exports `/private/tmp/steggy.json` from the client
renderer; `python3 tools/RenderSteggyPreview.py` generates the client/VPS previews.
Geometry, UVs, texture, ownership/revocation, slot handling, cape obstruction and
preview direction checks pass alongside store/native-preview checks and the
production website build. Players need an updated client. Live Minecraft visual
review and a real checkout remain unverified.
