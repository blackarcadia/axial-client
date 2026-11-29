# White Ghost

Cosmetic ID: `white_ghost`. Name: **White Ghost**. Category: **Pets**.
PayNow product: `630610059063205888`. Equips in the Pet slot, replacing another
pet while preserving other cosmetics. The VPS catalog and purchase mapping are
live; the existing public storefront already lists this product.

Imported from `newghost.bbmodel`, including its embedded animation and 32×32 texture.
All 35 cubes, 19 bones and 16 animated bone tracks are retained, including flat
planes and the full 14-second loop. The embedded Blockbench animation is authoritative; rotation X/Z are negated
for Java’s Y-down coordinates, and position tracks scale with the geometry. The model is scaled to
65% and centred at (13.5, 32.2, -0.1), over the same shoulder as UFO. Authored
pivots remain intact for the floating and turning animation. The importer swaps
X face names to match the renderer's convention, preserving exterior textures.
Zero-thickness planes retain finite transforms; collapsed blink scales use an
imperceptible positive scale to keep normal matrices invertible.

Reimport:

```
python3 tools/ImportWhiteGhost.py /path/to/newghost.bbmodel
```

`tools/ExportWhiteGhost.java` exports 336 frames at 24 fps over 14 seconds using the native
client model. Write `/private/tmp/white_ghost-mesh.json` then run
`python3 tools/RenderWhiteGhostPreview.py` to regenerate thumbnails.

The neighbouring `axialclientwebsite` source and `dist` contain the product ID,
Pets category, thumbnail, texture and animated 3D preview. Upload
`output/white-ghost-store-update.zip` from this client repository to the website
root, preserving paths, to publish the frontend additions. Store purchase and
VPS fulfilment already work without that cosmetic preview upload.

Focused checks cover geometry, full-loop finite positions, head clearance,
loop/reset, ownership, Pet-slot replacement and existing pets. Synthetic signed
purchase/refund checks run in an isolated in-memory database on the VPS.
Live Minecraft visual testing and a real checkout remain unverified. Players
need an updated client to render White Ghost.

The store uses `white_ghost_v3.json` (and its gzip copy) to avoid cached older
animation data. All 651 embedded Blockbench keys are preserved.
