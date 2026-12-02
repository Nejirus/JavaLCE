# Legacy Console 1.14.0 — Minecraft 1.11.2

Plastic from mcps4155 is bundled as a selectable texture pack, including its
compatible game textures and console UI. The current `1.11.2` branch was pulled
before this work; updates through 1.13.7 are preserved.

## Use Plastic

Replace the previous Legacy Console JAR in `mods`, then launch Forge
13.20.1.2588 with Java 8. Select **Plastic** in the horizontal texture-pack bar
or **Help & Options → Texture Packs**. Selection is saved across restarts.
Selecting Default restores the default pack and label palette. The mod installs
the bundled pack automatically; the separately downloadable ZIP is optional.
LCE Look 1.1.3 and OptiFine 1.11.2 HD U G5 remain optional, separate installs.

## Included

- Original block/item atlases, named animation strips and compass/clock frames.
- Compatible entities, armor, shulker-box colors, chests, boats, paintings,
  particles, weather, sun/moon and grass/foliage colormaps.
- Crafting, enchanting, anvil, beacon, trading, brewing, furnace, inventory,
  chest, Shulker and riding interface art; HUD, crosshair, map paper/cursors,
  information panels, menu buttons, sliders, checkboxes and text fields.
- Plastic's native FUI label palette, including trading and potion labels.
- Native red-bed material for the single 1.11 bed item and world block model.
- Compatible OptiFine custom colors, including water, fixed foliage, potions,
  map colors and spawn eggs.

## Accuracy and exceptions

Artwork is extracted from **Nejirus/mcps4155** at
`95264b474a87a9eff55b2e0674a07c307a95f4d2`. Native atlas addresses/UVs, FUI
symbols, source/output hashes, palette data, conversion scripts and exclusions
are included in the source project. No replacement artwork is invented.

Content absent from 1.11.2 is excluded: additional bed colors, concrete,
concrete powder, glazed terracotta, parrots and console mini-game ring sprites.
The unmatched dragon `shuffle` texture is explicitly omitted. The bed's nine cuboids, two material passes and UVs are recovered directly from
PS4's BedModel/BedRenderer. Compatibility adapters split that model between
Java's two block halves and handle shulker materials,
legacy biped UVs, animations and UI resource paths. Java entity geometry and
unmapped console sky/lighting rules remain outside this texture port. G5's
unsupported bad-luck color property is omitted; its source value remains in the
audit palette. See [the detailed mappings](docs/PS4-155-PLASTIC.md).

## Validation

330 automated tests pass. Pack validation checks compatible paths, exclusions,
native output hashes, model UVs, animation frame bounds and required UI art.
Native testing uses the production JAR with Forge 13.20.1.2588, OptiFine G5 and
LCE Look 1.1.3. Menu checks cover 720p, 1440p, 4:3, 4K and 3024×1964 Retina
proportions across all three console UI stops. Selection/reload tests cover
Plastic, Default palette reset and saved selection after restarting Minecraft;
red-bed model checks cover both halves in every direction.

Evidence and the private test fixture are under `docs/validation/1.14.0/`.
Native checks use Mesa software OpenGL; physical displays/controllers and
independent multiplayer clients were not exercised for this texture release.
