# Legacy Console 1.0.20 — Minecraft 1.17.1

The Play Game, world setup, world options, host options and server details now
use resource-pack-aware PS4 menu skins. Default and the five bundled packs use
FUI scenes, skin artwork, label colors and comparison images from
`Nejirus/mcps4@37e258085773f11599cf0ffe29119926769554b7` (PS4 1.95).
The existing main-branch title panorama, Java logo and world-generation rules
are preserved. The shipped 1.95 tutorial remains available in Create.

- Load, Create and Join have native tabs, convex rows, contained scroll arrows
  and separate selection state. Saved servers and discovered LAN games share
  the Join list.
- World setup keeps multiple resource packs in selection order: later selected
  packs override earlier packs. Native catalog descriptions and comparison
  images appear immediately, including after a resource reload.
- The selector plays the original PS4 `Minecraft/UI/scroll` event only when its
  preview changes. The 1.95 bank contains exactly the same encoded sound as the
  earlier recovered event.
- Plastic, LittleBigPlanet, Festive, Candy and Halloween 2015 use their 1.95
  textures and menu skins. Each is installed as a normal format-7 resource pack.
  None overrides the title panorama. The original DLC music pools are included
  for LittleBigPlanet, Festive and Halloween; Plastic and Candy retain the
  ordinary music catalog.
- Candy and Festive additionally include compatible 1.17.1 block/item textures,
  Netherite armor, new mob skins and isolated smithing UI art from the uploaded
  modern packs. Existing mapped 1.95 assets remain authoritative. Modern
  shaders, overlays, item definitions and models are not loaded by 1.17.1.
- Selecting Plastic turns OptiFine Alternate Blocks off before saving options
  and reloading resources. OptiFine is optional. Leaving Plastic does not reset
  the user's setting.
- The particle-order mixin now identifies Forge's six-argument rendering
  overload explicitly, avoiding ambiguous overload selection during launch.

Legacy Join Compatibility is rebuilt as 1.0.20 with the matching required mod
version. It does not alter the new menus, which remain client interfaces.

## Remaining input needed

The executor's upload-transfer limit rejected the supplied Plastic,
LittleBigPlanet and Halloween ZIPs (>32 MiB each). Their 1.95 packs are included;
adding the newer blocks/items/mobs and smithing overrides from those uploads
requires smaller archives containing the texture directories and metadata.
The Candy and Festive uploads were successfully read and converted.

See `PS4-195-PACK-AUDIO.json`, `PS4-195-PACK-SELECTOR-AUDIO.json`, the
`assets/legacyconsole/*_pack.json` and `*_supplement.json` manifests, and
`docs/reference-tools/ps4/packs195/` for source hashes and conversion details.
