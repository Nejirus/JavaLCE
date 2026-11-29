# mcps4155 generation cross-check

Repository revision: `95264b474a87a9eff55b2e0674a07c307a95f4d2`.
`eboot.bin` SHA-256: `4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224`.
Offsets below are executable-relative; existing kernel comments retain addresses
from the newer PS4 executable used for the 1.17.1 translation.

| Routine | Observation |
| --- | --- |
| `0x1aa050` | Overworld noise constructors consume 16/16/8/4/10/16/8 octaves in the inherited order. |
| `0x1ab930` | Chunk creation allocates a `0x8000` terrain buffer and requests a 16×16 block-biome rectangle. |
| `0x1ab740` | Surface traversal retains the packed/transposed columns. |
| `0x335180` | Layer factory has the older land/river graph and biome-scale mushroom routing, without the later bamboo/ocean-temperature branches. |
| `0x1abde0` | Population dispatches six older structures, then lakes, dungeons, decoration and snow/ice. |
| `0x412470` | The population animal helper is a single `RET`. |

RTTI anchors: BiomeSource vtable `0x10fcf20`; OverworldLevelSource vtable
`0x111af20`; IslandLayer constructor `0x2fb800`; BiomeInitLayer constructor
`0xdd8b0`. `locate_worldgen_155.py` records how these anchors were located.
Ghidra 11.2.1 inspection resolved the listed call sites and constants.

The implementation carries over the audited Java PS4 kernels and explicitly
removes later-version branches. These cross-checks do not establish complete
1.55 seed parity. Native 1.11.2 structure pieces/templates, native lighting and
block-update behavior remain compatibility adapters. The inherited native
oracle fixtures come from the newer pinned PS4 executable.
