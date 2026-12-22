# December 2026 cape collection

Twelve cape IDs and PayNow product IDs are recorded in `../../assets/cape_collection_20261221/catalog.json`. Client support is registered in Minecraft 1.21, 1.21.11, 26.1 and 26.2. The API catalogue uses the supplied face images; the webstore uses native cape previews with the same six-surface texture atlases as the client.

The catalogue entries, product mappings and public images were deployed to the existing API server on 21 December 2026 UTC. Deployment merged these entries into the live JSON files, retained all other entries and settings, and backed up the originals before atomic replacement. Existing player grants and the database were unchanged. The isolated PayNow suite passed 163 checks, including the twelve new purchase/refund mappings; all twelve public images matched the local files over HTTPS and the live cosmetics endpoint remained healthy.

The webstore production build is in `/Users/blackarcadia/IdeaProjects/axialclientwebsite/dist` for the owner's normal upload process. All twelve products were confirmed in its public product feed. Upload the rebuilt site and release the updated client before expecting the new capes to appear everywhere. Older clients do not recognise the new cosmetic IDs.
