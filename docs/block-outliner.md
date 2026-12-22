# Block Outliner

Available in the mod menu under Visuals on Minecraft 1.21, 1.21.11, 26.1 and 26.2.

- Disabled initially. The main toggle controls the custom outline style.
- Configure changes outline colour (including the existing Chroma option) and thickness from 1 to 8 pixels in half-pixel steps.
- Settings include a preview and Reset. Reset restores the disabled state, purple colour and 2-pixel custom thickness.
- Settings persist in `config/axial-cosmetics-block-outliner.json`.
- Disabling passes through the original Minecraft colour and thickness. Native selection shapes, targeting and visibility remain in use.

Minecraft 1.21 uses a separate line buffer that reuses the native line render state; its custom width is scoped to the block selection draw and restored afterwards. Newer versions modify the native outline colour and width arguments before drawing or submitting the shape.

Automated checks cover persistence, malformed configuration recovery, bounds, exact disabled passthrough and native renderer hook targets on all four versions. Live in-game visual testing is still needed, especially for graphics or shader compatibility.
