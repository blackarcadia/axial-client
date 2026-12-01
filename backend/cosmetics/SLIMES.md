# Slime shoulder pets

| Cosmetic | Product ID |
| --- | --- |
| Pink Slime (`pink_slime`) | `631317156121812992` |
| Green Slime (`green_slime`) | `631317252557246464` |
| Red Slime (`red_slime`) | `631317331070427136` |
| Blue Slime (`blue_slime`) | `631317391518728192` |

Imported from the supplied four `.bbmodel` files with embedded 64×64 textures,
all four cubes (including flat facial planes), five bones and 53 animation keys.
The complete authored nine-second loop is preserved. Models are scaled to 50%
and placed at (13.5, 27.5, -0.1) above UFO's shoulder, retaining authored pivots.
The new Pink Slime replaces its older model while retaining the `pink_slime` ID
and existing ownership. Each slime equips in the Pet slot; other cosmetics stay.

Reimport with `python3 tools/ImportSlimes.py /path/to/pinkslime.bbmodel ...`.
`tools/ExportSlimes.java` exports each native model at 24 fps (216 frames), then
`tools/RenderSlimePreviews.py` renders client and VPS thumbnails.

VPS catalog entries, versioned images and all four confirmed purchase mappings
are deployed. The website source and rebuilt `dist` contain their Pets listings,
animated pet-only cards and full spaceman-and-pet detail views. Upload website
`dist` or merge `output/slime-pets-store-update.zip` into the website root.

Client tests cover textures, face UVs, finite transforms throughout the loop,
head clearance, animation sampling, independent grants and Pet-slot replacement.
Store model/camera checks and isolated signed purchase/refund tests pass.
Live in-game appearance and a real checkout remain unverified. Players need the
updated client to render the new slime models.
