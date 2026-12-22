# Account skin library

Open **Accounts**, select an account, then choose **Manage skin** (**Skin** on
small GUI scales). Minecraft 1.21, 1.21.11, 26.1 and 26.2 share the same local
collection in the launcher's application-data directory under `skins`.

The launcher-style grid contains a **Current skin** card, saved named skins and
nine default Minecraft characters. Each card has a rotatable 3D preview and a
**Use** action. Successfully applied saved/default skins show **In use** for the
selected account. The `...` menu provides **Edit**, **Duplicate** and confirmed
**Delete** for custom skins; built-in defaults can be duplicated but not removed.
Deleting a local entry never changes the account's online skin.

**New skin** opens a themed name/source/model form. Select **Source: PNG file**
or **Source: Username**. PNG mode provides Browse and a local path field;
username mode accepts a Java player name and a **Fetch skin** button. Lookup
uses the public Minecraft name/session/texture endpoints without an account
token, imports the player's Classic/Slim model and supports default skins.
Fetched skins enter the same preview, Save and Save & Use flow.

For PNGs, browse for a file (or paste a path),
preview it, choose Classic or Slim, then **Save** or **Save & Use**. Saving alone
does not call Minecraft's skin-changing API. The original PNG is copied into
the collection so the original upload can be moved or deleted. Edit preserves
the skin's identity; changing its image/model clears its old In use marker until
it is applied again. Renaming alone retains the marker. Online skins changed
outside Axial may differ from the last-used marker until reapplied here.

The **Current skin** card offers **Save current**, which retrieves the verified
account's active custom skin and opens the same named editor. Its `...` menu
includes **Reset to default** (with confirmation) and **Import launcher**. Import
reads PNGs embedded in `launcher_skins.json` or `launcher-skins.json` in the normal
Minecraft directory, skips unsupported/incomplete entries and deduplicates by
PNG contents and model. It never changes the official launcher files or reads
its login files. Old skins with no saved local PNG/launcher entry cannot be
recovered as account history; they can be added through New skin.

Collection metadata is versioned and written atomically. Immutable copied PNG
files and an OS file lock prevent concurrent client versions from overwriting
one another's entries. Names, filenames, collection counts and input sizes are
validated. Active markers are per Minecraft account, while saved skins are
shared. Account selection and existing Microsoft sign-in storage are unchanged.

Modern 64×64 and legacy 64×32 PNGs are supported (up to 1 MB); legacy skins use
Classic and expand mirrored limbs for the preview. The original bytes are sent
to Minecraft Services. Requests verify the selected UUID before mutation and
only send access tokens to `api.minecraftservices.com`; current-skin images are
downloaded separately from `textures.minecraft.net` without authorization
headers. Rejoin to refresh in-game skins after using a different skin.

References: https://minecraft.wiki/w/Launcher and
https://minecraft.wiki/w/Mojang_API#Upload_skin

Tests cover persisted skin/name/model copies, independent active accounts,
editing, duplication, deletion, concurrent instances, default textures, launcher
import and duplicate suppression, request contracts and responsive grid/editor
bounds. Live account upload/reset and in-game visual review remain manual checks.
