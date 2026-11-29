# Legacy Console 1.12.0 for Minecraft 1.11.2

Use Forge 13.20.1.2588 and Java 8. Replace the previous Legacy Console JAR;
clients and servers must use the same mod version. LCE Look 1.1.3 is unchanged.
OptiFine 1.11.2 HD U G5 is optional and is not redistributed.

- Adds the Legacy Overworld generator from the PS4 generation work in the
  1.17.1 build. World sizes are Classic (864×864), Small (1024×1024), Medium
  (3072×3072), and Large (5120×5120), with three biome scales.
- More World Options now has the console size and biome-scale sliders, seed
  entry, balanced-seed search, structures, and bonus chest. Superflat is hidden
  while Legacy is selected. Game Options retains fire spread and host privileges.
- Saves the generation version, size, scale and seed in each world's level.dat.
  Explicit seed `0` works. Bounds stay centered on the origin for every seed.
- Ports PS4 terrain, surface, air caves/ravines, ore and vegetation kernels,
  population order, spawn selection, lakes, dungeons, and snow/ice to Java 8
  and the native 1.11.2 chunk APIs.
- Uses 1.11.2's existing blocks, biomes and structures. Later ocean biomes,
  aquatic structures, bamboo, berries, beehives, copper, geodes, and deepslate
  are excluded. Nether and End generation retain native 1.11.2 behavior.
- Legacy maps use the PS4 grid. A player's first map uses scale 3 and later
  blank maps use scale 0; that history persists per world. Maps leave the area
  beyond the world limit blank, including Classic's 10-pixel inset at scale 3.
- Village locating follows the same finite spacing used for generation.
- Keeps the finite border invisible and sends the destination dimension's
  border to clients, so the Legacy limit does not follow players into the Nether.

New world creation defaults to Legacy, Large world size and Small biome scale.
Choose another World Type in More World Options for normal Java generation.
Existing non-Legacy worlds keep their existing generator and map alignment.

The kernels are carried over from the audited Java PS4 translation, with
mcps4155 cross-checks recorded in `PS4-WORLDGEN-1120-REFERENCE.json`. Native
1.11.2 structure pieces, fossil templates, bonus chest, lighting and block-update
behavior remain compatibility adapters. **Full PS4 1.55 seed parity is not
established.** This release does not claim otherwise.

See TESTING.md and docs/validation/1.12.0 for the release checks and their limits.
