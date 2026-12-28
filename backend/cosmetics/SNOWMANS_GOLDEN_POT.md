# Snowmans Golden Pot

Cosmetic ID `snowmans_golden_pot`, category Pets, slot PET. Private catalogue cosmetic: no PayNow product mapping or storefront listing.

The supplied 32x32 texture is unchanged. The model is translated 12 model pixels sideways and 24 upwards to sit beside the player's shoulder; original geometry is retained as `snowmans_golden_pot.source.geo.json`. The supplied two-second blinking/coin animation uses the existing pet sampler, with normalized vector keyframes and the source animation retained. All four supported versions register the pet and its preview picking mesh.

The thumbnail shows the coin animation at 0.5 seconds. VPS merge package: `output/snowmans-golden-pot-vps-update.tar.gz`. Deployed to the VPS with a dated catalogue backup; no store product mapping or player grants were added. Minecraft 1.21 and 1.21.11 model/selection checks passed. The 26.1 and 26.2 checks were blocked by a Codex approval-review sign-in error.

Updated 2026-12-28 with `potofgoldupdated.geo.json`: smaller supplied geometry, retaining the existing shoulder translation. The supplied texture and animation match the prior assets. Regenerated the wardrobe/API thumbnail through the native animated mesh; client pet test and export passed.

The updated preview was deployed to the VPS and its SHA-256 matched the local image. Previous live preview: `/opt/axial-cosmetics/snowmans_golden_pot-preview-backup-20261228.png`.
