# PS4 1.55 finite Nether border

This change applies to the Nether of the **Legacy world type in Minecraft 1.11.2**.
The Overworld generator, its existing ocean edge and the End generator are unchanged.

## Binary reference

Source: [Nejirus/mcps4155](https://github.com/Nejirus/mcps4155/tree/95264b474a87a9eff55b2e0674a07c307a95f4d2),
revision `95264b474a87a9eff55b2e0674a07c307a95f4d2`.
The inspected `eboot.bin` SHA-256 is
`4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224`.
Addresses below are relative to its mapped executable image.

`IUIScene_StartGame` (`0x88ecc0`) reads the world-size table at `0xe9ee00`
and Hell-scale table at `0xe9ede0`, indexed 1–4. The values are stored in
LevelData fields `+0x110` and `+0x120`, read by `getXZSize` (`0x3639b0`)
and `getHellScale` (`0x363cb0`). `NetherDimension::getXZSize` (`0x2d4370`)
returns `ceil(OverworldChunks / HellScale)`. Multiplying by 16 produces:

| World size | Overworld chunks | Portal ratio | Nether chunks | Nether width | Inclusive X/Z block range |
| --- | ---: | ---: | ---: | ---: | --- |
| Classic | 54 | 3:1 | 18 | 288 | -144 … 143 |
| Small | 64 | 3:1 | 22 | 352 | -176 … 175 |
| Medium | 192 | 6:1 | 32 | 512 | -256 … 255 |
| Large | 320 | 8:1 | 40 | 640 | -320 … 319 |

Small rounds up to 22 whole chunks, rather than rounding the block quotient.
The validation executes the **original size-getter machine code** with synthetic
LevelData accessors; it does not boot the PS4 game. The reproduction script,
input tables and results are in [validation/1.14.6](validation/1.14.6/).

## Wall and editing behavior

`HellRandomLevelSource::buildSurfaces` (`0x2d6fe0`) has a 128-block height
and chunk seed `x * 341873128712 + z * 132897987541`. Its four edge predicates
use `nextInt(4)` to make bedrock one to four blocks thick toward the interior.
The outermost plane is sealed at every Y from 0 to 127. Native dimension
bounds (`0x211120`, Nether height getter `0x2d43d0`) exclude the outer wall,
floor and roof from the editable interior.

`LegacyNetherBorder` applies that edge rule to the boundary chunks and denies
bedrock click/break events on both sides of Forge's normal mining path. This
also protects the existing Nether floor and ceiling in Creative. Other blocks,
other dimensions and ordinary Java world types retain their normal mining.
Bedrock keeps Java's native blast resistance and piston behavior. Commands and
external world editors are not restricted by these mining events.

Chunk-load handling also repairs previously explored boundary chunks. After
population, loaded affected chunks are checked again. Saved chunks outside the
new finite extent are left intact. The wall fills Y=0–127; it does not add a
256-block wall above the source Nether's roof.

The finite world border has no warning/damage, and its Java blue wall is hidden
by the existing Legacy border renderer gate. The original portal ratios are
applied through the common WorldProvider transformer on integrated and dedicated
servers. Java 1.11's `DerivedWorldInfo` does not forward generator options;
`LegacyWorldSettings.forWorld` reads the parent save so Nether size and ratio
follow the selected Overworld size rather than falling back to Large.

## Scope and verification

This is a **finite shell over the existing Java Nether generator**. It does not
port PS4 Nether terrain or fortress generation. The deterministic wall stream
uses the recovered chunk seed, column draws and edge predicates but does not
consume PS4's terrain-dependent nether-wart surface draws. Consequently this
release does not claim block-for-block PS4 wall roughness or Nether seed parity.
The source getter, dimensions and guaranteed sealed edge rule are verified
separately from the Java integration.

Unit tests cover the entire perimeter of all four sizes, every Y level,
all corners, the maximum four-cell thickness, unchanged interior/exterior masks,
world-type scoping, saved option wrappers and portal ratios. Native Forge-server
checks exercise the production JAR, real chunks, collision and mining, and
Anvil save/reload. See [TESTING.md](../TESTING.md) for results and limits.
