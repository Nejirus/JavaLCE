# mcps4155 texture-pack ports

Legacy Console 1.15.3 for Minecraft 1.11.2 / Forge 13.20.1.2588 / Java 8.

The source is `Nejirus/mcps4155` at
`95264b474a87a9eff55b2e0674a07c307a95f4d2`. The four native DLC folders are
`Orbis/DLC/LittleBigPlanet`, `Orbis/DLC/Festive`,
`Orbis/DLC/Candy Texture Pack`, and `Orbis/DLC/Halloween 2015`.
`PS4-155-TEXTURE-PACKS.json` records input hashes, output ZIP hashes,
resolution and the per-texture audit for every pack.

The existing Plastic exporter now supports native x16/x32 archives and the
Festive archive extension field. Terrain and item atlases use the original
executable’s named UV registrations; crop coordinates use each atlas’s own
resolution. LittleBigPlanet has 32-pixel terrain cells and 16-pixel item cells.
Entity textures keep their original integer pixel density. Legacy biped limb
mirroring is applied at that density where Java requires a full square skin.

Bed and shulker materials combine the source color mask, source overlay and
native pack palette. Bed block models retain the recovered PS4 1.55 geometry
and UVs. Water/fire animation strips retain their images and sequences.
Festive’s flowing-water entries have zero durations, which Java rejects; those
entries are represented as one tick. Unsupported post-1.11.2 paths remain in
the omission audit instead of being assigned invented registry names.

Frontend menus, container art, HUD sprites, labels, checkbox/button skins,
map icons, catalog icons, localized descriptions and comparison images follow
the same shared resource paths as Plastic. Original Orbis panorama JPEGs are
retained. Source FUI scale grids and display lists drive the themed menus.
LittleBigPlanet has two vector-gradient fills: `raster_fui.py` reads the native
triangle lists, gradient bitmap and affine fill matrices, then rasterizes the
original geometry with four-times coverage and the source scale-grid cuts.
This adapts vector assets to the mod’s bitmap renderer without designing new
panels. Frontend tab adapters preserve source alpha and use the native theme
material palette, as the Plastic conversion does.

The bundled installer adds missing packs atomically, keeps customized existing
files, retains the current selected pack stack and does not enable a new pack
automatically. Existing Plastic migration remains intact. All five console
packs and Default can be selected through the usual menus. Standalone ZIPs go
in `resourcepacks` and use Java resource-pack format 3.

The scope is resource packs. Mash-up saves, skins catalogs, custom entity
geometry are not ported in this update. Music catalogs are included as described below. The Java game
models and available 1.11.2 registry entries remain the target.

Validation includes **2,542 exact native atlas crop comparisons**, all 64
shulker composites, native catalog image bytes, source and emitted hashes,
animation bounds/durations, valid 1.11.2 texture paths, model UVs and required
menu/HUD coverage. The live Forge client checks all five console packs and
Default through menu/world/container views and persistent pack switching.
OptiFine G5 and physical controllers are not rerun. Evidence and exact release
artifact hashes are under `docs/validation/1.15.3/`.

The converter requires Python 3, Pillow and NumPy.

To reproduce, prepare the original DLC inputs using
`docs/reference-tools/ps4/plastic/prepare_source.py --pack <native-folder-name>`.
Then use `export_plastic.py --slug <slug> --version 2` and
`validate_pack.py --slug <slug> --version 2 --source <input-folder>`, with the
existing project and vanilla 1.11.2 JAR paths. The exporter’s Plastic defaults
remain version 7; the released Plastic ZIP is unchanged.

## Native UI corrections in 1.15.3

Shared `fourj.Labels.*` classes import their actual graphics style. The exporter
now follows those imports rather than matching the similarly named literal
labels in other libraries. Festive's `FJ_Label_Black` resolves to `FJ_LabelBlack`
(0xffb9c6e8), and LittleBigPlanet uses its native green styles. Pack descriptions
use the native white-label style directly, avoiding a second theme remap.
World-options HTML descriptions retain white, including Halloween 2015.

