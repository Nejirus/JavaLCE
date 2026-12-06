# Legacy Nether for Minecraft 1.17.1

The reference is `Nejirus/mcps4` at
`37e258085773f11599cf0ffe29119926769554b7` (PS4 1.95). The executable SHA-256 is
`c6089834fe1372854eed8f9acf2cb307f7009aaeb32ee303ce5bf6a1160786c8`.
The existing 1.11.2 Nether port supplies the starting implementation, checked
and adapted against the newer binary rather than assuming both versions match.

## Dimensions and terrain

| Overworld size | Nether width | Nether block range | Portal ratio |
| --- | ---: | --- | ---: |
| Classic | 288 | -144 through 143 | 3 |
| Small | 352 | -176 through 175 | 3 |
| Medium | 512 | -256 through 255 | 6 |
| Large | 640 | -320 through 319 | 8 |

The original 128-high noise, interpolation, soul-sand/gravel surfaces, natural
nether wart, rough bedrock floor/ceiling/walls and LargeHellCaveFeature are used.
NetherLevelSource entrypoints are `0x4b5e60` (base), `0x4b6c40` (surface) and
`0x4b7630` (density); the cave entry is `0x3e0990`. Unlike the 1.55 kernel, 1.95
checks for bedrock before its transposed filler, top replacement and wart writes.
Those guards are retained. Nether wart uses the original soul-sand surface draw.

Minecraft's four newer Nether biomes receive their Java surface and decoration
passes on this terrain. Nether Wastes retain the native surface. Modern
features may target bedrock; the native shell is restored after decoration,
and loaded boundary chunks have their solid outer faces checked. Survival and
creative left-click/break events cannot mine this dimension's bedrock. The
client hides Java's visible world-border wall for Legacy Nether profiles.

From 1.0.25, natural wart also applies to exposed soul sand in Soul Sand Valleys
after their modern surface pass. The Valley draw is reduced to `nextInt(40) == 0`
in 1.0.26 as requested; the original PS4 Nether Wastes draw remains one in 16.
The Valley pass uses the original
coordinate seed and X/Z column traversal, scanning downward through the 128-high
terrain. Plants start at age zero and require air above soul sand; soul soil,
occupied spaces and other biomes are excluded. Existing native plants remain.
This extends the native surface rule to the modern biome's floors at other
heights; PS4 1.95 did not have Soul Sand Valleys. The original terrain fixture
hashes remain unchanged.

The existing biome-size selection also controls Nether biome noise. Large is
exactly Java 1.17.1's Nether sampler. Medium samples at twice the horizontal
frequency and Small at four times. The biome membership, climate parameters
and vertical behavior are otherwise Java's; these five biomes are an adaptation,
not a claim that PS4 1.95 had the Nether Update.

The registered Java Nether dimension type is retained for save/network
compatibility. Entity portal entrypoints apply the source's size-dependent
ratio server-side. Ordinary world types and the End keep their generators.
Older Legacy saves acquire the Nether generator when their settings are read;
saved chunks are retained. Use Reset Nether to regenerate an explored Nether.

## Structures

