# Blue Snorkle

Cosmetic ID: `blue_snorkle`. Category: **Headwear**. Slot: **Head**.
PayNow product: `635212128382357504`.

Imported from `snorklered.geo.json`. All 14 cubes, rotations and face UVs are
retained. The supplied PNG is 64×64; the authored UV coordinate space is 32×32.
Normalized UVs preserve this two-times texture resolution. The model follows the
animated player head and replaces other cosmetics in the Head slot, retaining
boots, pets and other compatible slots. Ownership and item-skin conflicts use
the existing headwear rules.

The VPS catalog, thumbnail and PayNow mapping are deployed. The product appears
in the public storefront API as available to purchase. Isolated signed purchase
and full-refund tests pass; no real purchase was made. Existing live grants and
other product mappings are preserved.

The neighbouring `axialclientwebsite` source and rebuilt `dist` include an
explicit product mapping, Headwear classification, thumbnail and native 3D
preview. The versioned scripts avoid stale browser mappings. Upload
`output/blue-snorkle-store-update.zip` into the axialclient.com root, preserving
its paths, or upload the contents of `../axialclientwebsite/dist` as usual.
Website publication is handled by the owner.

`tools/ExportBlueSnorkle.java` exports `/private/tmp/blue_snorkle.json` from the
native client renderer. `python3 tools/RenderBlueSnorklePreview.py` regenerates
client/VPS thumbnails using the actual PNG resolution. Client geometry, texture,
head slot, ownership/revocation and wardrobe tests pass, as do storefront/native
preview checks and the production website build. An updated client is required;
live in-game visuals and a real checkout remain unverified.
