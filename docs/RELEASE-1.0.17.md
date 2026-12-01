# Release 1.0.17

Minecraft 1.17.1 / Forge 37.1.1. Update Legacy Console and the optional server
Join Compatibility add-on together to **1.0.17**.

Village child rotations, occupancy, biome-category style and complete-graph
finite validity now follow recovered `mcps4` routines. Mansion stages use the
native independent random copies. Outpost accessories use the recovered jitter,
center-ground placement and wet/steep-ground rejection. Hut and temple facings
and bounds, their sea-level-clamped ground average, and igloo template origins
and rotations are corrected from the original executable. A stray static
compass-frame override rejected by the existing regression test is removed.

Eight Large-world villages across two seeds match all **553 ordered pieces**
against the recovered assembler. Village grids match all four world sizes across
four seeds. For **tung / Classic / Small**, all 2,916 playable chunks are checked:
14 grid candidates, nine biome-eligible starts, and exactly seven accepted
villages. The previous build incorrectly retained truncated villages at start
chunks `(-14,-26)` and `(0,-27)`; PS4 rejects their complete graphs at the boundary.
All **418 pieces** in the accepted tung villages match, including X/Y/Z,
rotation and bounds, both in the regression comparison and the production
server's saved NBT.

Validation: **489 automated tests passed**. Eleven native fixture files reproduce
byte-for-byte from the pinned reference. Production reobfuscated JARs loaded
on Forge 37.1.1 / Java 17, generated and saved the tested worlds, reloaded a
Large save, and admitted a vanilla client using Join Compatibility. See
[the audit](PS4-STRUCTURES-117.md) and `RELEASE-1.0.17-RESULTS.json` for inputs,
entry points and test boundaries. Original PS4 world saves and every placed
block/state are not compared. Client rendering/OptiFine/controller tests are
retained from earlier releases and were not repeated in this structure pass.

Use a new Legacy world to evaluate the changes. Previously generated chunks
and extra villages already present in a save are not removed.
