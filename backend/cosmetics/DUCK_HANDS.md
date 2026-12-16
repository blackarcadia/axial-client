# Duck Hands

Cosmetic ID: `duck_hands`. Category: **Bodywear** (`Outfits` in the backend).
Slots: **Left arm + right arm**. PayNow product: `635279814105759744`.

Imported from `duckhands.geo.json`, `duckhand.animation.json` and the supplied
32×32 PNG. All 14 cubes and authored UVs are preserved, seven cubes per hand.
The gloves follow the animated player arms while playing the supplied looping
2-second blink/beak/feather animation. The original animation is retained as a
source resource; constant and keyed vector wrappers are converted losslessly
for the existing runtime animation sampler.

Duck Hands replaces Swim Bands/other arm-slot cosmetics while retaining boots,
headwear, pets and other compatible slots. Standard grant ownership, revocation,
invisibility, spectator and worn item-skin conflict checks apply.

The VPS catalog, thumbnail and product mapping are deployed. PayNow exposes the
product as available in its public store API. Signed purchase and full-refund
tests run in an isolated database without making purchases or changing live grants.

The neighbouring `axialclientwebsite/dist` contains the Bodywear card, product
mapping, thumbnail and a 60-frame/2-second native 3D preview. Upload its contents
as usual. `output/duck-hands-store-update.zip` includes the recent footwear and
snorkel assets along with this update.

`tools/ExportDuckHands.java` exports `/private/tmp/duck_hands.json` and its gzip
copy from the native renderer. `python3 tools/RenderDuckHandsPreview.py` generates
client/VPS thumbnails. Geometry, ownership, arm-slot conflicts, both hands' blink
and beak motion and loop reset are tested, as are the store/native preview assets
and purchase/refund flow. Players need an updated client. Live Minecraft visual
review and a real checkout remain unverified.

First-person gloves now attach to vanilla's left/right arm render calls, using
its exact arm pose and hand matrices for swinging and map poses. The animated
first-person model is separate from the third-person model. Gloves appear when
vanilla draws the corresponding hand; held items retain their normal rendering.
Ownership/equipped selection, emote, invisibility, spectator and chest item-skin
conflict checks also apply in first person. Regression coverage checks both arm
poses and animation reset; in-game visual alignment still requires review.
