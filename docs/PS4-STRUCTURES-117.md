# PS4 structure generation in JavaLCE 1.17.1

## Village placement recovered again for 1.0.18

The test enumerates every playable chunk, including the outermost row and column at each edge. Across nine complete seed/size/biome configurations it compares the individual grid candidates, biome-qualified starts and saved starts. See the per-world counts and coordinate file in [the release notes](RELEASE-1.0.18.md).

| PS4 routine | Behavior exercised |
| --- | --- |
| `0x753c20`, `0x7541b0`, `0x404290` | A fresh village feature, signed grid cells, two ordered random draws with salt 10387312, spacing 16 for worlds under 128 chunks wide and 22 otherwise |
| `0x753100`, `0x3e0d20`, `0x8e050` | Original biome lists, seed-driven layer construction and area viability |
| `0x506dd0`, `0x180290`, `0x1801c0` | Base-terrain preview, solid height and non-air height |
| `0x3df5b0`, `0x6ba740`, `0x754370` | Per-chunk feature seeding, constructor dispatch and the successful save callback |
| `0x754540`, `0x5579a0`, `0x558130`, `0x754c40` | Town center, recursive piece expansion, child requirement and inclusive finite bounds |

Run the following from the source root on Linux x86-64 with a C compiler and the pinned PS4 files. The export checks their SHA-256 hashes. Each profile starts with an empty structure cache. The native grid pass visits every playable chunk with the biome gate open. Each hit is then passed to the original dispatcher with real PS4 biome and height queries. A radius of zero runs the dispatcher once at the specified chunk. This avoids counting the same start during neighboring visits.

```sh
python3 docs/reference-tools/ps4/export_village_worlds.py --eboot /path/to/eboot.bin --libc /path/to/libSceLibcInternal.sprx --output-dir /tmp/ps4-villages
```

The comparison runs the binary routines on a host. Original template data, pool lookup, jigsaw connector access, piece storage and save observation use the documented adapters. A retail PS4 world save would provide an additional end-to-end check on these services, decoration placement and final blocks. The older recorded Java biome/height inputs below describe the 1.0.17 procedure. The 1.0.18 exporter generates both from the PS4 seed independently.

## Historical 1.0.17 comparison

This audit targets `JavaLCE` **main**, Minecraft **1.17.1**, and
`Nejirus/mcps4@37e258085773f11599cf0ffe29119926769554b7`.
It does not use the older `mcps4155` executable or change biome generation.
Only the Legacy Overworld dispatcher calls these structure assemblers.

## Corrections

- Villages initialize child rotations as clockwise 90°, 180°, counterclockwise
  90°, none, before the original biased descending shuffle. Internal occupancy
  is reserved before the biome-corner veto. Finite bounds validate the whole
  assembled graph, inclusively at both world faces, and an isolated town center
  is not a valid village. Desert hills and other variants choose their style
  using the biome category rather than only a single biome ID.
- Mansion grid and template-placement stages receive separate uniform Random
  copies. Grid construction must not advance the placement stream. Mansion
  rotation checks use strict containment at both finite-world faces.
- Outpost accessories use the center height, reject steep/wet ground, and use
  jitter in `[-4,3]`. Towers retain the native midpoint/steep-slope rule. Only
  the minimum of the five height samples is clamped to sea level.
- Huts and temples use the original horizontal direction order and inclusive
  negative-facing constructor bounds. The shared ground average clamps each
  sample to sea level. Igloo top, shaft and basement use the original direction,
  footprint and fixed template pivots instead of an independently rotated top.
- A pre-existing single static compass frame override is removed. Its existing
  regression test rejected it because it interrupts the Java compass animation.

## Independent graph comparison

The original executable, not a second translation of the assembler, produced
these expected results. Target tests compare ordered template identities,
positions, rotations, bounding boxes and the following uniform RNG value.

| Seed | Start chunk | Pieces |
| --- | --- | ---: |
| 0 | -120, 58 | 43 |
| 0 | -103, -58 | 47 |
| 0 | -98, -32 | 39 |
| 0 | -98, 71 | 101 |
| 123456789 | -87, 28 | 68 |
| 123456789 | -83, 78 | 94 |
| 123456789 | -75, -103 | 79 |
| 123456789 | -74, -60 | 82 |

All **553 pieces in eight villages** match after the corrections. Pieces include
streets and decorations as well as buildings. The tests also round-trip every
piece through its saved NBT. These examples use Large worlds and Small biomes.
The candidate grid is separately checked for **all four world sizes**: 54, 64,
192 and 320 chunks, over a signed 91×91 chunk window and four seeds (**132,496
candidate decisions**). The native compact grid spacing is 16 chunks; Medium
and Large use 22 chunks. Grid checks supply an accepting biome filter; actual
biome eligibility remains a separate condition.

