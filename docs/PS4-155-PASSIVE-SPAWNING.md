# PS4 1.55 Overworld passive spawning

Legacy Console 1.14.7 replaces the friendly spawning pass in the **Legacy
Overworld** with the algorithm recovered from
[mcps4155](https://github.com/Nejirus/mcps4155/tree/95264b474a87a9eff55b2e0674a07c307a95f4d2).
Ordinary world types, other dimensions, breeding, spawn eggs and Java's hostile
spawning pass keep their existing behavior. Existing animals are not removed.

## Why the preceding build had few animals

Legacy chunk population does not run Java's world-generation animal pass.
The preceding build still relied on Java's runtime creature pass, which only
runs on the 400-tick animal interval and uses its small chunk-scaled cap.
With the normal supply of world-generation animals absent, this combination
can leave a Legacy world sparsely populated.

The recovered runtime pass also applies to existing Legacy saves; terrain
regeneration is unnecessary. It makes repeated attempts near active players,
subject to the source light, space, distance, biome and population restrictions.
It does not guarantee that an animal appears on any particular update.

## Recovered routines

Pinned executable SHA-256:
`4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224`.
Addresses refer to its mapped executable image.

| Routine | Address | Ported behavior |
| --- | --- | --- |
| MobCategory initialization | `0x40a070` | Separate categories, fixed global caps and animal flags |
| MobSpawner constructor | `0x410330` | Saved finite chunk bounds and cached polling state |
| MobSpawner tick | `0x410660` | Polling, attempts, type selection, pack data and strict caps |
| ServerLevel tick | `0xa80d00` | Friendly check every 40 ticks, animal check every 80 ticks |
| ChunkPos hash/equality | `0x117c60`, `0x117e80` | FNV bytes and folded 64-bit hash |
| Poll-map insertion/rehash | `0xceb2b0`, `0xc398b0`, `0xc39a90` | Actual Dinkumware bucket/list iteration order |
| Placement registry and test | `0x187840`, `0x411fc0` | Ground placement and squid deep/wide liquid test |
| Count instances | `0x34e630` | Counts loaded entities, including persistent/tamed animals |
| Biome spawn lists | `0xd9670`, biome constructors | Distinct per-biome category lists and original weights |

The older public `MinecraftLCE-7thGen` MobSpawner/MobCategory C++ files helped
identify the routines; the recovered 1.55 binary supplies this release's
actual rules, categories, tables and comparison vectors.

## Categories and limits

| Category | Check interval | Global loaded-entity cap | Per-species cap |
| --- | ---: | ---: | ---: |
| General animals | 80 ticks | 50 | 25 |
| Ambient creatures | 40 ticks | 20 | 10 |
| Water creatures | 40 ticks | 30 | 15 |
| Wolves | 80 ticks | 8 | 8 |
| Chickens | 80 ticks | 8 | 8 |
| Mooshrooms | 80 ticks | 2 | 2 |

The native general-animal bit is absent from wolves/chickens but present on
mooshrooms. The Java counter follows that relationship: mooshrooms also
count toward the general-animal total. The source's non-single-category
half-cap test applies to bats and squid as well as general animals. Limits
suppress further natural spawning; they do not delete excess existing mobs
or restrict breeding and spawn eggs.

The polling map refreshes after more than one second. It inserts player
chunks, then interleaves rings of radius 1–8 around the players. Spectators
do not seed the Java scan. Only already loaded chunks inside the finite
Overworld enter the map; the outer ring is marked and skipped for spawning.
Overlap preserves interior eligibility. The source's insertion/hash/rehash
order is reproduced rather than using Java HashSet order.

For a polling set of N chunks, the source uses `3468 / N` as an attempt
budget (12 for an empty set). It clamps attempts per group to 1–4 and groups
to 1–3. The initial random X/Z selects a column; Y is uniform below its
height rounded to a multiple of 16, or 256 when that ceiling is nonpositive.
Candidates walk by differences of two bounded draws in X/Y/Z. Group type and
initial-spawn data are reused; the selected biome must still contain the
same entry. Separate Java biome instances keep separate entry identities,
even when their tables have identical contents.

Spawns stay at least 24 blocks from players and the shared spawn point.
Squid require five liquid cells vertically plus liquid five blocks away in
all four horizontal directions, and a clear cell above. Ground placement
retains the native top-surface, empty-cell, fluid, rail, power-block and
bedrock/barrier restrictions through the corresponding Forge placement test.
The adapter checks loaded chunks before querying nearby blocks.

## Biome data and Java adaptation

`ps4_155_passive_spawns.json` records **23 native constructor profiles and
129 weighted entries**, including group bounds and original entity flags.
Wolves, chickens and mooshrooms use their own lists. Desert rabbits, ice
rabbits/bears, plains/savanna horses and donkeys, plateau/hill llamas and the
flower-forest/taiga rabbit additions retain their source weights. The source
jungle also has an extra chicken entry in the general list; it is retained.

The native jungle parrot entry is preserved in the reference data but omitted
at runtime because Java 1.11.2 has no parrot entity. Native biome IDs are mapped
to the corresponding constructor profiles, including the mutated biomes.
Terrain and biome generation are not changed by this update.

The game still supplies Java entity construction, AI, light/collision checks,
initial spawn variants, persistence/despawning and network/save formats.
Forge spawn cancellation, special initialization, pack limits and entity-join
cancellation remain effective. Ambient/water candidates that would immediately
despawn beyond 128 blocks are rejected before adding them. This does not port
the console's full entity AI/despawn-protection system.

Hostile spawning still runs Java's original pass, and Java entity constructors
consume their own random draws. Consequently this is not a claim of complete
cross-game entity-position/seed parity in a live world. Independent native
vectors compare the polling and candidate kernel under matching controlled
inputs; live Forge tests establish that the adapter actually populates and
replenishes a Legacy world.

See [TESTING.md](../TESTING.md) and [validation/1.14.7](validation/1.14.7/).