Festive supplies all three More World Options tab bitmaps at the shared scene's
original dimensions. They now replace the embedded Default bitmaps directly.
Themes lacking those exports retain the source silhouette/palette adapter.
The player-preview background explicitly maps all nine `FJ_PanelRecess` pieces;
image matching alone had skipped shared/ambiguous center and edge tiles.
LittleBigPlanet's transparent `CharacterBackground` remains transparent.

The recovered PS4 1.55 `UIScene::_customDrawSlotControl` (0x8efaa0) passes the
slot viewport width and height multiplied by 0.0625 to 0x9bf1a0. That wrapper
calls ItemRenderer 0x9be4c0, which applies those scales before drawing the item.
Neither routine selects a smaller scale for Halloween. The shared FUI slot
holder is 20 units and the highlight is 18, with a one-unit bevel. Halloween
changes the painted border inside that holder, not the viewport. The Java
renderer already uses viewport width/16 and height/16, so icon sizing is retained.
This verifies code and source assets, not an actual PS4 framebuffer capture.

## Original DLC music

`PS4-155-PACK-AUDIO.json` lists 28 original tracks with source paths, source and
output hashes, pool IDs, sample rates and exact frame counts. `dlc_audio.py`
parses DLCAudioFile version 1 while retaining repeated CUENAME entries. Native
pools 0/1/2 are Overworld/Nether/End; pool 4 supplies title music when present.
Festive has no separate title pool and shares its Overworld music. Pool 5 is
Battle minigame music and is excluded. Candy and Plastic contain no custom
music catalog and keep standard audio. No pack-specific sound-effect banks or
files were found in these four native DLC folders.

Music is decoded with vgmstream r2168 and encoded as Vorbis q4 for Minecraft's
streaming engine. This is a transcode, not a lossless audio claim. Source sample
rates and frame counts are retained. LittleBigPlanet's eight-channel Meanies
Theme is downmixed to stereo because Minecraft 1.11's OpenAL path accepts mono
or stereo. The other tracks keep their source channel counts. Converted tracks
live in the main mod; the v2 resource packs select their native catalogs. Thus
standalone texture ZIPs require the updated mod for these music events.

Catalogs reload with resource packs. Menu/Overworld/dimension selection uses the
existing bounded random-track selector and delay, and clears when returning to
Default. Explicit menu-song overrides remain available. The installer migrates
original v1 files to the same pack's v2, preserves stack order and customized
copies, and saves the replacement selection before removing the old originals.

Run `validate_dlc_revision.py --project <repo> --source <prepared-packs-parent>
--report <output.json>` to compare every emitted recess tile and Festive tab
against the native FUI, validate catalog/event wiring, and probe all 28 output
streams. The real Forge client also opens the affected menus and containers,
switches packs, and plays all 28 events through the actual OpenAL engine.

## Native panel text and inherited tabs in 1.15.4

LittleBigPlanet's MoreOptionsTabWorld, MoreOptionsTabGame and MoreOptionsTabOff
PNG payloads are byte-for-byte copies of Default's. A named export alone is
therefore insufficient to identify custom DLC artwork. Identical copies now
use the existing source silhouette/native-material palette adapter, preserving
the original alpha and dimensions. Festive's genuinely different tab payloads
continue to be exported directly. LittleBigPlanet v3 is the only pack ZIP
changed by this patch; other current packs stay v2.

Loading tips use the native `FJ_Html_Label` style: LittleBigPlanet supplies
0xff333333 without an added shadow on its white pointer panel. This differs from its green ordinary
menu-label style. Confirmation bodies such as “Save and exit to the main
menu?” use `FJ_LabelBlack`; Festive supplies 0xffb9c6e8. These colors pass to
the font renderer directly, avoiding Java's hardcoded gray/white or a second
palette remap. Default restores its previous colors on resource reload.

Evidence is under `docs/validation/1.15.4`. The source validator compares all
three inherited tab alpha masks against Default, requires actual native theme
adapters, and preserves the direct native Festive tab comparisons. The client
fixture opens both world-options tabs, a loading view with a fixed readable
tip, the actual Exit Game confirmation via ConsolePauseMenu.actionPerformed,
and inventory for LittleBigPlanet, Festive, Halloween 2015 and Default.