Additional native fixtures cover five complete mansion floor/room grids and
following RNG values, five monument child graphs and five monument room graphs,
five sets of outpost accessory offsets, 72 outpost ground decisions, 24 hut /
temple / igloo constructors, 72 clipped/scoped ground averages, and 18 igloo
placement contexts. Igloo placement captures force the basement branch after
recording the original basement choice, so every shaft section and the basement
pivot can be checked. Both original basement choices and section counts are
checked separately.

The existing native shipwreck palette, variant, rotation and region-seed tests
and all nine WUBZY cliff-edge regressions remain. The earlier four-point sampling
of the actual target hull footprint is retained to avoid floating ships. That
sampling is an intentional target-runtime adaptation, not identical PS4 preview
chunk behavior. Ocean ruins and treasure retain their existing implementation;
this audit adds no complete block-by-block native comparison for them.

## Native entry points and supplied services

- Villages: `0x754540` initial placement; `0x5579a0` recursion;
  `0x558130` candidate selection, collision and projection; `0x558ba0` corner
  veto; `0x7541b0` grid decisions; `0x754c40` whole-start finite validity.
- Mansions: `0x79e450` grid constructor; value-copy call sites at
  `0x795c10` and `0x79607e`; strict AABB containment `0x2760`.
- Monuments: `0x4dac30` building and `0x4dbd00` room graph. Original initializer
  constants at `0x584024..0x584061` supply source/top/wing room indices.
- Outposts: `0x532680` offsets, `0x532d70` ground decisions. Its bounded random
  helper `0x596f60` is upper-exclusive, unlike `0x49e8d0`.
- Scattered pieces: `0x5e76c0` common constructor, `0x5e7b80` ground averaging;
  `0x5e7dd0` desert, `0x5eb7f0` jungle, `0x5ee770` hut, `0x5efc20` igloo;
  `0x5efe40` igloo placement. Direction order comes from `0x200f70` and legacy
  facing-byte values from the original `0x1ff830` initializer / `0x2004b0` ctor.

The harness supplies zero-initialized host allocation, direction/axis/rotation
identities, static guards and atomics. In particular, zeroed monument room
source/scan fields are an explicit allocation context; arbitrary host malloc
reuse is not a valid substitute. Clock initialization for Random copies is
bypassed where the original constructor immediately overwrites the full uniform
state. Gaussian draws are outside these structure paths.

Village template-size and jigsaw services read the bundled, unmodified PS4 NBT;
registry lookup, property boxing and piece-object storage are controlled adapters.
Original pool selection/shuffles, recursion, attachment checks, collision,
projection and biome-corner gate execute. Height and biome services replay the
**same Java terrain/biome inputs** used by the target generator, recorded in
`structure-village-inputs.json.gz`. This isolates structure assembly; it does
not compare an entire PS4 terrain generator or whole voxel world. Uniform stream
seeding uses original nextLong draws and the recovered seed expression.

The `tung` / Classic / Small regression checks every one of the 54×54
playable chunks. Original `0x7541b0` candidate checks and `0x8e050` biome
viability agree on 14 grid candidates and nine biome-eligible starts. Original
`0x754c40` rejects two complete graphs crossing the world boundary: start chunks
`(-14,-26)` and `(0,-27)`. The previous build kept truncated villages there.
The updated build accepts exactly seven villages and matches all 418 pieces,
including every template, position, rotation and bounding box. Biome and height
queries are replayed from `structure-tung-inputs.json.gz` under the same explicit
input boundary described above.

Scattered captures supply world settings, top-height queries and an absent
editor override. Igloo captures intercept template writes and supply an empty
marker collection; their host capture allocator retains allocations until exit.
They establish template origins/rotations and height rules, not chest contents,
full block physics or an actual PS4 save. Outpost wet predicates and preview
heights are explicit inputs; the runtime adapter queries the target column's
fluid state.

## Reproduction

On Linux x86-64, with Python 3 and the pinned unencrypted inputs supplied locally:

```sh
python3 docs/reference-tools/ps4/export_structure_graphs.py \
  --eboot /path/to/mcps4/eboot.bin \
  --libc /path/to/mcps4/sce_module/libc.prx \
  --output-dir /tmp/structure-vectors
```

The exporter checks both input SHA-256 hashes before execution. It never invokes
game startup. Binary inputs and private test worlds are excluded from the mod
and source downloads. Re-exported fixtures agree byte-for-byte with the checked
in fixtures. Run `gradle test` to compare the target port.

Existing generated chunks are not rewritten. Evaluate the new layouts in a new
Legacy world or newly generated chunks. Exact whole-world, all-seed and every
placed block/state parity is not established by these comparisons.
