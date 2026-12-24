# AxialClient PayNow product mappings

Store: `559186693647761408`. Fulfilment reads `paynow.json` on each webhook
request. Product IDs are strings; preserve all digits when copying them.

| PayNow product ID | Product | Cosmetic ID |
| --- | --- | --- |
| `631301253116207104` | Snowball | `snowball` |
| `631301542175055872` | Arcade | `arcade` |
| `631301734039293952` | <3 | `heart` |
| `631301960946946048` | Sherif | `sherif` |
| `631317156121812992` | Pink Slime | `pink_slime` |
| `631317252557246464` | Green Slime | `green_slime` |
| `631317331070427136` | Red Slime | `red_slime` |
| `631317391518728192` | Blue Slime | `blue_slime` |
| `631488185716707328` | Santa Hat | `santa_hat` |
| `631488281200037888` | Santa Boots | `santa_boots` |
| `631492654898618368` | Sack Of Presents | `sack_of_presents` |
| `631308677411774464` | UFO | `ufo` |
| `631291358346219520` | Christmas Tree | `christmas_tree` |
| `630610059063205888` | White Ghost | `white_ghost` |
| `628318350954471424` | 3D Glasses | `3d_glasses` |
| `628277311203966976` | Korgie | `korgie` |
| `628258556944064512` | Cowboy Hat | `cowboy_hat` |
| `619762575072043008` | Staff | `staff` |
| `624788824383295488` | White Sneakers | `white_sneakers` |
| `624789316765229056` | Swim Bands | `swim_bands` |
| `624790151096176640` | Purrr Cape | `purrr` |
| `624789572366114816` | Ribcage | `ribcage` |
| `624807205576642560` | Ducking Around | `ducking_around` |
| `624815138351882240` | Magenta City | `magenta_city` |
| `625139324073017344` | Black Sneakers | `black_sneakers` |
| `625822431184945152` | Ghostly Ghost | `ghostly_ghost` |

Use one-time purchases and the `axial-client-cosmetics` tag slug for the website.
The existing signed order/refund/chargeback webhook integration handles grants;
no game-server commands are needed. The product mapping is independent of the
website tag: a product must have both configured to be listed and fulfilled.

The website also maps these explicit IDs to their corresponding mannequin/model
previews, so renaming a product does not select an incorrect preview. Rebuild and
upload its `dist` folder when changing website preview mappings.

`tests/paynow.php` tests each new product's completed purchase and full refund
with synthetic events, test-only signing secrets and an in-memory database.
Complete a real zero-cost/100%-coupon checkout to verify PayNow webhook delivery
and appearance in the recipient's wardrobe before selling.

| `635370496510140416` | Cheetah Sunset | `cheetah_sunset` |

| `639636735445176320` | Black Halo | `black_halo` |
