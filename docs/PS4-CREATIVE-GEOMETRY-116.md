# PS4 creative item geometry — Release 1.0.16

Authority: `Nejirus/mcps4`, revision
`37e258085773f11599cf0ffe29119926769554b7`. The reference capture verifies
the original executable and CreativeMenu1080 FUI hashes before use.

## Slot and carried viewports

`CreativeMenu1080.fui` uses a ten-column, five-row `containerList` with
matrix scales `(16.199966430664062, 8.100021362304688)` on a 50-unit control.
Its cells are approximately 81×81 source units. The nine-column `hotbarList`
has scales `(14.58001708984375, 1.6199951171875)` and the same cell size.
The small fractional differences in these authored transforms are preserved.

The capture executes `FJ_SlotList_Slot::addSlot` at `0x83b9b0`. Its original
rounding at `0x3c0ea0` gives a four-unit bevel for these cells, leaving an
approximately 73×73 item viewport. Java now applies that calculation to both
lists instead of using the former LCE crafting holder's inner highlight face
as the item viewport. The 20×20 PS4 holder and 18×18 highlight are the same
original exported assets already used by the other PS4 menus.

The imported `fourj.Cursor.FJ_Cursor_Normal` in `skinHDInGame.fui` retains
its `iggy_pointerIcon` placeholder at (-31,-31), with 65×59 bounds and scales
`1.107696533203125` and `1.2203369140625`. This is about 72×72 source units.
Thus the creative catalogue, quick-select and carried viewports use their
authored 73/73/72 proportions. They do not gain an invented pickup zoom.

## Resolution and GUI-size adapter

The fixed 27-unit Java creative holder represents the approximately 81-unit
PS4 cell. The reference conversion is therefore `sourceCell / 27`, multiplied
by `min(guiWidth / 1920, guiHeight / 1080)`. This cancels the intermediate
Java holder units and gives the same source-space icon scale used by the
other PS4 menus. Console UI Size then applies its existing shared ratio;
the existing fit operation caps the entire menu to leave room for the footer.

Previously, fixed Java units made creative icons relatively smaller on 4:3,
16:10 and Retina-shaped framebuffers. A separate compact layout also changed
slot and cursor proportions at large global GUI settings. One canonical
layout now uses a uniform transform for drawing and mouse/controller input.
The reference-scale hook defaults to 1 for other existing menu families.

This is an item geometry correction within the existing creative menu. Its
frame, tabs, search and 1.17.1 catalogue retain the existing implementation.
Minecraft's item models, enchantment rendering and font remain Java renderer
adapters; this is not a claim that every item's pixels match the PS4 renderer.

## Reproduction

```
PYTHONPATH=/path/to/python-dependencies python docs/reference-tools/ps4/capture_creative116.py --eboot /reference/eboot.bin --creative /reference/CreativeMenu1080.fui --widgets /reference/skinHDInGame.fui --output src/test/resources/ps4/creative116-native.json
```

The two captured slot cases execute the unchanged original arithmetic with
authored catalogue and quick-select cell dimensions. Scene getters, strings,
allocation and UI registration use bounded callbacks; game startup is not run.
The fixture also records the original cursor placeholder and all input hashes.
Java tests compare slot rectangles and carried dimensions with that fixture
across aspect ratios, GUI scales and the three console UI stops.
