# Santa Hat and Santa Boots

| Cosmetic | Category | Equip slot | Product ID |
| --- | --- | --- | --- |
| Santa Hat (`santa_hat`) | Headwear | Head | `631488185716707328` |
| Santa Boots (`santa_boots`) | Bodywear (Outfits) | Boots | `631488281200037888` |

Imported from the supplied `santahat.geo.json` and `santaboots.geo.json`, using
matching supplied 64×64 hat and 32×32 boot textures. All five hat cubes and
fourteen boot cubes, authored pivots, rotations and per-face UVs are preserved.
The hat follows the head; each boot follows its own leg. Both can be equipped
at once. The hat replaces other headwear; the boots replace other footwear.

The VPS catalog, images and product mappings are deployed. The neighbouring
website source and rebuilt `dist` include both categories and native 3D previews.
Santa Hat uses extra headroom in card and full-body views. Upload website
`dist` or merge `output/santa-cosmetics-store-update.zip` into the website root.
`tools/ExportSanta.java` exports meshes to `/private/tmp/santa-store-meshes`, and
`python3 tools/RenderSantaPreviews.py` regenerates wardrobe/VPS thumbnails.

Client geometry, texture, UV, grant, slot and hat-framing checks passed, along
with store/model tests and isolated signed purchase/refund tests. In-game visual
verification and a real checkout remain untested. Players need the updated client.
