# PS4 1.95 packs for 1.17.1

Pinned input: `Nejirus/mcps4@37e258085773f11599cf0ffe29119926769554b7`.
Read `Orbis/DLC/<pack>/{TexturePack.pck,Data/media.arc,Data/x16Data.pck}`;
LittleBigPlanet uses x32Data.pck. Unpack FUI movies from media.arc with the
big-endian name/offset/size table. Base scenes come from
`Common/Media/MediaOrbis.arc`.

`export.py` reads the existing independently recovered 1.95 default texture
registration manifest and native named PNGs. Atlas cell width is image width/16;
this handles LittleBigPlanet's 32-pixel terrain and its 16-pixel item atlas.
`export_pack_menus195.py` reads the actual scene geometry, timeline tab joins,
nine-grid cuts and native skin materials. The menu manifest's historical Java
consumer is named Ps4MenuArt; its input is now ps4_pack_menus.json, from 1.95.
No 1.55 atlas or display list is used by the output.

Example (Pillow, numpy and capstone required):

```
python docs/reference-tools/ps4/packs195/export.py \
  --source '/inputs/Orbis/DLC/Plastic Texture Pack' --base /inputs/fui \
  --project . --vanilla /inputs/minecraft-1.17.1.jar --slug plastic
```

`add_audio.py` accepts decoded Vorbis resources, the previous conversion audit
and verified Git-blob evidence. Every one of the 28 native Binka source blobs is
identical between pinned 1.55 and 1.95. Reusing their verified Vorbis output
avoids a second lossy encode. Cue lists and pools come from 1.95 audio.pck.
`extract_scroll.py` recovers the native selector sound from the 1.95 sound bank.

`supplement.py` adds missing compatible 1.17.1 block/item/new-mob textures and
Netherite armor from supplied modern archives. It uses the 1.17.1 client JAR as
an allowlist and checks entity UV aspect ratios. It excludes modern item
registries, models, shaders, overlays, menus and panoramas. Smithing-only art is
renamed under `textures/modern/smithing/`, leaving all PS4 menus intact.
The original PNG bytes and individual source hashes are recorded. This does
not claim a complete model port for source packs that change entity geometry.

`read7z.py` streams the root texture entries from the supplied 7z archives using
system libarchive. It preserves original PNG bytes, excludes version overlays,
and records the original archive and per-entry SHA-256 values. Revision 2 of
Plastic, LittleBigPlanet and Halloween includes those additions. Their previous
official pack IDs are migrated without changing resource-pack override order;
modified old files remain available.

Smithing uses the native PS4 panel from the current skin, rather than the modern
pack's panel bitmap. Modern smithing icons are imported separately. Invalid
animation frame indices that point outside a supplied PNG are omitted and
recorded in its supplement manifest. No missing image frames are synthesized.

Revision 3 completes native entity filename registrations independently of the
pixel-matched default-pack manifest (`entities.py`). This restores creepers,
zombies, cows, pigs, sheep, spiders, wolves, squid and other native mob art.
Legacy zombie/husk left limbs use Java's mirrored 64x32-to-64x64 UV extension.
Normal, trapped and ender chests use the exact rectangle operations from
Minecraft 1.17.1's PackResourcesAdapterV4; double chests split into left/right
textures (`chest_uv.json`). The game itself is used as a pixel-for-pixel oracle
for all seven chest layouts in each of the five packs.

After native export, `supplement.py --entities` fills remaining compatible Java
entity paths from the supplied archives, preserving every existing entry.
This includes missing villager overlays and newer mobs. Source PNGs with a
different UV aspect ratio are rejected and recorded, rather than stretched.
`read7z.py --entities-only` avoids extracting unrelated assets. Native hashes
are in `*_entities.json`; additional upload hashes and exclusions are in
`*_entity_supplement.json`. Version 1/2 official pack selections upgrade to
version 3, preserving overlay order and user-edited old files.

`compat_entity_uv.py` selects the supplied, explicit `1_21_5` brown-mooshroom
entry after the root image fails the layout check. That entry retains the
1.17 CowModel UV chart. For Plastic and Festive, the lower canvas is entirely
transparent and is cropped without shifting pixels; LittleBigPlanet's entry
already has the correct aspect ratio and is copied verbatim. The provenance
records that deliberate version-specific selection. A renderer/binding
follow-up checks the resulting brown-mooshroom texture in all five packs.
Jellie falls back to the native PS4 default in four packs with no corresponding
replacement; it is not assigned another cat's skin.

Revision 4 (`complete23.py`) restores native named animations whose old filenames
no longer match Java 1.17: colored wool, flowers, magma, portal, kelp/seagrass,
jungle logs and campfire fire. It preserves the original ANIM sequences and
images rather than copying one atlas cell. Native armor paths are translated;
supplied equipment/humanoid and humanoid_leggings netherite textures map to the
unchanged 1.17 armor UV layouts. Villager TGA profession layers are converted
losslessly, with their compatible hat metadata retained.

`recover_villager_skins.py` verifies the native nextInt(6) at 0x761980 and the
saved `SkinId`. `villager-skins-recovery.json` records the renderer/typeinfo,
spawn and layer-builder addresses. Six native base skins are exported per pack.
Java uses a UUID-seeded six-way draw, stable across loads without adding entity
packets; a higher pack's replacement Java villager base takes precedence.

CreativeMenu1080 already exists in the recovered 1.95 scene catalog. The creative
screen now reads that scene, controls, tabs, skins, slot holders and scrollbar
instead of the 7th-gen fixed panel bitmap. Pack 23 QA checks all eight tabs in
five packs and native creative transactions. GPU atlas samples prove that the
six characteristic Halloween animations advance. Native crop stages are also
checked for visible texels, real baked geometry and world rendering; invisible
carrots have not been reproduced in the Forge test client.
