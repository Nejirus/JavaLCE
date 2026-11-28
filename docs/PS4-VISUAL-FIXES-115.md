# PS4 cursor and map-marker audit — Release 1.0.15

The authority is `Nejirus/mcps4` revision
`37e258085773f11599cf0ffe29119926769554b7`. The capture checks the original
executable SHA-256 before running its bounded routines. Original binaries are
not included in the project downloads.

## Creative carried item

`CreativeMenu1080.fui` imports `fourj.Cursor.FJ_Cursor_Normal`. Its ten-column
`containerList` has horizontal scale `16.199966430664062` on a 50-unit control,
giving approximately 81 source units per cell. The shared cursor in
`skinHDInGame.fui` has the `iggy_pointerIcon` placeholder at (-31,-31), with
65×59 shape bounds and scales `1.107696533203125` and `1.2203369140625`.
Its rendered item viewport is therefore approximately 72×72 source units.

Creative's cells are larger than InventoryMenu's cells. The same carried
viewport is consequently close to the creative slot icon's size, while it is
larger than the inventory slot icon. A large creative-to-cursor shrink is not
the native behavior.

The original slot routine `0x83b9b0` returns a 73-unit item viewport for an
81-unit creative cell and a 57-unit viewport for a 63-unit inventory cell
(the executable captures are in `item-viewports-native.json`). Thus pickup
enlarges a regular inventory icon from 57 to about 72 units. Creative's
73-to-72 comparison is essentially unchanged in size. The Java creative
layout retains its existing cells; its 27-unit holder has a 24-unit inner
item face, and the PS4 cursor converts to approximately 24 units there.

The Java creative screen previously inherited a null carried viewport and
fell back to Java's 16×16 icon. It now uses the original pointer placeholder,
scaled by the current 27- or 22-unit creative holder relative to the authored
PS4 cell. The existing uniform menu transform applies the UI size setting.
Item counts and drawing still go through Minecraft's item renderer. This
change does not replace the rest of the existing creative layout.

## Off-map player colors

Map projection at `0x44a610` retains the player's type while on the map.
At `0x44a751..0x44a75b`, nearby off-map positions select type **16 + the
player's image index** from the type table at `0x1418ed0`. The renderer at
`0xc6fba0`, including the texture selection around `0xc6ffc0`, selects the
additional atlas for types above 15 and uses the low four bits for the cell.

`misc/additionalmapicons.png` contains the original colored edge circles,
in the same cells 0,1,2,3,8,9,10,11 as the ordinary player arrows. The file
is copied byte for byte. At the far tracking limit the original routine
removes the marker when unlimited tracking is disabled; with unlimited
tracking enabled it retains the player's arrow type and clamps its position.

The Java renderer previously replaced only `PLAYER`. It now also handles
`PLAYER_OFF_MAP` and `PLAYER_OFF_LIMITS`, selecting the same native icon types
and texture banks. Java's original atlas-cell offset is removed before its
local UVs are mapped into the PS4 four-column atlas. Non-player decorations
keep their original rendering. Player ownership still comes from the existing
map color-slot packet, and projection and marker coordinates are unchanged.

## Reproduction

```
python docs/reference-tools/ps4/capture_visual115.py --eboot /reference/eboot.bin --creative /reference/CreativeMenu1080.fui --skin /reference/skinHDInGame.fui --additional /reference/additionalmapicons.png --output src/test/resources/ps4/visual115-native.json
```

The fixture records source hashes, the creative display-list transforms and
128 original map decisions: all eight player colors at on-map, nearby edge,
and far tracking positions, with unlimited tracking both enabled and disabled.
Only profiler and dictionary storage calls are substituted; the original map
selection instructions execute unchanged. Tests compare the Java icon types,
UV coordinates, original atlas hash, and creative viewport/anchor arithmetic.
