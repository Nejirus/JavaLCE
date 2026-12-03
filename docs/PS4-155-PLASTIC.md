# Plastic pack for Minecraft 1.11.2

Release 1.14.5 installs **Plastic** as a native Java resource pack and lists it in
the horizontal texture-pack selector and Help & Options → Texture Packs. Select
it and confirm to apply; selecting Default restores the previous default art.
Selection uses Minecraft's `options.txt` and survives a complete restart.

The versioned bundled ZIP is copied to
`resourcepacks/LegacyConsole-Plastic-1.11.2-v6.zip` on first launch. Existing files
are preserved. A selected, unmodified v1–v5 bundle migrates to v6 and the original old ZIP is removed. Installation does not select the pack automatically. A standalone
copy is also supplied with the release; installing that copy is optional.

## Original inputs

All Plastic artwork comes from **Nejirus/mcps4155** revision
`95264b474a87a9eff55b2e0674a07c307a95f4d2`:

- `Orbis/DLC/Plastic Texture Pack/Data/x16Data.pck`
- `Orbis/DLC/Plastic Texture Pack/Data/media.arc`
- `Orbis/DLC/Plastic Texture Pack/TexturePack.pck`

`src/main/resources/assets/legacyconsole/plastic_pack.json` records SHA-256 of
these archives and every emitted texture, its archive/member, native UV or FUI
symbol, and any material adapter. The original pack icon, localized description and comparison image are included. Default
`Common/res/TitleUpdate/res/{items,terrain}.png` atlases are naming references;
their artwork is not copied into Plastic.

The original executable's atlas initialization at `0xac2cc0` registers named UVs
through `0xafa670`. The static capture follows the string/float arguments to
recover 728 named registrations; `atlas155.json` preserves the call addresses.
No original game entrypoint is invoked. Native atlas names select existing 1.11
texture paths. Where naming changed, identical visible pixels in the default
native atlas and Java 1.11.2 identify the path. Ambiguous matches are rejected.

The pack includes compatible blocks, items, animation strips, compass/clock
frames, entities, armor, chests, boats, paintings, particles, weather, sun/moon,
grass/foliage colormaps, map paper and colored map cursors. FUI exports cover
crafting, containers, workstations, riding interfaces, HUD/crosshair, information
panels, menu widgets, checkboxes, sliders and text fields. Existing controller
families remain selectable. Font colors come from Plastic's original FUI text
fields and reload with the selected pack, including the older trading scene.

## Compatibility adapters and exceptions

- **One red bed:** the item uses the original native layers and `Bed_Red =
  b72b23`. The world model translates the nine literal cuboids from PS4's
  `BedModel` constructor `0x607340`: a 16×32×6 mattress, four frame rails and
  four legs. `capture_bed155.py`/`bed155.json` preserve each box, UV and call
  address. `BedRenderer` at `0x607920` tints the first 64 texture rows and draws
  the second 64 rows as a white overlay (V +0.5 at `0x607bf6`). The exporter
  composes those passes and clips the native geometry/UVs into 1.11's head and
  foot block models. No other bed colors or colored-bed recipes are added.
- **Shulkers:** the original base/mask and `Shulker_Box_*` palette supply all
  sixteen existing 1.11 shulker-box skins. Legacy 64×32 zombie textures receive
  Java's existing mirrored-limb UV extension to 64×64.
- **Animations:** native frame indices/times and interpolation flags become Java
  `.mcmeta`. The clock and compass strips become the frame textures expected by
  the existing Java item models; no intermediate artwork is painted.
- **UI:** frontend and superflat source scene geometry and pack-specific backgrounds now reload together; see [the menu port](PS4-155-MENUS.md). Original BGRA-encoded FUI bitmap channels become RGBA. Existing scene
  dimensions, input behavior and scale stops are retained. Named nine-grid
  pieces and bitmaps replace their mod counterparts; PS4 supplies HD art, which
  is sampled at the mod's existing SD/HD UI sizes. The native UI font is retained.
