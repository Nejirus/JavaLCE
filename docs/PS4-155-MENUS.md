# PS4 1.55 frontend and Plastic menus

Legacy Console 1.14.2 uses the original mcps4155 FUI display lists and skins for
Load/Create/Join, create/load settings, more world options, creative, and the
superflat editor, layer selector, layer actions and presets. The settings scene
uses the original menu backdrop rather than the older opaque Legacy4J panel.

## Source and rendering

Pinned reference: `Nejirus/mcps4155` revision
`95264b474a87a9eff55b2e0674a07c307a95f4d2`.
`assets/legacyconsole/ps4_menus155.json` records the scene-file hashes, source
transforms, scaling grids, solid colors, bitmap references and recovered input
addresses. `export_menus155.py` reads `Common/Media/MediaOrbis.arc`'s FUI files
and Plastic's `Data/media.arc` skins. Native BGRA bitmaps are converted to RGBA;
no replacement artwork is drawn. Native nine-grid edge widths are preserved
before the resolution/UI-size transform. Plastic omits the frontend tab exports. Their original front-end geometry and
alpha masks are preserved and the material colors come from paired Default /
Plastic `FJ_Panel9Grid` and `LargeOffTab` resources. Embedded copies receive the
same mapping; their small palette-quantization differences must be within three
channel values of the source material. No whole in-game tab is stretched into
a front-end slot. Compressed nine-grids clamp their corner spans to prevent
reversed center slices. Other unavailable symbols use the Default FUI export.

The resource reload listener reads geometry and artwork together. This matters
for `MenuBackground720`: Default's solid fill has a 1.5 wrapper transform;
Plastic's bitmap has a 1.0 wrapper. Both fill the whole viewport. Switching
back to Default restores geometry, background and label colors together.

Small Java adaptations are explicit: saved games replace console storage services, and
Create reserves its list for new/tutorial/bundled worlds; saved Java servers and discovered LAN games share
the Join tab. The Load tab's unused platform storage strip is removed by using
Create/Join's original recessed-panel height. Tab labels and single-line row
names are centered, with equal top/side row insets. Play Game is a title-screen
route; attempting to open the browser inside a running world returns to Pause.

## Tab frames, panels and repeated pack changes

The `LargeTab` definition in `skinHDGraphics.fui` has three named frames:
`TabOnLeft`, `TabOnMiddle` and `TabOnRight`, referencing shapes 5, 6 and 7.
The exported Play groups now select those actual frames rather than using
shape 5 in all three tabs. Saved-world options use the left WorldOptions group
and the same centered caption geometry as the create-world options.

Settings lists and the Texture Packs list use `skinHDGraphics:FJ_Panel9Grid`;
the horizontal texture-pack list uses `FJ_PanelRecess`. Their bounds follow the
existing Java list viewport, with all artwork coming from the original skin.

Minecraft 1.11.2 caches `TextureUtil.MISSING_TEXTURE` for a pack-only texture
when Default is selected. Reloading that singleton does not load the texture
again. After the active FUI manifest reloads, cached missing entries for its
images and the panorama are replaced by fresh `SimpleTexture` objects. The
shared missing-texture GL ID is never deleted. The panorama images themselves
remain unchanged. Native title-screen checks perform Default → Plastic →
Default → Plastic through the actual pack menu, and render Help, Texture Packs
and Settings after each switch.

## Superflat behavior

The recovered functions are `0x9335f0` / `0x933750` (prompts), `0x934200` /
`0x9343cd` (input and movement gating), and `0x935f60` (layer selection).
The final layer offers Add Layer rather than Layer Options and cannot enter
Move Layer. Move Layer is Square, Presets is Triangle, and bumpers change tabs.
The original three tabs, layer lists, icons, scroll controls, description panel,
layer-actions message box, layer-height slider and preset rows replace the
older Legacy4J screen. Java still serializes supported blocks, biomes and
features into its native flat-generator format; this is not a terrain port.

## Pack information

Plastic's title and description come from `TexturePack.pck:languages.loc`.
The English description is: “A brightly colored, simple texture pack with
chocolate block highlighting and simple icons.” Its original 290×144
`x16/x16Info.pck:comparison.png` is copied byte-for-byte into the resource pack.
The panel displays this artwork and metadata while previewing the pack, even
before applying it. It does not describe the port or its PS4 release number.

Future packs can provide the same optional files:

- `assets/legacyconsole/pack_information.json`: `languages` maps native locale
  names (for example `en-EN`, `en-GB`) to `IDS_DISPLAY_NAME` and
  `IDS_TP_DESCRIPTION` strings.
- `assets/legacyconsole/textures/pack_comparison.png`: original catalog preview.
- `assets/legacyconsole/ps4_menus155.json` and its referenced textures: exported
  scene and skin resources under the same logical paths.

Normal Java packs without these files use their own icon and `pack.mcmeta`
description, with no invented comparison image. Preview textures are released
when their create/load screen closes.

Plastic v3 installs alongside previous bundles without overwriting user files.
A selected v1 or v2 that matches its original bundled SHA-256 migrates to v3.
After migration the old ZIP handles close and unmodified v1/v2 bundles are
deleted. Their downloads are removed from the site. Modified copies and other
selected resource packs are preserved.

## Reproduction and limits

Run the main and join-compat Gradle `test build` tasks with Java 8. Re-export
Default with `export_menus155.py --scenes <default-fui> --skins <default-fui>
--output src/main/resources`, then run the Plastic exporter/validator documented
in [PS4-155-PLASTIC.md](PS4-155-PLASTIC.md).

See [validation](../TESTING.md) and `validation/1.14.1/` for production Forge
render checks. Software OpenGL checks establish layout and resource reloads;
they do not establish physical controller or vendor GPU behavior. The new pass
uses Forge without OptiFine, so it does not claim a new G5 integration audit.
