# PS4 1.55 Nether — release 1.15.0

The reference is `Nejirus/mcps4155` at `95264b474a87a9eff55b2e0674a07c307a95f4d2`.
The recovered executable SHA-256 is `4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224`.
Routine addresses and adaptations are recorded in [PS4-155-NETHER.json](../PS4-155-NETHER.json).

## Generation

Legacy worlds now select a PS4 Nether generator through the common Forge provider hook. Default,
Flat and other ordinary world types keep their previous Nether generator. The End is unchanged.
Already saved chunks are retained. Newly generated chunks are marked `LegacyNetherTerrain155` so
the older border repair pass cannot replace their original surface RNG result on reload.

The port preserves the seven octave constructors, 5×17×5 density grid, original 128-block
interpolation, lava level, float rounding, surface noise order, chunk RNG, soul sand, gravel,
wart placement, rough bedrock floor/roof/walls, and LargeHellCaveFeature. The native surface
filler's swapped X/Z write is retained only in the literal comparison overload; runtime generation corrects this in 1.15.5. Wall dimensions remain Classic 288, Small 352,
Medium 512 and Large 640 blocks. Small's fortress piece check divides before rounding its
independent terrain extent, as the binary does.

Fortress placement preserves the guaranteed positive-quadrant candidate selected from 49 chunks.
Classic and Small use this candidate; Medium and Large additionally use the source's regular
16-chunk cell test. Each piece is rejected against the finite Nether box. Native bridge/castle
weight order, increased blaze-spawner/entrance/wart-room weights, limits, child order and 48–70
vertical assembly range are retained. Java's matching component classes supply block construction,
loot, entity spawning and saved-component IDs. Geometry verification covers each component's
type, order, direction, generation depth and all six bounding-box coordinates.

The native population caller includes its Z-based seed expression and freshly drawn fire/glowstone
loop limits. Quartz and magma use the recovered PS4 ore kernel. Fire, glowstone, mushrooms and
springs use the corresponding Java feature classes; Java fluid ticks and entity AI remain active.
The native comparison fixtures establish the listed kernel/layout results, rather than whole-world
bit identity for every decoration, loot roll or runtime simulation outcome.

## Reset Nether

The checkbox appears under More World Options when loading a save and uses the shared PS4 skins,
including Plastic v6. It is off by default and applies once. The original dialog offers **Don't
Reset Nether** and **Reset Nether**; Back cancels launch. The warning is extracted verbatim from
the original `MediaOrbis.arc` English language table (key `79240783`).

Confirming closes cached region handles before starting the integrated server. Only `DIM-1` and
the Nether fortress data are removed from active storage. Original files are retained under the
save's `legacy-nether-backups/<timestamp>-<id>` directory, together with original affected host
and player records. Replacements use atomic writes; an I/O failure attempts rollback and blocks
world launch. Invalid player NBT and linked dimension/player/data paths are rejected before regions
are moved. Overworld/End chunks, inventories, experience, and players in other dimensions are retained.

PS4's `resetNetherPlayerPositions` writes `DBL_MAX` to the Y coordinate of Nether players, causing
its loader to choose a valid Overworld spawn. Java lacks that loader branch: the adaptation writes
dimension 0, clears old vehicle/motion state, and uses a one-time login marker to place the player
at an unobstructed surface spawn. No reset runs on an open world or during an ordinary launch.

## Music and portal audio

The audio owner checks the current world's dimension before its active-stream early return. A
Nether/End transition stops the previous pool's owned stream and clears its inter-track delay.
Menus and the Overworld share a pool, preserving the existing startup, world-entry and pause behavior.

Java 1.11.2's Ender Eye insertion does not dispatch the newer fill/open effects. A common hook at
the successful server insertion return sends effect 1039 for fill and the original 1038 broadcast
once the portal shape is complete. Permission failures, occupied frames and client prediction do
not emit a second sound. The client maps these packets to three original eye-placement variants
and the portal-opening recording recovered from the pinned PS4 sound bank. World PCM remains
positional mono or original stereo; centered UI decoding remains unchanged.

## Validation

- 192 chunks across eight seeds and all four Nether sizes: exact block-byte hashes after base,
  surface and cave passes, including interior, edge and corner chunks.
- 36 original population caller traces with controlled feature callbacks and RNG consumption.
- 24 original quartz/magma vein traces, comprising 1,426 writes.
- 48 original fortress assemblies, comprising 6,148 pieces; all recorded geometry fields match
  in the reobfuscated Forge runtime.
- 16 complete in-bounds fortress candidate grids across four seeds and four sizes: 28 starts.
- Native Forge checks for the provider hook, ordinary-world preservation, successful/failed eye
  insertion effects, one portal-opening effect, and safe reset-player spawn.
- Unit checks cover all dimension-pool transitions, world PCM/channel integrity, ASM stack/frame
  verification, reset backups, player-data preservation and invalid-path/NBT rejection.

Only disposable QA saves are reset during development. Full seed parity for every simulation
outcome is not asserted. Existing saves need **Reset Nether** to regenerate their explored Nether
with the new terrain; their Overworld and End generation are not changed by this update.

## 1.15.5 surface coordinate correction

Both the PS4 1.55 port and the 1.95 port contained transposed surface-noise
indices and filler writes. The filler could add solid material to base air in
a different column, forming rectangular shelves at chunk edges. New 1.11.2
chunks now use consistent X/Z patch sampling and current-column filler writes.
The ordinary `buildSurfaces` overload remains the literal native comparison
entry; `LegacyNetherChunkGenerator` explicitly calls the corrected overload.
This intentionally differs from original surface hashes. The 192 literal
native fixtures still pass independently.

All 384 mod tests and 28 add-on tests pass. New checks cover 96 chunks over
three seeds, all four world-size wall faces and three actual Java generated
chunks. A before/after kernel volume for seed `foo`, Large size, and its slice
images are recorded under `validation/1.15.5`. Existing saved chunks are
retained. Use Reset Nether to replace explored terrain; the same seed, finite
size, base density/caves and structure placement rules are kept.
