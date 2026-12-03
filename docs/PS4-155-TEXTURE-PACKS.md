# mcps4155 texture-pack ports

Legacy Console 1.15.2 for Minecraft 1.11.2 / Forge 13.20.1.2588 / Java 8.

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
geometry and music replacements are not ported in this update. The Java game
models and available 1.11.2 registry entries remain the target.

Validation includes **2,542 exact native atlas crop comparisons**, all 64
shulker composites, native catalog image bytes, source and emitted hashes,
animation bounds/durations, valid 1.11.2 texture paths, model UVs and required
menu/HUD coverage. The live Forge client checks all five console packs and
Default through menu/world/container views and persistent pack switching.
OptiFine G5 and physical controllers are not rerun. Evidence and exact release
artifact hashes are under `docs/validation/1.15.2/`.

The converter requires Python 3, Pillow and NumPy.

To reproduce, prepare the original DLC inputs using
`docs/reference-tools/ps4/plastic/prepare_source.py --pack <native-folder-name>`.
Then use `export_plastic.py --slug <slug> --version 1` and
`validate_pack.py --slug <slug> --version 1 --source <input-folder>`, with the
existing project and vanilla 1.11.2 JAR paths. The exporter’s Plastic defaults
remain version 7; the released Plastic ZIP is unchanged.
