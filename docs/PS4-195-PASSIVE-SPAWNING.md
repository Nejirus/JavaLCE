# PS4 1.95 passive spawning in Legacy worlds

Reference: `Nejirus/mcps4@37e258085773f11599cf0ffe29119926769554b7`.
Executable SHA-256: `c6089834fe1372854eed8f9acf2cb307f7009aaeb32ee303ce5bf6a1160786c8`.
The 1.11.2 port supplied the polling-map implementation; the 1.95 executable
was recovered again to check its categories, limits and biome tables.

## Recovered behavior

`NaturalMobSpawner::tick` is at `0x4a3ce0`, its constructor at `0x4a3820`,
candidate selection at `0x4a5de0`, placement checks at `0x4a5f00` and species
classification at `0x4906a0`. `MobCategory` initialization is `0x47c8b0`.
The server dispatcher (`0xcf51b0`, call `0xcf542f`) runs friendly categories
every 40 ticks and animal categories every 80 ticks. The world-generation
animal-population entrypoint `0x4a6450` is a return; the existing Legacy
generator already omits Java's chunk-population animal pass.

| Native category | Loaded-world cap | Interval in ticks |
| --- | ---: | ---: |
| Animals | 50 | 80 |
| Ambient | 20 | 40 |
| Water | 20 | 40 |
| Squid | 8 | 40 |
| Wolves | 8 | 80 |
| Chickens | 8 | 80 |
| Mooshrooms | 2 | 80 |

These are the category's natural-spawn limits at offset +4, independent of
world size. Its other population-limit fields are not size selectors. The
1.95 species checks use these full limits, rather than applying the 1.55
adapter's general half-cap rule. Dolphins have a separate species limit of 15.
General animals exclude wolves/chickens but include mooshrooms; water counts
fish and squid, with squid also checked independently. Existing excess animals
are left alive; the limits prevent new natural births.

The polling set refreshes after one second. It combines non-spectator players'
eight rings of loaded chunks, clips to the finite Overworld and skips the
outer ring when spawning. Its native FNV hash, insertion/rehash order,
`3468 / pollingChunks` attempt budget, group walk and vertical candidate
rounding are retained. The original biome constructors supply all seven
friendly lists for 72 biome IDs, including weights and group bounds. Squid
retain the source's deep, wide water check.

## Java integration

Only Legacy Overworlds replace Java's creature, ambient and ordinary aquatic
passes. Hostile mobs, underground aquatic mobs and special spawners retain
Java/Forge handling. Native species use the recovered biome lists. Later
vanilla and modded creature entries are added from the mapped Java biome;
foxes/goats are covered by tests. Axolotls and glow squid keep their separate
underground-water pass, and existing bee-nest generation is retained.

Spawning respects `doMobSpawning`, the server's friendly-spawn setting,
loaded chunks, finite bounds, player/spawn distance, actual block/biome/light
conditions, collision checks and Forge entity-spawn events. The passive
population applies to existing Legacy saves; terrain regeneration is not needed.
Ordinary Infinite/Flat worlds and the Nether/End keep their current spawning.

## Reproduction and evidence

On x86-64 Linux, with the pinned executable and its original `libc.prx`:

```sh
python docs/reference-tools/ps4/native_passive_poll195.py eboot.bin out
python docs/reference-tools/ps4/native_passive_categories195.py eboot.bin out/categories.json
python docs/reference-tools/ps4/native_passive_lists195.py eboot.bin libc.prx out/spawn-lists195.json
```

These tools execute isolated original routines with explicit synthetic world,
player, allocation, dimension and feature/property services. No game startup
runs. Polling recovery compares all entries/order in five finite-world cases,
including overlapping players, a spectator and boundary positions. Candidate
recovery uses a controlled Java-compatible RNG and no eligible biome entry;
all **14,175** resulting candidate queries match the Java core over three
seeds. These traces verify the candidate algorithm, not full console gameplay,
AI or world-RNG identity. The 72 lists and 19 category records reproduce exactly.

Tests also cover caps, cadence and modern-mob retention. A Forge 37.1.1 server
with seed `foo` populated 50 general animals and 8 chickens, replenished the
animal population after half were removed, and stopped births with the gamerule
off. See `validation/1.0.27` for machine-readable results and the QA harness.
