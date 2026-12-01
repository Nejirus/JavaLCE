# PS4 1.55 village and temple geometry audit

Reference: [Nejirus/mcps4155 at 95264b4](https://github.com/Nejirus/mcps4155/tree/95264b474a87a9eff55b2e0674a07c307a95f4d2).
Executable SHA-256: `4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224`.

Version 1.13.7 fixes a village boundary difference found by running the original
PS4 assembler. The old adapter applied the biome check to pieces, but checked
the finite boundary only after assembling the whole village. PS4 checks each
candidate before the collision test and before constructor random draws.
Its road search retries a shorter length when a candidate crosses the boundary.
The old adapter could instead reject the finished village entirely.

The nine house/farm factories, the lamp factory and the road search now use
the original interior test: `minY > 10`, both minimum horizontal coordinates
strictly above `1 - halfWorldWidth`, and both maxima strictly below
`halfWorldWidth - 1`. Standard Java worlds retain their original collision test.
This affects new structure generation; saved piece graphs remain in use.

| Native routine | Checked behavior |
| --- | --- |
| `0x3324e0`, `0x52c0c0` | World/chunk random mixing and the discarded draw before start creation |
| `0x59efe0`, `0x49c740` | Village and scattered-feature grids, compact-world spacing, negative coordinates and salts |
| `0x59f240`, `0x5a0200` | Village piece weights, counts, road-first work lists and random list removal |
| `0x5a08d0` through `0x5a1450` | Nine building/farm factories and boundary checks before construction |
| `0x5a1880`, `0x5a1ef0` | Lamp bounds and shrinking road candidates |
| `0x5a1950`, `0x5a1bc0` | Depth/distance limits, biome acceptance and work-list insertion |
| `0x4c4ef0`, `0x4c8690`, `0x4cbb90` | Desert temple, jungle temple and witch-hut footprint/orientation constructors |
| `0x5a2530` | Ground-average loop: inclusive footprint, population clip, minimum ground height and integer averaging |

The native oracle runs the original geometry and random routines directly on
x86-64 Linux. Its service shims supply allocation, initialized direction identity
objects, world size and the Java port's quart-biome samples. The biome palette
lookup uses neutral plains; this audit compares geometry, not building materials.
The only RTTI shim classifies roads for the native validity count. Game startup,
block placement, decoration and entity spawning are not executed by the oracle.

The Java fixture loads the real transformed Minecraft village classes and calls
`MapGenVillage.Start`. It supplies a world object only for its biome provider.
It adds no geometry or placement behavior. Neither fixture is shipped in the mod.

| Comparison | Result |
| --- | --- |
| Full candidate grids with uniformly eligible biomes | 32 grids match in count and coordinates, covering four seeds, all four world sizes and both feature types |
| Village graphs | 347 match, comparing all 3,693 pieces by class, six bounding-box coordinates, facing, depth and list order |
| Temple/hut footprints | 287 match: 141 desert temples, 38 jungle temples and 108 witch huts; all four horizontal facings are represented |
| Previous village behavior | 15 graphs differed; 11 valid villages were rejected by the old final-boundary check |

Village and temple samples use seeds 0, 9, 12345, -23456 and WUBZY (82944867),
all four world sizes and all three biome scales. Village selection includes the
four closest candidate starts to an edge and the four farthest, or all starts
when fewer exist. Temple sampling includes every eligible desert/jungle/hut
candidate in these configurations. Candidate-grid oracle vectors are retained
in `src/test/resources/ps4-155-structure-candidates.json` and checked by JUnit.

One concrete failure was seed 0, Classic size, Small biomes, village chunk
(-27, 18). PS4 accepts four pieces and a valid village. The old Java graph had
six pieces extending past the world boundary and was rejected. The corrected
graph matches PS4. WUBZY has another affected village at that same chunk.

## Reproduce

With Java 8, the project's normal ForgeGradle setup and the reference executable:

```sh
./gradlew ps4GeometryAuditInputs -I docs/reference-tools/ps4/geometry-audit.init.gradle
python3 docs/reference-tools/ps4/village_geometry_155.py /path/to/eboot.bin build/ps4-geometry-audit/cases.json build/ps4-geometry-audit/native-comparison.json
```

The optional fourth script argument writes the complete candidate-grid oracle
vectors. The Gradle fixture and its transformed test-only classes stay under
`build/ps4-geometry-audit`. The executable hash is required before native calls.

## Scope

These comparisons establish structure geometry and random sequencing **for the
same biome inputs**. Their bounding-box Y values are the constructor positions,
before terrain adaptation. The follow-up below independently checks the
ground routines with controlled surface heights. Final terrain-derived Y
coordinates and every placed block have not been compared
against an independently generated PS4 save. The older terrain/biome kernels
still need that separate end-to-end seed-parity check. Decoration, loot and
villager spawning are outside this geometry comparison.

## Follow-up: ground adaptation and building bodies

The unchanged Minecraft ground routines were compared directly with native
`0x5a2530` (village average) and `0x4c4d70` (scattered-feature adaptation).
All **720 cases match**: six base heights, constant and uneven surfaces, three
footprints, five coordinate/surface salts, and full, partial and empty clips.
The comparison includes the returned average, acceptance result and all six
coordinates after the temple offset. It exercises the different ground floors
(village: dimension average minus one; temples: dimension average), inclusive
sampling, integer averaging and the no-samples branch. It supplies surface
heights as world-service inputs; it does not replace the averaging/offset code.

```sh
python3 docs/reference-tools/ps4/ground_height_155.py generate /path/to/eboot.bin build/ps4-ground-audit
./gradlew ps4GroundAudit -I docs/reference-tools/ps4/geometry-audit.init.gradle
python3 docs/reference-tools/ps4/ground_height_155.py compare build/ps4-ground-audit
```

The [ground report](validation/1.13.7/structure-ground-audit.json) records the
reference and input hashes. This fixture is optional and absent from releases.

A separate local tracer compared the native building-body routines with
Minecraft's existing bodies. Fourteen default/neutral-palette instances match
in **14,872 primitive commands**: seven houses/public buildings, both farms,
the lamp, well, desert temple, jungle temple and witch hut. Checked values are
local block coordinates and registry names, clearing/foundation columns,
door/chest/dispenser positions and resulting bounds. The jungle temple's
random cobblestone/mossy-cobblestone choices match with the same random seed.
The [body report](validation/1.13.7/structure-body-audit.json) records each type
and trace hashes. It normalizes native flowing-water source blocks to Java's
still-water source material and ignores independent foundation-column order.
Block-state properties, biome palettes, random building variants, entity
spawning, loot contents and settled blocks in a complete world are not covered
by this body trace.

These follow-up checks found no ground-offset or building-coordinate change
needed in the checked routines. They retain the existing 1.13.7 runtime and
1.3.12 compatibility add-on; no biome or terrain generation was changed.
