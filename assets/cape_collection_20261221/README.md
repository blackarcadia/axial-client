# December cape collection

The supplied 320×512 artwork is preserved exactly on both broad faces. Matching side, top and bottom backgrounds were generated using imagegen with each original face as a reference. `catalog.json` records the product IDs and palette descriptions; `prompts.json` records the edge-generation prompts; `edge-sources.json` records the original generated files. Each named directory contains the reference face, generated edge sheet, and extracted edge strips.

Run `python3 tools/GenerateCapeCollection.py` to rebuild the 2048×1024 vanilla cape atlases in `src/main/resources/assets/axial_cosmetics/textures/entity`. This only crops, scales and packs the existing images. The store uses identical atlases with `_v1` filenames. No automatic ownership grants are included.
