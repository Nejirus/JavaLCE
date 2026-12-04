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
