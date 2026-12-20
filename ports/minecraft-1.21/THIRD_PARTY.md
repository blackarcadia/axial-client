# Source ports

This backport includes modified source recovered from the exact artifacts already
bundled by Axial. Minecraft compatibility changes are maintained in this directory.
The source is provided alongside the distributions; upstream ownership is retained.

- Player Animation Library 1.1.10+mc1.21.11, Zigy/dima_dencep, MIT.
  Upstream: https://github.com/PlayerAnimationLibrary/PlayerAnimationLibrary
  Changes: immediate entity rendering, 1.21 model/input/resource APIs, first-person
  animation context and detached previews. License: animation/src/main/resources/LICENSE.
- Emotecraft 3.2.0-b.build.159, KosmX/dima_dencep/ZigyTheBird and contributors,
  GPL-3.0. Upstream: https://github.com/KosmX/emotes
  Changes: 1.21 GUI/network/world adapters, permission API and detached mannequin.
  License: emotes/src/main/resources/LICENSE.
- Bendable Cuboids 2.0.1+mc.1.21.11, KosmX/Zigy, MIT.
  Upstream: https://github.com/PlayerAnimationLibrary/BendableCuboids
  Changes: 1.21 model baking and immediate arm/cape rendering hooks.
  License: bendy/src/main/resources/LICENSE.

AxialUtils sources were recovered from Axial's own bundled artifact. Shared Axial
client sources and assets retain their existing license. The pinned external mod
jars and their embedded libraries retain their original metadata and notices.
