# White Ghost

Cosmetic ID: `white_ghost`. Name: **White Ghost**. Category: **Pets**.
PayNow product: `630610059063205888`. Equips in the Pet slot, replacing another
pet while preserving other cosmetics. The VPS catalog and purchase mapping are
live; the existing public storefront already lists this product.

Imported from `Ghost.bbmodel`, `model.animation.json` and the supplied 32×32 PNG.
All 35 cubes, 19 bones and 16 animated bone tracks are retained, including flat
planes and the full 14-second loop. Static animation vectors are normalized into
constant tracks. Position tracks scale with the geometry. The model is scaled to
65% and centred at (13.5, 32.2, -0.1), over the same shoulder as UFO. Authored
pivots remain intact for the floating and turning animation. The importer swaps
X face names to match the renderer's convention, preserving exterior textures.
Zero-thickness planes retain finite transforms; collapsed blink scales use an
imperceptible positive scale to keep normal matrices invertible.

Reimport:

```
python3 tools/ImportWhiteGhost.py /path/to/Ghost.bbmodel /path/to/model.animation.json /path/to/ghost.png
```

`tools/ExportWhiteGhost.java` exports 112 frames over 14 seconds using the native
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
