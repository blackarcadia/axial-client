# Minecraft 26.1 client

This standalone Java 25 project ports the Axial client and AxialUtils to
Minecraft **26.1 exactly**. The root project still builds Minecraft 1.21.11.
Artwork, textures, custom pack assets, emotes and launcher sources are shared;
26.1-specific Java APIs, mixins and resource schema overrides live here.

## Build the distribution

Use a complete JDK 25, then run from the repository root:

```sh
python3 ports/minecraft-26.1/fetch_dependencies.py
./gradlew -p ports/minecraft-26.1 :client:jar -PappVersion=1.0.0 -PappChannel=dev
python3 ports/minecraft-26.1/assemble_distribution.py --build 1.0.0 --client ports/minecraft-26.1/client/build/libs/axial-cosmetics-26.1-1.0.0.jar
python3 ports/minecraft-26.1/verify_assets.py --client ports/minecraft-26.1/client/build/libs/axial-cosmetics-26.1-1.0.0.jar
```

The ZIP is `client/build/distribution/AxialClient-26.1.zip`. It contains the
client (including AxialUtils) and all 22 pinned companion mods. Every downloaded
jar is checked against its pinned SHA-512; the installation manifest records
SHA-256 for every payload jar. Dependency filenames sometimes mention 26.1.1
or 26.1.2; their actual metadata accepts exact 26.1 and the combination has
been resolved by Fabric Loader. Never copy the legacy mod jars into this client.

Build the shared launcher with `-Pwith26Client` and the same `appVersion` to
embed the ZIP. Release CI builds the port on JDK 25, then builds/packages the
launcher on JDK 21. The ZIP is also published as a separate update asset.

Local packaging needs a complete JDK with `jmods`, `jlink` and `jpackage`.
Set both `JAVA_HOME` and `PATH` to that JDK before running `jpackageMac`.
An installation without `jmods` cannot supply ProGuard's Java runtime classes.
The local Temurin 25 installation lacks `jmods`; using a complete JDK 21
cleared the macOS packaging failure. Set `PATH` as well as `JAVA_HOME`, since
the packaging tasks invoke `jlink` and `jpackage` from `PATH`.

## Launcher behaviour

Players select Minecraft 1.21.11 or Minecraft 26.1. The selection persists.
The existing `client` directory remains the legacy installation; 26.1 uses
`clients/26.1`. Mods, saves, options and update manifests stay separate.
Launcher accounts and launcher preferences are shared. Selection is locked
while preparation or launch is running. Java 25 is provisioned separately
when the launcher's current Java runtime is too old for 26.1.

Launcher updates are checked with either version selected, independently of
the installed game payload. The platform release is downloaded and verified,
then the existing launcher migration helper applies it after the launcher
closes. Players reopen the launcher to use the new build; no manual reinstall
is needed. Launchers shipped before this fix only check launcher updates on
the 1.21.11 path: select that version once, allow its updater to finish, then
close and reopen to receive this fix.

The 26.1 installer stages and verifies the full distribution before replacing
managed mod files. Failed commits restore the previous mods. Wrong game
versions, bad checksums, release-build mismatches and downgrades are rejected.
Unmanaged user mods and saves are preserved.

## Validation and release checks

- Both port subprojects compile and the production distribution assembles.
- The full root suite (651 tests) and server suite (22 tests) pass on JDK 21
  and JDK 25. Both platform release jobs now run the full suites.
- macOS packaging succeeds with a complete JDK 21. The packaged launcher
  opens, displays the 26.1 selection and separate game directory, and starts
  preparing a fresh profile. With verified cached vanilla assets, preparation
  completes, Java 25 is provisioned and Launch becomes enabled. This does not
  establish a successful authenticated game launch.
- Packaging with `-Pwith26Client` now runs `verify26ReleaseInstaller`: the
  obfuscated release installer installs and verifies all 23 mods twice using
  the actual trimmed Java runtime in a disposable build directory.
- The isolated development client reached its title screen with GeckoLib
  loading 26 models and one neutral animation, without resource-loading errors.
- The user confirmed the mod features menu and account switcher open and look
  correct in the isolated 26.1 client.
- Release CI verifies the exact client jar before assembling its distribution.
  Asset verification checks 3,781 client/pack files in the production jar.
  Bed fallback models use the new vanilla schema; custom dispatch entries
  remain identical. The required pack uses resource format 84.
- Static mixin audit checks 103 targets. Its remaining warning is an inactive
  optional AxialUtils cosmetic menu mixin, absent from the bundled mixin list.
- Launcher tests cover persistence, selection races, directory isolation,
  transactional installation, bad payload rejection, client/release version
  matching and rollback. Passing
  `-Pwith26Client` also tests installation of the real distribution ZIP.

Before public release, complete live in-world checks for worn models/cosmetics,
first-person Duck Hands, emotes, custom items and shaders, and a packaged
launcher smoke test on both macOS and Windows. A successful title-screen or
unit test does not establish full gameplay parity. Do not represent these
remaining manual/platform checks as completed.
