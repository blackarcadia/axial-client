# Unified client updates

The normal automatic update prepares the client packs for Minecraft 1.21,
1.21.11, 26.1 and 26.2 from one release download. Switching versions reuses
those installed packs. Bundled packs are also prepared together, including
when the release service is unavailable. Vanilla game files and Java runtimes
are prepared when their version is selected; unselected games are not downloaded.

Publish one release with the existing release workflow. It builds both full
installers and `AxialLauncher-mac-update.zip` / `AxialLauncher-windows-update.zip`.
These update archives contain the replacement launcher JAR and all client packs,
without another platform runtime. The updater prefers the matching lightweight
archive and falls back to the full installer for older releases. The existing
launcher handover applies the replacement after the launcher closes.

Verified extracted downloads are reused from the update staging cache. A missing
or damaged cache triggers a fresh download. Every version retains its own
transactional installation, rollback and build checks; an unsuccessful version
does not prevent the other packs from updating.

Minecraft assets, libraries and version files with published SHA-1 checksums can
be reused across versions through `shared-downloads/sha1`. Files are checked
before reuse and copied independently. Mods, worlds and settings stay in their
version directories. Cache failures fall back to the normal verified download.

Game mod packaging excludes other version bundles and launcher artwork/video.
Release payload verification and distribution tests prevent these large files
from being accidentally nested in game mods again.

Validation: launcher and server tests plus `packageLauncherUpdate`, using
`-Pwith121Client -Pwith26Client -Pwith262Client`. Update regression tests cover
all-version preparation, repeat use, downgrade refusal, partial failures,
lightweight archive selection and invalid shared downloads. Local validation
runs on macOS; the release workflow also builds the Windows package.