- **OptiFine colors:** the pack includes its water colormap and documented G5
  custom-color properties for compatible potion, map, spawn-egg and fixed
  foliage colors. These optional properties require OptiFine Custom Colors.
  G5 shares general map colors with banner colors; it cannot express an
  independent banner palette. Unmapped console palette entries remain recorded
  in the manifest; native per-biome sky/lighting rules are not claimed as ported.
- **Absent content:** concrete, concrete powder, glazed terracotta, parrots and
  console mini-game ring sprites are omitted. Newer blocks/items, recipes,
  colored beds and mini-game behavior are not introduced.
- `enderdragon/shuffle.png` has no established 1.11 resource mapping and is
  explicitly omitted rather than assigned to a guessed Java texture. Superseded
  static dial/moon/terrain animation cells use their named native animated or
  phase-strip replacements.

This release ports the compatible pack artwork and its resource-format glue;
it does not replace Java's entity geometry or all console rendering algorithms.
The original archives and executable are reference inputs, not shipped files.

## Reproduce

Install Python 3, Pillow and (for recapturing native registrations) Capstone.
Obtain the pinned `eboot.bin` separately if recapturing atlas registrations.

```sh
python3 docs/reference-tools/ps4/plastic/prepare_source.py --output /tmp/plastic-source/plastic
python3 docs/reference-tools/ps4/plastic/capture_atlas155.py --eboot /path/to/pinned/eboot.bin --output /tmp/atlas155.json
python3 docs/reference-tools/ps4/plastic/capture_bed155.py --eboot /path/to/pinned/eboot.bin --output /tmp/bed155.json
python3 docs/reference-tools/ps4/plastic/export_plastic.py --source /tmp/plastic-source/plastic --project . --vanilla /path/to/1.11.2.jar
python3 docs/reference-tools/ps4/plastic/validate_pack.py --project . --vanilla /path/to/1.11.2.jar
```

The checked-in captures avoid the executable dependency during normal export.
ZIP order, timestamps and compression are fixed. Tests check 1.11 texture paths,
excluded content, animation bounds, required UI resources, model UV bounds,
source/output hashes, safe installation and palette reset. Native validation
evidence is recorded under `docs/validation/1.14.0/`.

## Panorama and loading artwork in v4

`Data/media.arc:skinHDOrbis.fui` contains distinct Plastic day/night panoramas.
The 1230×216 JPEG bytes are copied unchanged to the existing panorama resource
paths, using the original shared 4100-frame timeline. The day SHA-256 is
`ae8f6ed34839c8cf62b7756f7734ee7df06d9c097855461715244437190c8985`;
night is `27a99fcef21c663d29ace69a87ccdceed779d7acd4c06416c131ae24e500cdea`.
There is no separate Plastic FullscreenProgress scene in this archive: the
Default mcps4155 scene uses Plastic’s native progress-bar and pointer-panel
skins. See [scene rendering](PS4-155-MENUS.md). No loading illustration or
panorama is invented. Original v3 bundles migrate to v4, with custom files
preserved by the existing SHA-256 checks.

## Panorama recheck and v5

The pinned Plastic `Data/media.arc` has Git blob ID
`5963b02b3e7078a5e97db514e75a2cd3f7cbea86`, matching the source archive used by
the exporter. Its original `skinHDOrbis.fui` JPEGs show the older village
landscape. Default’s Orbis JPEGs show the jungle/snow tutorial landscape.
Neither `x16Data.pck` nor `TexturePack.pck` supplies another panorama. The v5
pack keeps the original Plastic bytes and adds native host UI widgets and
correct Superflat tab variants. Selection migration now verifies its saved
options before removing old bundles; see [menu behavior](PS4-155-MENUS.md).

## Startup audio and offhand in v6

Plastic v6 adds the original `hotbar_offhand_slot` bitmap. The bundled pack
contains no music or sound definitions. Its automatic upgrade uses a scoped
visual refresh that keeps the owned startup stream and OpenAL engine alive
even after the intro has completed. Explicit ordinary resource reloads retain
the native sound reload policy after that scope, including if refresh throws.
The existing save/readback verification and original-file hash checks still
precede removal of a retired bundled ZIP.
