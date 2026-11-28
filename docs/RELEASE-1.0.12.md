# Release 1.0.12

Bed items use the original PS4 flat, two-layer artwork in inventories,
crafting and the hotbar. The source confirms that a flat bed icon is expected:
the correction restores the original blanket overlay, base layer and all
sixteen bed colors. Placed beds retain their existing renderer.

Unavailable recipes in the horizontal and vertical selectors keep the normal
slot frame and draw their item at the native 16/31 opacity. Missing ingredients
and an unavailable crafting result use the red frame with the original yellow
exclamation artwork inset at the upper-left corner, as positioned by the native
code. This differs from the suggested upper-right position. Available results
retain the normal frame. These changes also apply to the special-crafting selectors;
the existing Triangle Add / Cross Create banner workflow is unchanged.

Player map arrows use the original PS4 white, green, red, blue, pink, orange,
yellow and cyan cells. The server sends the player slot associated with each
map decoration, alongside updates that replace the decoration list, so the
arrow and colored nametag outline use the same player assignment. Terrain-only
updates retain the previous associations. Other map symbols retain their
existing behavior. PS4's first slot has a white map arrow and a black nametag
outline; this original palette
distinction is retained.

Nametag fill and outline now share the original integer-half-width rectangle.
Java's previous background calculation extended one text unit beyond that
rectangle for odd-width names. The correction retains the existing background
opacity and name visibility rules.

As requested, Select opens the player list even when Host Privileges are off.
That view hides the Host Options button and clicking a player does nothing.
The server still rejects privileged actions in that state. With privileges on,
the existing host controls and player options remain available. The read-only
view is an intentional customization.

Update the main mod and Join Compatibility to Release 1.0.12 together. The
modded network protocol is now 9 because map decoration ownership needs a
new packet. Modded clients and servers must use matching releases. LCE Look
remains version 2.0.0.

## Source evidence

The authority is mcps4 revision
`37e258085773f11599cf0ffe29119926769554b7`. The asset and executable checks
are reproducible with
[`export_menu_player_fixes.py`](reference-tools/ps4/export_menu_player_fixes.py).
Its fixture is `src/test/resources/ps4/menu-player-native.json`.

BedItem's vtable at `0x1211748` selects flat GUI rendering at `+0x170`
(`0x3af440`) and two layers at `+0x160` (`0x63dc0`). Its icon selector at
`0x63ce0` uses `bed_overlay` and `bed`; the original atlas registrations
locate those cells at (10,10) and (13,2). The native color callback at
`0xc2d230` tints layer zero through DyeColor's bed palette ID and leaves
layer one white. The dye factory at `0x21e8a0` supplies IDs 499–514;
`colours.col` supplies the sixteen original RGB values.

The recipe updater at `0x9b6890` passes alpha values 0x10 and 0x1f. The
custom item draw at `0xa21bd0` divides by the native float 31.0. The warning
is the original 24×24 `Warning` export from `skinHDGraphicsInGame.fui`,
referenced by `fourj.listClasses.FJ_ExlamationMark` in the original skin.
Java item render types need a scoped blend/alpha adapter to retain that value.

The map renderer at `0xc6fba0` uses four-column UVs in `misc/mapicons.png`.
The eight player cells are 0,1,2,3,8,9,10,11. Java's map packet omits the
decoration keys that identify their owners; the additional packet supplies
only those color-slot associations. Original nametag palette and rectangle
evidence remain in `Ps4PlayerColors` and `Ps4NameTagLayout`; the background
quad at `0xc0a083` and outline at `0xc0a18d` use the same bounds.
The adapter trims the font renderer's background edge for odd-width names,
preserving its existing material and shader transparency.

`FJ_SlotList_Slot` constructs `fourj.listClasses.FJ_ExlamationMark` at
`0x83c3a0`. Its red-state routine at `0x83bb90` attaches the warning to the
slot's parent, with X/Y equal to the slot position plus the rounded slot
scale. The mark keeps its original 24-unit size. It does not stretch with
the frame or move to the upper-right corner.

## Validation

All 459 automated tests passed, including eight warning-position cases captured
by executing the original red-slot routine with synthetic scene callbacks.

The production jars ran with Forge 37.1.1, Java 17 and the supplied OptiFine H1.
A separate LAN peer exercised the real map packets and player assignments.
The disabled-privilege player list retained both names, hid Host Options and
ignored player clicks. A Set Day request was rejected while privileges were
off and succeeded after they were enabled.

Thirty-six captures cover the missing and available crafting states, all
sixteen bed item models, player map arrows, odd-width nametags at distances
of 4, 8 and 16 blocks, and both host-menu states. The 21 missing-material
crafting captures cover all three console UI sizes at 720p, 1080p, 1440p,
4K, 4:3, 16:10 and 3024×1964. This last check covers Retina-shaped framebuffer
geometry on Linux, rather than native macOS.

The item-opacity, bed, map and nametag checks ran with shaders off and with
LCE Look. Pixel checks verify warning placement, absence of a warning on an
available result, native selector opacity, distinct map colors and translucent
nametag fill contained by the outline. Detailed results and screenshot hashes
are in `RELEASE-1.0.12-RESULTS.json`. The private QA harness is excluded from
all downloads.