`NetherBridgeFeature::isFeatureChunk` at `0x4a8de0` retains the seed-selected
positive-quadrant candidate from 49 chunks. Classic and Small use that start;
Medium and Large also use the native 16-chunk cell test. Piece factories use
the original finite-world box (including Small's independent rounding).

The 13 weight literals at `0x4d4636..0x4d47d7` and their order are recovered
without module startup. Increased blaze-spawner, entrance and wart-room
weights are preserved. The native start at `0x4a9270` supplies the reference
piece graph, rotations, depth and final 48–70 vertical assembly range. Java's
matching fortress piece classes handle block construction, saved IDs, loot and
mobs; each assembly gets its own weight records.

Bastions retain Java's templates and pool rules, including exclusion from
Basalt Deltas. Their candidate spacing and size restrictions use the fortress
algorithm on an independent stream, salted with Java's bastion salt. Its forced
candidate is mirrored into the opposite quadrant so it can fit alongside the
PS4 fortress in Classic worlds. This adaptation is necessary because PS4 1.95
has no bastion generator. Bastions are rejected if they reach the roof, exceed
the finite piece box or touch any accepted structure's horizontal bounding box.
Fortresses take priority; overlapping extra fortress assemblies are also rejected.
These constraints can leave a seed without a bastion, especially in smaller
worlds. Generation, structure references, saved starts and `/locate` use the
same accepted plans, independent of chunk visitation order.

Native references verify the candidate grid and individual fortress graphs;
the added collision filter intentionally may reject a native candidate. They
do not establish bit-for-bit identity for every modern decoration, loot roll,
mob simulation or mixed-biome chunk.

## Reset Nether

Load a save, choose **More World Options**, enable **Reset Nether**, then choose
**Load Game**. The original two-choice warning offers **Don't Reset Nether**
and **Reset Nether**; Back cancels launch. It is off by default and applies once.
The checkbox, panel and warning text use the existing PS4 pack-aware widgets.

Reset does **not** choose a new seed or shuffle fortress locations. PS4 1.95's
`McRegionLevelStorage::createChunkStorage` at `0x44ffb0` tests the app flag through
`0xafa490`, zeros dimension-1 region files, deletes the `data/Fortress` index,
relocates Nether players and reopens chunk storage with the existing metadata.
The getter's only direct callers are that storage path and the player-reset
wrapper at `0x2054a0`. The corresponding C++ implementation is
`Minecraft.World/McRegionLevelStorage.cpp` at LCE revision
`acff48c2c7e18406fd6000b56945746ca9a6eb69`.

The current mod already follows this policy. With the same generator version
and settings, the intended terrain and structure placement repeat. Regeneration
can differ after generator updates; that does not imply a new random seed.
`reference-tools/ps4/native_reset_nether195.py` executes the original reset branch
against explicit synthetic storage services. Eight cases verify enabled/disabled
reset behavior and unchanged metadata. It stubs the player-NBT worker and chunk
storage constructor and never starts the game. Additional Java tests preserve
all generation settings and seed fields through repeated resets. See
`validation/1.0.26` for these checks.

Reset runs only with the world closed and its session lock held. `DIM-1`
(including regions, entities, POIs and dimension data) and any old fortress
index are moved into `legacy-nether-backups/<timestamp>-<id>` inside the save.
Affected host/player records are copied there before replacement. I/O failures
attempt rollback and stop launch. Corrupt player NBT, missing world headers and
linked storage paths are rejected before moving regions.

Players saved in the Nether are moved to the Overworld spawn while keeping
inventory and experience. A one-time login marker adjusts them to an open
surface position. Nether respawn anchors and obsolete vehicle/sleep/motion
state are cleared as needed. Overworld/End player positions and their dimension
files are retained. This adapts the console loader's reset-position behavior to
Java's string dimension keys and saved-player schema.

## Evidence

- `LegacyNetherTest`: 192 full chunk hashes after base, surface and cave passes
  across eight seeds and all four widths; walls, corners and natural wart included.
- 16 complete native candidate grids (28 starts), four seeds and all world sizes.
- 48 original fortress assemblies (6,148 pieces): type, order, rotation, depth and
  all six bounding-box coordinates match.
- Runtime plans: 48 size/biome-scale/seed profiles, checking bounds, the guaranteed
  fortress and cross-structure collisions. Real chunk generation, `/locate`,
  saved starts, wall closure and creative bedrock events are checked separately.
- Reset tests cover exact backup bytes, Nether POI removal, preserved End/player
  records, relocation, anchors, invalid NBT and linked paths.

Reproduce native fixtures using `reference-tools/ps4/native_nether195.py` and
`reference-tools/ps4/native_nether_fortresses195.py`. Both isolate original kernels
against explicit synthetic services; neither runs game/module startup. Runtime
and release evidence is under `validation/1.0.24` and `RELEASE-1.0.24-RESULTS.json`.

## 1.0.27 coordinate correction

The literal 1.95 surface routine reads patch arrays and writes filler with
transposed X/Z indices. In the Java mixed-biome adapter this can fill base air
in a different column, producing rectangular shelves terminating at chunk
edges. Runtime surface generation now samples and writes the current world
column consistently. The literal overload is kept solely for original-binary
fixture comparison; those original hashes do not assert identity of corrected
runtime surfaces. Both generation and bedrock-mask reconstruction use the
corrected pass.

The native/modern surface boundary also uses the modern builder's block-level,
height-aware biome lookup, instead of the unjittered quart-biome grid. This
avoids square restore boundaries between Nether Wastes and the newer biomes.
The original density lattice/interpolation, cave kernel, finite walls, structure
rules and wart rates remain in use.

Seed `foo` (101574), Large world, Large biomes was regenerated and compared over
128 by 64 by 128 blocks, including (53,35,-2) and (-32,34,-30). Slice images and
before/after hashes are recorded under `validation/1.0.27`. Tests cover 96 chunks
across three seeds and all four finite wall sizes. The original literal kernel
still passes its separate 192-chunk fixture suite. The corrected generator
affects newly generated chunks; use Reset Nether to replace explored terrain.
