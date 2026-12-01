# Legacy Console 1.0.18 for Minecraft 1.17.1

## Legacy Overworld villages

The reference is the PS4 executable in `Nejirus/mcps4` at commit `37e258085773f11599cf0ffe29119926769554b7`. Starting with the seed, finite size and biome scale, the comparison executes the original biome layers, terrain preview, candidate calculation, village assembly and final decision to save each start. Both the published 1.0.17 source and the updated generator matched each individual start chunk across the 361,004 playable chunks in these nine worlds. A candidate is the chunk selected by the seeded grid. An eligible candidate passes the biome test. The last column counts complete villages accepted inside the finite world.

| Seed | World size | Biome size | Candidates | Eligible | Villages |
| --- | --- | --- | ---: | ---: | ---: |
| tung | Classic | Small | 14 | 9 | 7 |
| tung | Small | Small | 16 | 9 | 9 |
| tung | Medium | Small | 74 | 23 | 21 |
| tung | Large | Small | 208 | 57 | 56 |
| tung | Classic | Medium | 14 | 7 | 4 |
| tung | Classic | Large | 14 | 6 | 4 |
| -23456 | Small | Medium | 16 | 4 | 3 |
| 0 | Large | Small | 212 | 62 | 57 |
| 123456789 | Large | Small | 206 | 53 | 51 |

For `tung` (numeric seed 3571706), Classic world and Small biomes, the seven start chunks are **(−15, 0), (−11, −8), (−11, 17), (1, 22), (4, 6), (16, 7), (17, −16)**. Each chunk covers 16 × 16 blocks. The complete coordinate lists are in `src/test/resources/worldgen/ps4-village-world-vectors.json`. Each `starts` entry is an accepted [chunk X, chunk Z] pair.

Version 1.0.17 used regular heightmap queries for village pieces. The PS4 preview scans a packed chunk with a different column offset and samples a different neighborhood at town centers near a chunk edge. The preview also uses the distance to the nearest endpoint when sampling past a world corner. Correcting those reads changes Y for 84 of the 418 pieces in the seven Classic villages and 134 of the 553 pieces in eight Large-world villages. The comparison includes buildings, roads and decoration pieces. The large-world sample contains corrections from 18 blocks down to 13 blocks up. Mansions now query the PS4 non-air preview and outposts query the solid preview. Outpost accessories check water one block below sea level at each probe, using the initial piece bounds set by the PS4 constructor.

These changes apply when generating new Legacy chunks. To compare an entire seed, create a fresh Legacy world with the same size and biome scale. Install the matching 1.0.18 join add-on on servers that accept unmodded clients.
