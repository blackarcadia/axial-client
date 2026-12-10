# Snow Feathers

Cosmetic ID: `snow_feathers`. Category: **Backpacks**. Slot: **Backpack**.
Private distribution through VPS manual grants or redemption codes; no store listing
or PayNow product mapping.

Imported from `winterwings.geo.json`, the supplied 32×32 PNG and
`snowwings.animation.json`. The original animation is retained in
`snow_feathers.source.animation.json`; Catmull-Rom rotation tracks are sampled at
120 Hz in the runtime animation for the existing linear sampler. The backpack
follows the torso and uses the existing backpack/cape obstruction behavior.

`tools/ExportSnowFeathers.java` exports the native mesh to
`/private/tmp/snow_feathers.json`; `python3 tools/RenderSnowFeathersPreview.py`
regenerates client and VPS thumbnails. Players need an updated client to render
this cosmetic. In-game appearance has not been verified.
