# Minecraft 26.2 client

Separate exact-26.2 Fabric client, based on the 26.1 port. The launcher offers
1.21.11, 26.1 and 26.2; each has its own mods, saves and installation manifest.
26.2 uses `clients/26.2`. Accounts and launcher preferences remain shared.
Java 25 is provisioned automatically through the same verified runtime cache.
The existing launcher auto-updater delivers the new selector.

## Build

Use a complete JDK 25. This port has its own Gradle 9.6.1 wrapper and Loom
1.17.21; the older builds keep their existing wrappers and tooling.

```sh
python3 ports/minecraft-26.2/fetch_dependencies.py
./ports/minecraft-26.2/gradlew -p ports/minecraft-26.2 :client:test :client:jar -PappVersion=1.0.0 -PappChannel=dev
python3 ports/minecraft-26.2/verify_assets.py --client ports/minecraft-26.2/client/build/libs/axial-cosmetics-26.2-1.0.0.jar
python3 ports/minecraft-26.2/assemble_distribution.py --build 1.0.0 --client ports/minecraft-26.2/client/build/libs/axial-cosmetics-26.2-1.0.0.jar
```

Then build/package the shared launcher on a complete JDK 21 with
`-Pwith26Client -Pwith262Client` and the matching appVersion. Both distribution
ZIPs must already exist. CI builds and verifies all three versions and publishes
`AxialClient-26.1.zip` and `AxialClient-26.2.zip` alongside platform launchers.
The obfuscated release installer probe runs separately against each bundle.

## Compatibility work

- GUI screen access moves to Gui, with HUD hooks targeting Hud.
- Camera access, chunk invalidation and entity registrations use 26.2 APIs.
- Account switching recreates the friends service and stops the old polling task.
- Glint transforms use 26.2 dynamic uniform preparation; item glint hooks target
  the new foil-buffer path. Hand scaling and rain-particle hooks follow moved APIs.
- Emotecraft packet/wheel integration uses its 26.2 interfaces. Temporary emote
  files stay outside the watched directory. Replay controls use instance callbacks.
- Resource pack format is 88. Vanilla bed fallbacks use 26.2 composite models;
  all custom dispatch entries remain intact and decode through Minecraft's codec.
- The wardrobe mannequin/cape assignment fix and explicit Crosshair menu entry
  are included, with their regression tests.

The lockfile deliberately pins Sodium 0.9.2 with Iris 1.11.4: Sodium 0.9.4
rejects that Iris version. Bendable Cuboids 2.0.4 matches Player Animation
Library 1.2.10; Bendable Cuboids 2.2.0 requires a newer incompatible library.
Emotecraft 3.4.0 build 178 is the matching exact-26.2 integration target.
All downloaded dependencies are pinned and checked by SHA-512.

## Verification limits

Production assets and bundle integrity, unit tests, static selector auditing,
actual startup and deferred mixin loading are checked locally. One static-audit
warning concerns the same inactive optional AxialUtils menu mixin as 26.1.
Startup still reports inherited custom model/texture warnings also present in
26.1. No full visual gameplay or Vulkan parity is claimed.

Before public release, check the actual packaged 26.2 game launch, server join,
wardrobe skin/capes, Duck Hands, emotes, custom items, crosshair editing, shaders
and recording in-world on macOS and Windows. Do not treat a successful build or
title-screen startup as complete feature parity.
