# Bunny Hands

Cosmetic ID: `bunny_hands`. Category: **Bodywear** (`Outfits` in the API).
Slots: **Left arm + right arm**. PayNow product: `639098830859542528`.

Imported from the supplied `bunnyhands.geo.json`, `bunnyhands.animation.json`
and 16×16 texture. All 28 authored cubes, including flat planes, retain their
geometry, pivots and per-face UVs (14 cubes per hand). The supplied looping
2-second animation includes four blinking eye bones, both ears and both noses.
The original animation is kept as `bunny_hands.source.animation.json`; runtime
keyframes unwrap the numeric vector wrappers without changing their values.
`tools/ImportBunnyHands.py` reproduces the import.

The cosmetic follows both animated player arms in third person and the wardrobe,
and uses vanilla's arm pose and matrices in first person, like Duck Hands.
Bunny Hands replaces Duck Hands, Swim Bands and other cosmetics using either arm
slot, while retaining compatible boots, headwear and pets. Ownership, revocation,
invisibility, spectator, emote and worn item-skin conflict checks are retained.
Client support is included in 1.21, 1.21.11, 26.1 and 26.2.

The API catalogue, thumbnail and product mapping were deployed on 22 December
2026, merging the new entry and backing up the existing JSON files. No player
grants or live purchase records were changed. The isolated PayNow tests include
purchase/full-refund coverage for Bunny Hands. The product is present in the
public webstore product feed.

The neighbouring `axialclientwebsite/dist` includes the Bodywear product mapping,
thumbnail and 60-frame / 2-second native 3D preview. Upload its contents as usual.
`tools/ExportBunnyHands.java` exports the native animated mesh and gzip version;
`tools/RenderBunnyHandsPreview.py` renders the client/API thumbnails from that
mesh. Store tests verify exact product IDs, asset availability and animation.
Players need the updated client. Live Minecraft visual review remains pending.
