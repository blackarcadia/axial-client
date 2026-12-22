# Sack Of Presents

Cosmetic ID: `sack_of_presents`. Product: `631492654898618368`.
Category: **Bodywear** (`Outfits` in the backend). Slot: **Backpack**.

Imported from the supplied `sackofpresents.geo.json` and 64×64 texture. All
17 cubes, rotations and authored UVs are retained under the animated torso.
The dedicated Backpack slot stacks with hats, boots, pets and other slots.
Existing cape obstruction handling hides capes behind the backpack; choosing
a cape again removes obstructing accessories while retaining other slots.

VPS catalog, thumbnail and purchase mapping are deployed. The neighbouring
website source and rebuilt `dist` include a Bodywear category, product mapping
and native 3D preview facing the player's back. Upload `dist` or merge
`output/sack-of-presents-store-update.zip` into the website root.

`tools/ExportBackpack.java` exports `/private/tmp/sack_of_presents.json`;
`python3 tools/RenderBackpackPreview.py` regenerates wardrobe/VPS thumbnails.
Client geometry, UVs, textures, ownership, independent equipment, cape behavior
and preview direction checks pass, alongside store/native-model tests and
isolated signed purchase/refund tests. Live in-game appearance and a real
checkout remain unverified. Players need the updated client to render it.
