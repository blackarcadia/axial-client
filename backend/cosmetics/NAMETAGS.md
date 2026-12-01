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


Additional nametags:

| Name | Cosmetic ID | PayNow product |
| --- | --- | --- |
| Snowball | `snowball` | `631301253116207104` |
| Arcade | `arcade` | `631301542175055872` |
| <3 | `heart` | `631301734039293952` |
| Sherif | `sherif` | `631301960946946048` |

Each uses its supplied artwork and a unique font glyph. Arcade has a transparent
background cutout. Selecting any nametag replaces the current nametag only.
The VPS catalog, images and mappings are deployed. The website source and
rebuilt `dist` contain all four products and per-icon label previews. The
incremental upload is `output/nametags-collection-store-update.zip`.
