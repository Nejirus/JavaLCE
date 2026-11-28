# Menu corrections — Release 1.0.13

Reference: [Nejirus/mcps4](https://github.com/Nejirus/mcps4), revision
`37e258085773f11599cf0ffe29119926769554b7`. The decrypted executable has SHA-256
`1bc106605c15cd23a02bc28c03c36060bf5e4f6a185e709e28c7e5ba45eb3cdb`.
The separately obtained executable and complete media archive are not distributed.

## Compass

The atlas exporter matched the static `items.png` compass cell to one Programmer
Art frame and replaced only Java's `compass_19.png`. This mixed two different dial
artworks in a single animation. The static override is removed, and the exporter
now excludes compass animation frames from static-cell matches. All 32 directions
use the existing Java animation consistently. This is a bug correction, not a
claim that Java's animation was reconstructed from PS4. PS4's `CompassAtlasSprite`
update at `0xbaa5c0` selects a complete frame set; a single matching atlas cell is
insufficient evidence to manufacture its other frames. Spawn-point tracking and
rotation are retained.

## Cartography

`MapTextInput` remains at the original CartographyMenu1080 anchor `(30,116)`.
Its original nested `FJ_TextInputInGame` field is exported from
`skinHDGraphicsInGame.fui`: white, left aligned, size 30, with the original
`1.02490234375` horizontal field transform. The Java glyph line is vertically
centered in the existing 54-unit input face, as a font integration adjustment.
The input's left offset and available width come from the exported field.
Renaming still uses the existing authoritative map-name packet and NBT handling.

## Connection messages

`Ps4DisconnectedScreen` replaces Java's `DisconnectedScreen`, including the
screen produced by connection failures. It displays `MessageBox1080.fui` over
an inactive instance of the existing main menu and PS4 panorama. It uses the
original panel and 600×60 menu-button artwork already distributed by the mod.
The native headings are `4bb9d6ae` (Connection failed) and `f1c0f3d9`
(Connection lost). Java's actual reason component is preserved and wrapped.

`FJ_MessageBox::setButtons` at `0x8273e0` retains `Button3` for a one-button
message. The single-button branch of `0x8277e0` moves the button relative to
the content bottom and recenters the popup. `0x7da740` applies the same height delta to the background.
Its arithmetic and `0x3c0ea0`
rounding are translated into `Ps4MessageBoxLayout`. Negative half values round
toward positive infinity. The reference capture executes the original routine
with synthetic text-height and scene callbacks. Long Java server messages get
a 12-line viewport with wheel, arrow and Page Up/Down navigation; this is a
Java adapter for messages outside the console's fixed localization catalogue.
Dismissal returns to the main menu.

## Trading

The crafting row's opacity rule is not applied indiscriminately to trading.
`UIScene_TradingMenu::update` at `0xad2560` uses a warning slot for an affordable-
tier offer with missing payment. `0x9f9fa0 → 0x80c6b0 → 0x83bb90` attaches the
original 24-unit warning mark. The Java screen now paints that mark in the offer
row, missing-payment slots and unavailable result slot, using the same native
inset as crafting. Counts remain visible in trading; the native draw routine
passes its decoration flag as true.

A sold-out offer takes the distinct `0x9fa000 → 0x83c070 → 0x83c0c0` path,
which clears warning and tier-lock frames. `0xad4960` uses native constants
`1.0` and `0.5` at `0xeecad8/0xeecadc`. It now has the normal slot frame and
half-opacity item, instead of being displayed as a locked villager level.
The selected result warns when the trade is unavailable, including exhaustion.
The existing XP range, item-information panel padding, inventory-funded server
transaction and real offer indices are retained.

## Crafting prompts

`IUIScene_CraftingMenu::updateTooltips` at `0x9ace20` hides Create when there is
no available recipe. A bounded execution capture covers 24 combinations of
choice presence, affordability, recipe filter and personal/table/stonecutting
mode. Create now follows that decision. Description/information and staged
special-crafting actions require an item context for mouse input. Moving the
mouse off the recipe/result removes those item actions; keyboard and controller
navigation retain the console's selected-item context. Trading's Trade prompt
uses the same mouse/navigation distinction. Exit, recipe filtering and available
Type/Group navigation remain global, as in the original PS4 footer.

## Reproduction

```
python docs/reference-tools/ps4/export_menu113.py --scene /reference/fui/MessageBox1080.fui --skin /reference/fui --project .
python docs/reference-tools/ps4/capture_menu113.py --eboot /reference/eboot.elf --scene /reference/fui/MessageBox1080.fui --skin /reference/fui --output src/test/resources/ps4/menu113-native.json
```

The skin directory's parent contains the existing decoded `english-full.json`.
The capture stubs scene lookup, text measurement and UI writes. It does not run
the application entry point, world generation or PS4 platform services. FUI
exports, native captures and Java tests establish the cited behaviors; runtime
validation details are recorded in `RELEASE-1.0.13-RESULTS.json`.
