# PS4 1.55 Legacy Overworld structures

The reference is the PS4 1.55 executable at revision
[95264b4](https://github.com/Nejirus/mcps4155/tree/95264b474a87a9eff55b2e0674a07c307a95f4d2).
Addresses below are relative to the loaded image.

| Feature | Routine | Recovered rule |
| --- | --- | --- |
| Villages | `0x59efe0`, `0x5a1950`, `0x5a1bc0`, `0x59f4e0` | Grid spacing is 16 chunks below a world width of 128 chunks and 32 otherwise. Separation is 8. The center must be in plains, desert, savanna or taiga. Houses and roads have a second area check before either work list accepts them. Village bounds must fit the world. |
| Scattered temples and huts | `0x49c740`, `0x49c9e0` | The same two grid sizes use a different salt. The center block biome determines eligibility and piece type. |
| Monuments | `0x18f080`, `0x18f740`, `0xa4070` | Sample distinct positions in a 32-chunk cell, inside the three-chunk edge margin. The deep-ocean test covers radius 8 and the water-biome test covers radius 29. |
| Mansions | `0x5e0a30`, `0x5e0ef0`, `0x5e14b0` | Sample 32- or 80-chunk cells. Test roofed forest and its mutation at radius 4, then the terrain variation of surrounding biomes at radius 32. Try successive rotations until the footprint fits. |
| Igloo geometry and state | `0x4c4900`, `0x4cd070`, `0x4cd280`, `0x4c4d70` | Ground sampling uses the centered 16-by-16 box. Rotation and basement choice are stored with the piece. Template writes use the population clip. |
| Fossils | `0x14ec40` | The existing 1.11.2 adapter uses the same chunk seed salt 987234911, eight bone/coal pairs, and minimum sampled surface height minus 15–24 blocks, clamped to Y 10. Its original square sampling loop is preserved. |
| Room layouts | `0x1914c0`, `0xc719f0`, `0x5e2b90`, `0x5eadf0`, `0x5ec5d0` | Monument and mansion room order uses a descending shuffle with a random index strictly below the current index. The mansion floor grid and template placer receive separate copies of the post-rotation random state. |
| Mineshafts | `0x3324e0`, `0x3fb210` | Per-chunk seed mixing, the discarded first draw and the distance-weighted chance agree with Java generation. The finite locator uses the same draws. |
| Strongholds | `0x520660`, `0x520dd0`, `0x32a2c0` | Use the original base biome table and single-precision full-turn constant in the single-stronghold position search. |

Witch huts require swamp biome 6. Igloos require ice plains 12 or cold taiga 30. Both use the scattered-feature cells, including the compact-world grid.

The region seed uses grid indices for villages and scattered structures, and the origin chunk of the grid cell for monuments and mansions. PS4 tries 60 distinct positions on Classic and Small worlds and 40 on Medium and Large. The first viable position wins.

Run the [reference harness](reference-tools/ps4/structure_vectors_155.py) with the 1.55 executable on x86-64 Linux. It runs the original candidate and shuffle routines for controlled inputs. The regression tests use these outputs. The inputs supply synthetic biome predicates, so those tests establish candidate order, boundary handling and room shuffle order independently of the biome layer implementation.

The shared structure transformer runs on both integrated and dedicated servers. New igloos and monuments have separate saved IDs, so previously saved structures keep their original piece types.

Java 1.11.2 still supplies most structure components and block placement. Of 114 PS4 mansion and igloo templates inspected, 112 matched Java's parsed NBT, one igloo sign used a different text encoding and PS4 included an additional corridor template. Full generated structures and seed parity still need independent comparison with PS4 worlds.

A [direct village/temple geometry audit](PS4-155-VILLAGE-TEMPLE-AUDIT.md) in
1.13.7 found and corrected per-piece village boundary checks. Its native
comparison covers complete piece graphs and temple footprints with shared
biome inputs; the remaining full-save/terrain parity limit still applies.
