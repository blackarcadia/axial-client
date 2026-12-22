# Account skin manager

Open **Accounts**, select a saved account, then choose **Manage skin** (labelled
**Skin** on small GUI scales). This is available in 1.21, 1.21.11, 26.1 and 26.2.

Choose a PNG through the native file picker, or paste a local path and click
**Preview skin**. Rotate the native player preview and choose **Classic (wide)**
or **Slim** before clicking **Apply skin**. Modern 64×64 and legacy 64×32 PNGs
are supported; legacy skins use Classic. The preview mirrors the legacy limbs
into the modern layout, while the original PNG bytes are uploaded unchanged.
Files over 1 MB, invalid PNGs and other dimensions are rejected before upload.

**Reset skin** asks for a second click before removing the custom skin. Successful
changes refresh the account manager's skin lookup. Rejoin a server to refresh
in-game player skins; Mojang profile propagation and other clients' caches may
cause a delay.

The selected saved account is refreshed using the existing Microsoft sign-in
store. Its profile UUID is checked against Minecraft Services before mutation.
Skin edits do not switch the running session or the startup account. Tokens are
sent only to `https://api.minecraftservices.com`, redirects are disabled, requests
have timeouts, and remote error bodies are not surfaced or logged. Uploads use
multipart `variant` and `file` fields at `/minecraft/profile/skins`; reset uses
DELETE `/minecraft/profile/skins/active`.

Reference: https://minecraft.wiki/w/Mojang_API#Upload_skin

Automated coverage validates PNG dimensions/size, original upload bytes,
Classic/Slim multipart fields, account mismatch and expired-session handling,
rate-limit messages, reset requests, legacy preview conversion, and responsive
control bounds. These tests use an injected fake transport and do not change
real Minecraft profiles. Live account upload/reset and in-game visual review
remain manual checks.
