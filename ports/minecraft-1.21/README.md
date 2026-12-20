# Minecraft 1.21 client

This is the original Minecraft **1.21** client, using Java 21 and Yarn
1.21+build.9. Its installation is isolated in `clients/1.21`. The launcher's
1.21 family selector offers 1.21 and 1.21.11; existing installations stay in place.

## Build and package

From the repository root, with JDK 21 selected:

```sh
python3 ports/minecraft-1.21/fetch_dependencies.py
./gradlew -p ports/minecraft-1.21 :client:build -PappVersion=1.0.0
python3 ports/minecraft-1.21/assemble_distribution.py --build 1.0.0 \
  --client ports/minecraft-1.21/client/build/libs/axial-cosmetics-1.21-1.0.0.jar
./gradlew :test -Pwith121Client -PappVersion=1.0.0
```

Use the same appVersion for launcher and game bundles. Release CI builds this
payload on Java 21, embeds `client-bundles/1.21.zip`, and publishes the standalone
update asset `AxialClient-1.21.zip`. The normal distribution installer verifies
checksums, isolates updates, preserves player files, and refuses downgrades.

## Implementation

- Complete client/utils source port, with the original HUDs, crosshair editor,
  custom menus, custom items, cosmetics, accounts, replay and ownership services.
- Current animation format retained through source ports of Player Animation
  Library, Emotecraft and Bendable Cuboids. Original bundled emote UUIDs retained.
- Immediate entity/armor/cape rendering; detached wardrobe and emote mannequins.
- Native 1.21 GUI input adapters and original baked-model custom-item dispatch.
- Newer multi-axis model rotations are baked through a compatible transform,
  rather than discarded. GeckoLib 4 resource layout conversion runs during builds.
- Checksummed 1.21-compatible external dependencies. Great Scrollable Tooltips
  provides overflow scrolling; Toggle Sneak Hotkey is pinned to compatible 1.0.2.
  Unavailable/rejected research artifacts are excluded from the distribution.

See [THIRD_PARTY.md](THIRD_PARTY.md) for source-port provenance and licenses.

## Validation

The optional audit mod is excluded from production jars:

```sh
./gradlew -p ports/minecraft-1.21 -PportValidation :client:runClient
./gradlew -p ports/minecraft-1.21 -PportValidation :client:remapValidationJar
```

It forces all configured mixin targets to transform and checks detached preview
rendering in an offscreen framebuffer. The remapped validation jar can also be
added to an isolated production test installation. Never distribute that test mod.

Verified locally: production startup, all 104 configured mixin targets, 85 detached
mannequin/cape/accessory/emote/armor renders, all 19 bundled emote UUIDs, launcher regression tests,
actual payload installation/reinstallation through protected release classes, and
macOS packaging. Windows gameplay and live multiplayer sessions require separate
manual testing; successful compilation is not a claim that those have been run.
