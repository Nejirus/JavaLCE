# Legacy Console 1.12.1 for Minecraft 1.11.2

Use Forge 13.20.1.2588 and Java 8. Replace the previous Legacy Console JAR.
LCE Look 1.1.3 is unchanged. OptiFine 1.11.2 HD U G5 remains optional and is
not redistributed.

- Ports the 1.17.1 build's world-loading, saving, joining, connection-animation,
  resource-reload and rotating-tip presentation to 1.11.2, using this build's
  existing PS4 panorama. The original progress textures, 80-frame connection
  timer, tips and layout are reused. The 1.17.1 startup shuffle, shared tip cursor
  and seven-second message timer are retained. Minecraft still controls completion,
  connection cancellation, errors and world saving.
- Keeps the PS4 panorama on main-menu Help & Options and settings, create-world,
  world-options, play/join and load-world menus. These views share the panorama
  renderer/timeline. The pause menu keeps the game visible behind it.
- Fixes a Legacy Overworld generation crash caused by PS4 natural pumpkin
  ID 257, which is absent in 1.11.2. It translates to native pumpkin ID 86 and
  preserves the generated facing. The failure value in the supplied log was
  131329 (ID 257, metadata 2).
- Handles both Forge's direct progress callback and OptiFine G5's reflective
  callback when rendering the loading screens.

Existing saves keep their seed, size and biome-scale settings. This is a
compatibility and presentation update; full PS4 1.55 seed parity remains
unverified. Reference/adaptation details are in LOADING-1121-REFERENCE.json.
See TESTING.md and docs/validation/1.12.1 for completed checks and their limits.
