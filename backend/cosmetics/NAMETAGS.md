# Nametags

Christmas Tree (`christmas_tree`) is the first **NAMETAG** cosmetic, mapped to
PayNow product `631291358346219520`. The VPS catalog groups these under
**Nametags** for manual grants, redemption codes and advent rewards.

The wardrobe exposes a Nametags category and a separate NAMETAG equip slot.
Selections use the existing ownership-checked appearance relay, so updated
clients see the equipped icon on other players. Pets, hats and other slots
remain equipped. Revoking ownership removes the icon.

The supplied transparent PNG is rendered as a bitmap glyph at ten label pixels
high, appended after the existing overhead player name. Only the player render
state is decorated: chat, tab list, scoreboard, account names and server data
are untouched. Vanilla label visibility, distance, sneaking and team rules still
apply. Local labels follow the existing third-person name-tag setting.

The existing website source and its rebuilt `dist` in the neighbouring
`axialclientwebsite` project contain a Nametags category, Christmas Tree image,
product mapping and overhead-label preview. Upload that `dist` as usual to
publish the frontend. The VPS mapping and thumbnail are already deployed;
the product is available from the live store catalogue.

Focused client tests cover formatting preservation, independent equipment,
category filtering and revocation. VPS tests exercise signed purchase/refund
mapping in an isolated in-memory database. A real checkout and in-game visual
check remain unverified. Players need an updated client to render the icon.
