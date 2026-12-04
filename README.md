# Legacy Console 1.15.4 — Minecraft 1.11.2

A console interface and controller mod for Forge. Version 1.10.0 backports the
PS4 menu translations from the 1.17.1 build, with the older PS4 1.55 trading
scene extracted separately. Minecraft 1.11.2 still supplies the actual recipes,
containers, item metadata and server transactions. Original LCE menus, HUD,
audio and controller glyphs continue to serve the rest of the interface.

## Install or update

1. Use **Minecraft Java 1.11.2**, **Forge 13.20.1.2588**, and **Java 8**.
2. Remove the old Legacy Console JAR from that instance's `mods` folder.
3. Put **legacy-console-1.11.2-1.15.4.jar** in `mods`, then launch Forge.
4. Connect an Xbox 360/One, DualShock 3/4 or DualSense through the operating system.
   SDL2 controller libraries and an updated mapping database are bundled.

Single-player needs only this installation; Minecraft runs the world internally.
Settings remain in `config/legacyconsole-client.cfg`. If you enabled Invert Look
to work around the old stick bug, switch it off after updating. Existing worlds and the
normal `servers.dat` list are used. Turn off other programs that translate the
same controller into keyboard/mouse input to avoid duplicate input.

## What changed in 1.15.4

- LittleBigPlanet's world-options tabs now use its native green/teal material instead of the stock gray bitmaps copied into its source archive. Tab alpha, dimensions and joins are preserved.
- Loading-tip text uses the native HTML-label color, including LittleBigPlanet's dark text on the white information panel.
- Confirmation messages use the pack's native normal-label color. Festive's “Save and exit to the main menu?” is now consistent with its other labels.
- LittleBigPlanet updates automatically to v3; the other packs retain v2. Music and shaders are unchanged. Use Join Compatibility **1.3.24**.

## What changed in 1.15.3

- Correct native Festive tab images and imported label colors, Halloween white world-options information text, and LittleBigPlanet green pack descriptions and inventory player background.
- LittleBigPlanet, Festive and Halloween 2015 now use their original PS4 menu/dimension music catalogs. Candy and Plastic retain standard audio. Battle-only music is excluded.
- The updated v2 packs install automatically and preserve the selected pack family/order. Customized copies are retained. Use Join Compatibility **1.3.23**.

## What changed in 1.15.2

- Adds **LittleBigPlanet**, **Festive**, **Candy**, and **Halloween 2015** texture packs converted from mcps4155. They install alongside Plastic and appear in the normal texture-pack selector, without changing the selected pack or hiding your installed packs.
- Includes original block/item/entity textures, supported animations, native UI/HUD skins and colors, pack icons, localized descriptions, comparison images and day/night panoramas. LittleBigPlanet retains its native 32×32 terrain textures and vector-gradient panel shapes.
- The native bed and shulker materials keep their source palettes and texture resolution. Festive water metadata is adapted to Java’s positive frame-duration requirement.
- Standalone pack ZIPs are also available. These are resource-pack ports; bundled mash-up worlds, skin catalogs and music are not included. Plastic v7 and LCE Look 1.1.3 are unchanged. Use Join Compatibility **1.3.22** with this mod version.

See [source assets, conversion and validation](docs/PS4-155-TEXTURE-PACKS.md).

## What changed in 1.15.1

- The server-details Join Game screen uses mcps4155’s original `JoinMenu1080` display list and shared panel, player-button, scroll-arrow and label skins. It reloads with Default, Plastic and future converted PS4 packs.
- Player rows use the source 600×90 button size. The arrow pair stays inside the player list, the Join Game label scales with its button, and the panel stays clear of the footer at every UI size.
- Moving through the horizontal texture-pack selector plays the original PS4 1.55 Miles scrolling recording, with its source gain and fixed pitch. Controller, mouse icons and mouse arrows share the cue. Initialization, unchanged selections and end stops are silent.
- Plastic v7 adds the join scene and migrates the original v6 bundle while preserving the selected pack stack. Use Join Compatibility **1.3.21**. LCE Look 1.1.3 is unchanged.

See [assets, source references and validation](docs/PS4-155-JOIN-MENU.md).

## What changed in 1.15.0

- Legacy worlds use the recovered PS4 1.55 Nether density, surfaces, bedrock walls, caves, decoration order and fortress placement/layout rules. Ordinary Java worlds keep Java Nether generation. Existing chunks remain intact; new chunks use the new generator.
- **More World Options → Reset Nether** offers the original confirmation choices. Confirming resets only the Nether, retains a backup in the save's `legacy-nether-backups` directory, and returns players saved there to a safe Overworld spawn. The Overworld, End, inventories and experience are retained.
- Music changes pools when entering or leaving the Nether or End, while retaining menu/Overworld and pause continuity.
- Eye insertion and End portal activation now play the original PS4 1.55 recordings. Plastic v6 works with the Reset Nether checkbox and dialogs.
- Use Join Compatibility **1.3.20**. Plastic v6 and LCE Look 1.1.3 are unchanged.

See [source recovery, validation and adaptation limits](docs/PS4-155-NETHER.md).

## What changed in 1.14.7

- Legacy Overworld passive spawning uses mcps4155's runtime algorithm instead of Java's sparse 400-tick animal pass: animals check every 80 ticks, other passive categories every 40 ticks.
- Restores the source's separate category and species caps, biome tables, finite loaded-chunk polling order, multiplayer overlap, attempt budgets and squid placement rules. Existing Legacy saves receive the behavior without regenerating terrain.
- Ordinary Java worlds, the Nether/End, hostile spawning, breeding and existing animals retain their previous behavior. Entity AI and save formats remain Java's; unavailable parrots are omitted.
- Use Join Compatibility **1.3.19**. Plastic v6 and LCE Look 1.1.3 are unchanged.

See [source recovery, behavior and adaptation limits](docs/PS4-155-PASSIVE-SPAWNING.md).

## What changed in 1.14.6

- Legacy worlds have PS4 1.55-sized Nether bedrock walls: Classic 288×288, Small 352×352, Medium 512×512 and Large 640×640 blocks. The original chunk rounding and 3:1, 3:1, 6:1 and 8:1 portal ratios are recovered from mcps4155.
- Walls span Y=0–127 with the original one-to-four-block inward edge rule. Bedrock in the Legacy Nether, including its floor and ceiling, cannot be mined in Survival or Creative. The Java border wall is hidden.
- Explored boundary chunks receive the walls when loaded. Exterior saved chunks are preserved. Ordinary Java worlds and the Legacy End keep their previous behavior; Nether terrain and structures still come from Java.
- Use Join Compatibility **1.3.18** for this release. Plastic v6 and LCE Look 1.1.3 are unchanged.

See [recovered sizes, wall rules and verification limits](docs/PS4-155-NETHER-BORDER.md).

## What changed in 1.14.5

- Upgrading the bundled Plastic pack preserves the existing startup music stream after the intro has finished, avoiding a sound-engine restart and track change at the first title frame. The protection is limited to startup and the bundled visual-pack refresh.
- The console HUD uses mcps4155’s original `hotbar_offhand_slot` artwork and 3-pixel item inset instead of Java’s widget. The selected pack supplies the sprite, including Plastic’s original blue version, for both main-hand settings and all three HUD sizes.
- Plastic v6 adds the original offhand bitmap. Selected original v1–v5 bundles migrate to v6 using the existing verified save/cleanup path.
- Use Join Compatibility **1.3.17** for this release.

## What changed in 1.14.4

- OptiFine Alternate Blocks defaults to Off for a new profile and its native graphics reset. Saved choices and the live toggle remain available.
- Host Options, player permissions, player lists and teleport pages draw the original mcps4155 panels, checkbox artwork and player icons from the active pack.
- Superflat uses the same original left/middle/right selected-tab frames as Load/Create/Join. Layer and biome labels include the native text-field inset and center vertically using Java’s font height; biome icons use their own authored positions.
- Pack migration waits until Forge permits saving options, verifies the new selection on disk before deleting old bundles, and recovers a known old pack filename left behind by earlier startup cleanup. It preserves pack-stack order and customized files.
- Plastic v5 supplies the host widgets and tab-frame updates. Its day/night JPEGs remain the exact images from mcps4155’s Plastic archive, including its older village landscape.
- Loading tips use the runtime PS4 text inset and viewport, rather than the preliminary offsets stored in the asset. The native progress filler is preloaded before resource reloads.
- Use Join Compatibility **1.3.16** for this release.

## What changed in 1.14.3

- The Settings category menu opened from Help & Options has no panel behind its buttons. Detail pages keep their panels.
- Graphics, Shaders and Shader Options use the same resource-pack-aware mcps4155 panel as the other settings pages. Plastic supplies its original blue artwork; switching back to Default restores the Default panel.
- Load/Create/Join keeps both scroll arrows inside the bottom of the list, with Down on the left and Up on the right as requested. Each appears only when rows are hidden in its direction.
- Superflat tab captions are centered; layer counts use the native centered count field, with the original icon and block-name positions and icon size.
- The mcps4155 fullscreen loading scene replaces the older loading artwork. Its native progress bar, tip panel and 80-frame timer follow the selected pack. The Java logo retains the title menu’s size and position.
- Plastic v4 adds its original day/night panoramas and loading skins. Original v1–v3 selections migrate to v4; modified copies remain intact.
- Use Join Compatibility **1.3.15** for this release.

## What changed in 1.14.2

- Load/Create/Join uses the original `TabOnLeft`, `TabOnMiddle` and `TabOnRight` FUI frames so each selected tab joins the body correctly.
- Create contains Create New World. The remaining list is reserved for future tutorial and bundled worlds; installed texture packs stay in world setup and Texture Packs settings.
- Saved-world More World Options uses a left-hand tab with a centered label.
- Reapplying Plastic repairs textures cached as missing during the previous Default switch, fixing the checkerboard over the title-screen panorama.
- Settings and texture-pack lists use the original mcps4155 panel skins; the horizontal pack selector uses its native recessed panel.
- Plastic v3 installs automatically. Selected, unmodified v1/v2 bundles migrate to v3 and are removed after the old ZIP handles close; modified files are preserved.
- Use Join Compatibility **1.3.14**, including its matching Forge dependency declaration.

## What changed in 1.14.1

- Settings, Load/Create/Join, create/load, more world options, creative and superflat menus now use mcps4155 display lists and reloadable skins.
- Plastic includes those menu skins, its original localized catalog description and comparison image. The custom PS4 1.55 description is removed.
- Load/Create/Join tab and row text is centered, top/side row padding matches, and the unused bottom storage strip is removed. The browser opens from Play Game on the title screen only.
- Original PS4 slider track/thumb artwork is mapped correctly. Plastic's background covers the full viewport.
- Superflat uses the native layer-action, fixed-bottom-layer and Move Layer behavior, plus the original layer editor and preset scenes.
- The original bundled Plastic v1 selection migrates to v2; modified files are preserved.
- Use Legacy Join Compatibility **1.3.13** with this build.

See [source mappings and menu behavior](docs/PS4-155-MENUS.md).

## What changed in 1.14.0

- Plastic is bundled and selectable in the texture-pack bar and Texture Packs settings.
- Original mcps4155 block, item, entity, armor, painting, animated, map, HUD/crosshair and console-menu artwork is mapped to Minecraft 1.11.2.
- The single bed uses Plastic's red bed. Content absent from 1.11.2, including extra beds, is excluded.
- Pack activation uses native resource reloads and saved selection. Switching to Default also clears Plastic label colors.
- Includes the latest 1.11.2 branch changes through 1.13.7, including its updated HUD and structure generation.

See [source mappings and compatibility limits](docs/PS4-155-PLASTIC.md).

## Previous release: 1.13.7

- Village houses, farms, lamps and roads test PS4 1.55's interior world boundary before acceptance. Roads can shorten to fit, preserving villages the previous final-bounds check rejected.
- A direct native comparison matches 347 village piece graphs and 287 desert temple, jungle temple and witch-hut footprints and orientations. Candidate counts and positions also match 32 complete grids with controlled eligible biomes.
- These checks share biome inputs with the Java port; full PS4 save/terrain parity is not established. Changes apply to newly generated structures.
- Use Legacy Join Compatibility 1.3.12 with this release.

See [the native comparison and its limits](docs/PS4-155-VILLAGE-TEMPLE-AUDIT.md).

## What changed in 1.13.6

- LAN discovery keeps its results when returning from Add Server and rebuilds the combined saved-server/LAN list.
- Air bubbles use the PS4 1.55 artwork and size stops and disappear when surfacing.
- Golden and enchanted golden apple absorption uses the PS4 1.55 heart sprites, row layout and all three HUD size stops.
- Potion-effect levels display Roman numerals through X, with numeric labels for higher custom levels.
- Use Legacy Join Compatibility 1.3.11 with this release.

See [the PS4 HUD reference](docs/PS4-155-HUD.md) and [validation](TESTING.md).

## What changed in 1.13.5

Legacy Overworld villages, temples, monuments and mansions use structure placement rules recovered from PS4 1.55. Witch huts and igloos share the recovered scattered-feature grid. Changes also include village road and house eligibility, mansion orientation near the edge, monument and mansion room order, and saved PS4 igloo orientation and basement choice. Fossil placement has been checked against 1.55. Use Legacy Join Compatibility 1.3.10 with this release. [Reference and verification scope](docs/PS4-155-STRUCTURES.md)

## What changed in 1.13.4

- **Settings → Options → Legacy Movement** uses the 1.17.1 left-stick filter
  for walking, sprinting and boats. Small sideways drift is filtered out.
  Pushing the stick far enough sideways drops a sprint to a walk while
  retaining the sideways input. [1.17.1 movement reference](https://github.com/Nejirus/JavaLCE/blob/ac3c414c0f6950e6314ebfa258b9cb004631937a/LCE-MOVEMENT-REFERENCE.json)
- Use **Legacy Join Compatibility 1.3.9** on servers and LAN hosts running
  this release. [Add-on instructions](join-compat/README.md)

## What changed in 1.13.3

- When nearby monsters block sleep, the game's localized warning appears once
  in chat with either HUD setting.
- Use **Legacy Join Compatibility 1.3.8** with this release on dedicated servers
  and LAN hosts. See [the add-on instructions](join-compat/README.md).

## What changed in 1.13.2

- If a bed rejects sleep during the day, chat shows “You can only sleep at night
  or in thunderstorms.” The notice appears once in chat with either HUD setting.
- Dedicated servers and LAN hosts can use **Legacy Join Compatibility 1.3.7**
  alongside this release. See [the add-on instructions](join-compat/README.md).

## What changed in 1.13.1

- Removes the keyboard dismount hint on horse/donkey/mule mounts with the
  console HUD enabled, preserving other overlay messages.
- Applies the same display-gamma curve to native and GUI loading frames,
  including the transition before the world's shaders initialize.
- Uses the 1.17.1 message strips across the full viewport, with the original
  gray color, opacity/fade, text wrapping and chat-width behavior.
- Adds the 1.17.1 multiplayer bed messages for the sleeper and other players,
  without repeated or all-asleep announcements. Messages stay visible in bed.

See [release notes](RELEASE-1.13.1.md), [source/adaptation details](MESSAGE-PRESENTATION-1131-REFERENCE.json)
and [validation](TESTING.md).

## What changed in 1.13.0

- Smooth loading-frame presentation over the existing PS4 panorama, with UI
  colors isolated from world fog/lightmap/shader state. Native loading progress,
  saving and completion remain in use; tip shuffling keeps the 1.17.1 logic.
- Horse/donkey/mule inventory scenes, riding glyphs and native controls from
  the 1.17.1 build: Cross to jump, Triangle for inventory and R3 to dismount.
- Mounted horse health/jump widgets use the same HUD size as on foot. The
  source HUD safe-zone fit, wither/air visibility and effect tiles are included.
- Selected-item information uses the 1.17.1 source colors, sizing, fade and
  selection rules. Mining wear does not restart the popup; additional lines
  move it clear of the crosshair without shrinking its font with HUD size.

See [release notes](RELEASE-1.13.0.md), [source/adaptation details](HUD-RIDING-1130-REFERENCE.json)
and [validation](TESTING.md).

## What changed in 1.12.1

- Loading screens from the 1.17.1 build now use this build's PS4 panorama,
  progress assets, connection animation and tip panel. Tip shuffling, the shared
  cursor across loads and the seven-second timer use the 1.17.1 implementation.
- Main-menu Help & Options/settings, create, play/join and load menus share the
  PS4 panorama. The pause menu keeps the game visible behind its dark overlay.
- Fixes the Legacy generation crash when a translated PS4 feature places a
  natural pumpkin. The adapter preserves facing on 1.11.2's native pumpkin.
- Supports both Forge and OptiFine G5 loading-renderer paths; native saving,
  connection cancellation and completion remain in charge.

See [release notes](RELEASE-1.12.1.md), [the loading reference](LOADING-1121-REFERENCE.json)
and [validation](TESTING.md) for details.

## What changed in 1.12.0

- Legacy is now a selectable finite Overworld generator, backported from the
  PS4 generation work in the 1.17.1 version. Choose Classic (864), Small (1024),
  Medium (3072), or Large (5120 blocks), and Small/Medium/Large biome scale.
- More World Options has the console size/biome sliders, balanced-seed search,
  seed entry, structures and bonus chest. Superflat is hidden for Legacy.
- Seed, size, scale and generator version are saved in each world. Explicit
  seed `0` is preserved. Existing normal worlds retain their native generator.
- Legacy maps use the console grid and first-map scale, with blank margins
  outside the finite world, including Classic's inset.
- The Overworld uses only 1.11.2 content. Nether and End generation remain native.

The terrain and population kernels are translated PS4 code carried over from
our audited 1.17.1 port. Pre-aquatic mcps4155 routines were cross-checked for the
layer graph, terrain layout and population sequence. Native 1.11.2 structure
pieces/templates remain compatibility adapters; **full PS4 1.55 seed parity is
not established**. See [the generation reference](PS4-WORLDGEN-1120-REFERENCE.json)
and [release notes](RELEASE-1.12.0.md) for the exact scope.

For a new dedicated-server world, set `level-type=legacy`. Optional
`generator-settings={"legacyVersion":1,"worldSize":"classic","biomeScale":"small"}`
selects its finite settings; an empty generator-settings value uses Large/Small.

## What changed in 1.11.0

- The title screen uses mcps4155's original panorama images and animation timeline.
- Select/Back/Share opens the PS4 player list. Worlds without host privileges show
  the list only; privileged hosts and granted players get the same host/player
  controls as the 1.17.1 build. Square no longer opens host options from pause.
- Online Game opens the world to LAN and remembers its setting separately for
  each save, including after restarting Minecraft.
- Gameplay glyphs now cover valid spawn-egg and flint-and-steel targets,
  igniting creepers, and reading books, while keeping the existing item contexts.
- The Maps side tab from 1.9.6 returns in the updated PS4 layout. Copy a filled
  map with blank maps, or zoom out with paper at a crafting table.
- Multiplayer map arrows and off-map indicators retain assigned player colors.
  Player name-tag borders and host-list icons use the same server color slots.

See [PS4-FEATURES-1110-REFERENCE.json](PS4-FEATURES-1110-REFERENCE.json) for
source revisions, original asset hashes and Java 1.11 adaptations.

## What changed in 1.10.1

- Crafting ingredients with Forge wildcard metadata now display a valid block
  variant, including ingredients the player does not own.
- Trading's Inventory label clears the recessed panel bevel. Offer details use
  white text and the original 1.55 selector-relative placement on either side.
  The selector keeps its original width and height and uses PS4 runtime centering. Trading has no free
  inventory cursor or inventory-hover information cards; only the selected
  offer displays its description.
- Crafting categories, families and variant ordering now use the pinned 1.55
  recipe registrations, result matrices and native item/block family fields.
  Banners and fireworks stay in their dedicated special pages. Registered
  1.11.2 recipes remain authoritative; later colored beds and blocks are omitted.
- The furnace uses the PS4 layout, progress artwork, slot sizes and navigation.
  Shulker boxes use 1.55's shared ChestMenu scene with the native Java Shulker
  container and its restrictions, including rejection of nested Shulker boxes.
- Creative ordering uses 1.55's original TabSpec group arrays and ItemBuilder
  order, including Transportation preceding Redstone in their shared tab.
  Java-only items and generated NBT variants remain available. Where the
  executable computes subtype metadata dynamically, the adapter uses the
  registered 1.11.2 variants rather than inventing a PS4 value. This improves
  ordering without claiming complete creative-catalog parity.

The native data, scene hashes and extraction script are included in the source.
See `PS4-MENUS-REFERENCE.json` and `docs/reference-tools/ps4/read_catalog_155.py`.

## What changed in 1.10.0

- PS4 personal/table crafting, banner, firework and dye-armor screens replace the
  Legacy4J layouts. The inventory/description/ingredient-name cycle, twelve-cell
  family bar, variant selector, missing-material marks and contextual prompts use
  the PS4 translations. The dye-item page is omitted, and the catalogue uses
  registered 1.11.2 recipes rather than newer item names.
- Banner designs use Triangle to stage each layer and Cross to create the
  result. Server validation preserves native metadata, checks every material,
  and rejects missing ingredients, excess layers and a full inventory atomically.
  The PS4 behavior still has no banner-on-shield page.
- Enchanting, anvil, beacon, brewing, inventory and single/double chests use the
  PS4 scenes and original artwork. Native 1.11 slots and synchronized progress,
  payment, rename, enchantment and brewing state remain authoritative.
- Trading uses mcps4155's seven-column offer row and original smaller inventory
  cells, with the original required-item labels. It has no newer villager XP bar.
- Container action prompts depend on the hovered item, carried stack, slot
  validity and available room. R2 opens the PS4 description panel; X is its
  keyboard shortcut. Crafting uses Square to cycle description/ingredients.
  Creative prompts and Take/Take All/Clear Quick Select controls now agree.
- User Interface settings include **Console UI Size** with three stops, separate
  from HUD Size and the game's GUI Scale. PS4 item viewports also apply to carried
  items; player-inventory coordinates are restored when that screen closes.

Source revisions, native routine addresses, asset hashes and explicit Java host
adaptations are recorded in [PS4-MENUS-REFERENCE.json](PS4-MENUS-REFERENCE.json).
See [TESTING.md](TESTING.md) for verification and its limits. This release is the
UI backport stage; it does not port the 1.17 world generator or its newer blocks.

## What changed in 1.9.6

- Onscreen keys use the original FJ_KeyboardButtons gray/black faces and yellow
  outline, keeping the existing character grid and controller entry bindings.
- Difficulty has a fifth Hardcore choice. It uses native Java Hardcore at Hard
  difficulty, with host privileges off, permanent locks and native death/spectate.
  Survival worlds created with host privileges off also lock difficulty and
  host rules. Old policy data captures its current difficulty once when migrated.
- More World Options centers tab labels, remembers focus per tab, uses a normal
  height World Type button, and packs retained game options together. Superflat
  has one checkbox; its customizer replaces the non-flat World Type control.
- The new flat editor ports Legacy4J's Layers/Biomes/Properties interface, layer
  edit/add/delete/move, presets, a scrolling 10-column block picker and height
  control. Biomes and properties are the ones supported by Java 1.11.2; layer
  height is limited to 256 blocks. Leaving the editor applies changes; leaving
  an unfinished layer selector cancels that individual edit.

The supplied LCE revision contains a Superflat toggle, **not a layer customizer**.
This editor therefore uses the supplied Legacy4J Java implementation and existing
original LCE widgets, with explicit API/layout adaptations. It is not claimed as
an unavailable C++ customizer port. Source evidence is in LCE-WORLD-CUSTOMIZE.json.

## What changed in 1.9.5

- Menu buttons now draw LCE's original full-size 720p/1080p artwork and bevels,
  replacing the Legacy4J nine-slice approximation. Their original RGB pixels
  supply the gray and blue colors directly, without the old extra dimmer.
- Labels use LCE's installed Mojangles7 bitmap font, source white/yellow/gray
  states, centered placement and black shadow. Disabled buttons retain the
  source face instead of an added dark rectangle.
- The original first-focus pulse and eleven-frame press state run at the
  source 30 Hz timeline rate. Standard 225×20 sizing remains consistent.
- World/server selections use LCE's dedicated taller list-button artwork.
  Text fields, checkboxes, sliders, crafting tabs and HUD glyphs retain their
  existing source-specific renderers. Full-frame Gamma remains available with
  LCE Look 1.1.3.

## What changed in 1.9.4

- Text inputs use the white RGBA defined by LCE's original SD/HD fields.
  Add/Edit Server and Direct Connection now use the same source field artwork;
  the controller keyboard's entry field also uses it.
- The post-menu input gate now counts ten rendered frames, as LCE does after
  Present, instead of ten 20-Hz game ticks. The full source/library path gates
  sticks and gameplay buttons. Held-confirm protection still prevents an
  accidental jump; opening another menu cancels the pending close countdown.
- With **LCE Look 1.1.3** selected, its existing Gamma slider now controls the
  complete rendered frame, including title screens, other menus and the HUD.
  The mod and pack coordinate so the world receives the curve exactly once.
  Shaders OFF, other packs and OptiFine-free installations keep normal output.
  LCE Look remains usable alone, with its existing world-only gamma behavior.
- Optional Legacy Join Compatibility **1.3.4** adds main **1.9.4** support.

## Previous changes in 1.9.3

- The Play Game frame now repeats LCE's original top inset below both panels,
  making the top and bottom margins equal. Java omits the HD scene's unused
  console storage-quota meter and its reserved footer. Source panel art,
  scaling caps, list positions and five-row layout remain unchanged.
- World/server rows use the original ListButton_Norm pixel colors directly.
  They no longer receive the generic 67% button dimming as well. Existing blue
  highlights stay unchanged; other menus retain their established brightness.
- Optional Legacy Join Compatibility **1.3.3** adds main **1.9.3** support and
  retains every earlier supported release.

## Previous changes in 1.9.2

- Restores the original shared raised frame behind both Play Game panels.
  The scene importer previously dropped its unnamed depth-one display object.
  Both recesses now fade over the original opaque gray backing, rather than
  over the panorama. Original SD/HD frame positions, artwork and scaling caps
  are used. Existing blue highlights, list rows and compact checkboxes stay.
- Optional Legacy Join Compatibility **1.3.2** adds main **1.9.2** support and
  retains every earlier supported release.

## Previous changes in 1.9.1

- Checkbox rows now use LCE's original 15-pixel pitch in Options and 18-pixel
  pitch in User Interface, with 12-pixel checkbox hit areas. Mixed lists scroll
  by their actual row heights. Normal buttons stay 225×20 with a 25-pixel pitch.
  This also applies to OptiFine, skin-part and customized-world checkboxes.
- Play Game uses LCE's side-by-side **Start Game** and **Join Game** panels.
  **Create New World** is the first left-hand row, followed by your saves;
  saved servers and discovered LAN games appear on the right. The source
  SD/HD scenes supply positions, five-row lists, original row/arrow artwork,
  panel fades and bounded list navigation. Existing blue highlights stay intact.
- Left/right changes column and remembers each column's selected row. Cross
  selects; Square opens world/server options; R1 also opens save options.
  L2/R2 pages through each list using the original list's paging behavior.
- **Triangle → Join Options** contains Add Server, Direct Connection, Refresh
  and Back. Keyboard J opens it too. These Java address-entry functions replace
  console-platform invitations; the actual servers.dat and LAN lists are used.
- Optional Legacy Join Compatibility **1.3.1** adds main **1.9.1** support and
  retains every earlier supported release. Single-player needs only the main JAR.

## Previous changes in 1.9.0

- Closing the sign editor or another menu applies LCE's ten-tick gameplay
  input buffer. A held confirm button must be released before it can jump.
- Contextual gameplay prompts follow the LCE `Minecraft.cpp` decision tree:
  R2 **Mine** for breakable blocks, L2 **Open** for chests and L2 **Use** for
  workstations, plus the original fishing, bow, food, vehicle and entity labels.
  Hover checks are read-only and never execute an interaction.
- **HUD Size**, under User Interface, selects LCE's three original sizes.
  The source HUD artwork, crosshair, hotbar items and source safe-zone positions
  scale together. Existing gameplay glyph padding remains unchanged.
- Square in the player inventory now performs **Split / Place One** using
  Minecraft's native right-click transaction. The controls guide includes it.
- Binary settings use original LCE checkbox/tick artwork; sliders and world
  text fields also use original SD/HD skins. Multi-choice settings remain
  selectors. Existing blue button highlights are preserved.
- Create/load setup uses the original fully-open 1080p LCE scene geometry,
  including the right-hand pack information panel on first draw, the game-mode
  button, full difficulty slider and horizontal texture-pack selector. The seed
  is in More World Options. Those tabs, checkboxes and text fields use original
  artwork and positions.
- The pack list shows **installed Java resource packs and their own icons,
  names and descriptions**. Left/right previews; confirm applies through
  Minecraft's resource-pack repository. No console DLC pack catalog is added.
- Optional Legacy Join Compatibility **1.3.0** supports main **1.9.0**, retaining
  previous supported releases. Single-player needs only the main JAR.

Java terrain generators remain native Java world types in the source world-size
position. Platform-only online/DLC features are not simulated. Original scene
coordinates and widget art are used over Minecraft's font and rendering APIs;
see `LCE-PORT.md` for the implementation boundaries.

## Previous changes in 1.8.4

- Closing inventory/chest screens retires their controller pointer immediately,
  before pause or another navigation menu can draw its first frame. The pointer
  only draws for the container that initialized it.
- Minecraft's focus-change mouse recentering is tracked on every screen change,
  preventing synthetic motion from briefly restoring the desktop cursor.
  Physical mouse movement and clicks still switch input normally.
- Optional Legacy Join Compatibility **1.2.4** adds support for main **1.8.4**;
  previous supported main versions remain supported. Single-player needs only
  the main JAR.

## Previous changes in 1.8.3

- Music starts during the **Rated E 10+** card as soon as Minecraft's sound
  engine is ready, a few seconds into startup. It follows your existing music
  mode and volume settings. The same stream continues through Mojang, the held
  4J screen, the main menu and gameplay; startup sound-definition refreshes do
  not destroy and restart it. Later resource reloads keep their native behavior.
- Console music continues through the pause screen, its submenus and returning
  to the main menu. The same live stream keeps its playback position; opening
  or closing pause does not restart it.
- Only the stream owned by Console Audio is excluded from Java's world-pause
  list. World effects and other mods' sounds keep the native pause/resume path.
  Leaving a world clears its stopped channels from that list.
- Music volume and track completion continue to update while the world is
  paused. When a track ends, the existing LCE selection and delay rules still
  choose the next track. Normal world sound updates remain suspended.
- Optional Legacy Join Compatibility **1.2.3** supports main **1.8.3** and keeps
  earlier supported releases. Single-player needs only the main JAR.

All existing audio recordings, the focus end ramp, playlist, GUI artwork,
blue/yellow highlights and held 4J intro screen are unchanged.

## Previous changes in 1.8.2

- Removes the abrupt end of the navigation cue with a **32-sample stop ramp**,
  adapting the original Miles library's `DEFAULT_DLRS` and `fade_to_stop` fields.
  The decoded PS4 focus ends at -112 instead of silence; its jump to zero was
  larger than any step within the final 32 samples. The playback ramp reaches
  zero smoothly over those final 0.73 milliseconds at 44.1 kHz.
- The original LCE recording remains byte-for-byte unchanged. Its attack, body,
  duration, rate, gain and pitch settings are preserved. Other cues, music,
  the silent initial selection and the held 4J loading screen are unchanged.
- Optional Legacy Join Compatibility **1.2.2** supports main **1.8.2**, while
  retaining earlier supported releases. Single-player needs only the main JAR.

This is a narrow Java adaptation of the available Miles declarations, not a
reimplementation of its complete mixer. The ramp applies once at the actual
end of the recording, including when the codec reads it in multiple chunks.

## Previous changes in 1.8.1

- The navigation sound now comes from **Minecraft/UI/focus in the active PS4
  Miles bank**, rather than the older Xbox Scroll1 cue. Its original Bink audio
  is decoded once to PCM, retaining all 11,822 samples at 44.1 kHz, unity gain
  and the bank's 0.943874–1.059463 pitch-factor bounds. The old +531-cent base
  pitch is removed. Other five cue recordings remain unchanged.
- Initial highlights are silent in pause, personal crafting, table crafting
  and submenus. Navigation audio follows actual selection changes instead of
  button rendering or replacement widget objects. Controller, keyboard and
  mouse changes produce one cue; idle redraws do not replay it.
- The startup intro now **holds the original 4J Studios image until loading
  finishes**. It stays opaque instead of fading out into the progress panorama.
  Enter/Space jumps to this hold. Forge loading and shared-context/fallback
  cleanup still run normally; there is no extra progress-screen completion wait.
- Mixed-client server/LAN hosts using main 1.8.1 need optional **Legacy Join
  Compatibility 1.2.1**. Single-player needs only the main mod JAR.

The original GUI artwork, blue/yellow highlights and shaderpack are unchanged.
`LCE-AUDIO.json` records the named PS4 bank entry, embedded data hash, decoder
output and original event preset; no replacement sound was synthesized.

## Previous changes in 1.8.0

- Replaced **every Legacy4J sound recording** with the six original LCE menu
  cues: press, focus, back, scroll, craft and craft failure. Three original WAVs
  are copied unchanged; three missing WAVs are decoded from the original XMA
  sound bank, retaining original source rates/lengths and documented cue gains.
  No replacement audio is synthesized. They remain centered when looking around.
- Opening pause, inventory, personal crafting and table crafting uses LCE's
  press cue once. Successful crafting uses its separate pop/craft recording.
  Screen resize/reinitialization does not trigger another opening sound.
- Added LCE's animated player in the upper left while sprinting, crouching or
  flying. Fullscreen HD anchor is (29,39), model scale 12; the source's 30/5
  render-frame timers, fixed look and body-relative rotation are retained.
  **Settings → User Interface → Animated Character** enables/disables it.
- Minecarts use **L2/LT to Ride and Exit**, with a fresh press required to exit.
  Holding Ride across boarding stays aboard. Controller crouch and jump no
  longer dismount a cart. Chest/hopper carts open console containers; furnace
  cart prompts follow the held coal. R2/RT mines carts. Native 1.11 cart physics
  and normal server input packets remain; this is an interaction/UI port.
- Restored the five preconfigured firework rockets from the extended creative
  array, translating typed integer arrays to 1.11 NBT. Their original colors,
  shapes, flight, flicker and trails are preserved. The later ominous banner is
  excluded. Existing creative tab geometry and blue/yellow highlights stay as-is.
- **Console Music: LCE Mix** follows the PS3/PS4 Common audio source: all 22
  overworld tracks share one range in the main menu, Survival and Creative.
  Selection uses the original heard-track flags and bounded retries. First
  music starts without an artificial delay; completed tracks wait 0–3599 original
  frame updates (up to 59.98 seconds at the console 60 Hz cadence). Nether has four tracks; the stock End uses
  its dragon-alive track. Music continues through loading/leaving worlds.
  Jukebox records take priority. Existing optional menu-only Moog City 2 and
  Beginning 2 overrides remain; choose LCE Mix for source selection behavior.
- Added the original LCE yellow splash text file, holiday choices, -17° angle,
  original normalized placement and one-second pulse. The Java logo remains.
- Mixed-client server/LAN hosts using main 1.8.0 need **Legacy Join Compatibility
  1.2.0**. Single-player needs only the main JAR. Shaderpack 1.1.1 is unchanged.

`LCE-AUDIO.json` and `LCE-GAMEPLAY-PRESENTATION.json` record the pinned source,
asset hashes, bank subsongs and porting differences. Xbox-specific historical
music timing and mash-up pack tracks are outside this PS3/PS4 default port.

## Previous changes in 1.7.3

- Fixed discrete sliders getting stuck when using controller/keyboard left and
  right. **Mipmap Levels** now reaches every level from Off through 4;
  **Mipmap Type** reaches Nearest, Linear, Bilinear and Trilinear. The same
  stepping fix applies to the Graphics menu when OptiFine is absent.
- G5's Antialiasing and Anisotropic Filtering controls move between their actual
  supported values. Native compatibility warnings still prevent using those
  features with a shaderpack. Continuous sliders retain their normal 5% nudges.
- Mouse sliders stop dragging when the button is released, including after a
  resource reload. Holding the pointer still avoids repeated callbacks, and
  native options with the same effective value avoid redundant texture reloads.
  Shader sliders call their native change handler only when the value changes.
- For texture shimmer, try **Settings → Graphics → Quality → Mipmap Levels: 4**
  and **Mipmap Type: Trilinear**. Keep Anisotropic Filtering Off when shaders
  are enabled in G5. These preferences remain user-selected and save normally.
- Mixed-client server/LAN hosts using main 1.7.3 should update the optional
  **Legacy Join Compatibility add-on to 1.1.3**. Single-player needs only the
  main mod JAR.

## Previous changes in 1.7.2

- Footer labels and How to Play instructions use LCE's original **Mojangles7
  bitmap atlas** and the advances calculated by `CFontData`, rather than Java
  letter widths. This restores the original leading letter bearing as well as
  the two-source-pixel inset between the glyph frame and its label. Labels are
  vertically centered using the actual visible bitmap bounds of each string.
  Glyph artwork, dimensions, safe zones and blue/yellow highlights are unchanged.
- The crafting controller strip follows `IUIScene_CraftingMenu.UpdateTooltips`:
  **Create**, **Exit**, **Show Description / Show Ingredients / Show Inventory**,
  and paired bumpers for **Change Group**. There are no Craft All or Craftable
  controller prompts or bindings. Square/X cycles the right-hand panel through
  Inventory, Description and Ingredients. Original item descriptions come from
  the LCE source; newer Java items without an original description stay blank.
  Holding Create still repeats single crafts. Keyboard/mouse bulk crafting and
  keyboard F filtering remain optional Java shortcuts.
- Both personal and table crafting and both How to Play pages use these rules
  across PS4/DualSense, PS3, Xbox 360 and Xbox One glyphs. Auto factors remain
  2×/3×/4×/6× at 720p/1080p/1440p/4K. Existing body text still uses Java's font.
- Mixed-client server/LAN hosts should update **Legacy Join Compatibility to
  1.1.2** when using main mod 1.7.2. Single-player needs only the main JAR.
  The shaderpack remains unchanged.

`LCE-PROMPT-TEXT.json` records the original atlas, C++ sources, generated
bitmap metrics and 291 original description bindings. This is a Java adaptation
of the cited source, not an emulation of the full Iggy/Flash text renderer.

## Previous changes in 1.7.1

- Controller glyphs use LCE's **normal tooltip frames**, including their bitmap
  layers, authored proportions, transparent padding and display-list transforms.
  The former 12/14/21 GUI-pixel fit boxes are removed. PS4 face-button frames are
  32 source pixels at 720p and 48 at 1080p; bumper/trigger symbols keep their
  original wider dimensions. PS3 retains its 720p skin. Xbox 360 uses the original
  Windows Xbox tooltip skin; Xbox One uses the Durango skin.
- Padding and spacing follow `UIComponent_Tooltips`, `FJ_ToolTip.UpdateText` and
  `ToolTips.UpdateLayout`: **5% left/bottom safe zones**, the common Button A
  baseline, text at the symbol's right bound with the source TextField inset,
  actual symbol widths, A/B/X/Y action order, and **two original-width trailing spaces** per
  action. These shared rules cover the HUD, settings, containers and menus.
- Both crafting interfaces place **L1/R1 or LB/RB together beside Change Group**
  in the bottom strip, as in `IUIScene_CraftingMenu.UpdateTooltips`. World-menu
  tab hints use the same paired layout. Existing actions and crafting controls
  are retained. Tabs and blue/yellow button highlights are unchanged.
- Both How to Play pages use the same source-sized symbols. Their instruction
  panel has more room for the naturally wider stick and trigger images.
- Auto still scales 2×/3×/4×/6× at 720p/1080p/1440p/4K; 1440p and 4K use the
  1080p source geometry. Existing manual GUI scale choices remain available.
- Update **Legacy Join Compatibility to 1.1.1** on mixed-client servers/LAN
  hosts using this release. It also supports Legacy Console 1.6.15 and 1.7.0;
  console clients must match their server's main mod version.

`LCE-GLYPHS.json` records all 143 original bitmap exports, pinned movie/code
hashes, source dimensions and adaptations. The layout uses Java's font renderer
and its letter widths; original 5-unit space advances are preserved. It does not emulate LCE's font rasterizer or claim that
Java's translated labels have identical pixel widths. The shaderpack is unchanged.

## Previous changes in 1.7.0

- **Console Auto** GUI scaling uses a 640×360 canvas: 2× at 720p, 3× at
  1080p, 4× at 1440p and 6× at 4K. The original HUD720/HUD1080 scene positions,
  5% safe zone, bitmap scales and slot spacing supply the layout. Existing
  installations migrate once to Auto and the original HUD position; manual GUI
  scales remain available under Settings → User Interface.
- The floating HUD uses **31 original LCE bitmap assets**, including the hotbar,
  selector, health, food, armour, air and experience bars. Java renders item
  sprites, counts and durability. Offhand uses its real Java widget beside the
  console bar. Spectator, hardcore, mounted living entities, extra health,
  absorption and Wither use the native floating Java HUD to retain their
  additional information. Boss/attack indicators and other Java overlays remain
  native. 1440p and 4K scale the 1080p layout; LCE has no original 4K scene.
- **Settings → Control → Controller Glyphs** offers Automatic, PlayStation 4,
  PlayStation 3, Xbox 360 and Xbox One. PS3/Xbox artwork comes directly from
  the LCE platform skins, including HD PS4/Xbox One bitmaps at 1080p and above.
  The preferred original PS4 art is preserved. Prompts
  and both How to Play pages change together. DualSense uses the PS4 art.
- Xbox, DS3, DS4 and DualSense use SDL's canonical controller positions. All
  existing actions remain: L3 changes view, R3 crouches/descends, face buttons,
  triggers and bumpers retain their console behavior. The OS must expose the
  controller through a supported driver; DS3 requirements depend on the OS.
  Only one active local player is supported.
- Menu repeat timing is translated from LCE UIController: immediate movement,
  then **300 ms** before the first repeat and **100 ms** between repeats. Held
  hotbar scrolling keeps LCE's separate **300/200 ms** timing and safeguards.
- Connected controllers activate main-menu navigation **before its first draw**.
  Play Game starts highlighted without pressing a button. The invisible startup
  cursor is handed directly to menu input, avoiding a visible restore/re-hide.
  Real mouse input still restores mouse navigation.
- Button size is fixed at **100%**, normal brightness at **67%**. Their former
  settings and config keys are removed; the blue/yellow highlight is unchanged.
  The main-menu logo now shares the pause menu's vertical position and size.
- For mixed servers, update the separate **Legacy Join Compatibility** add-on
  to **1.1.0**. It supports Legacy Console 1.7.0 and the previous 1.6.15; modded
  clients must match their server's Legacy Console version.

Asset paths, hashes and pinned C++/Flash references are in
`LCE-DISPLAY-CONTROLLERS.json`. SDL2 is retained for Java 8 compatibility;
SDL3 is not required for these controller families. Hardware controllers were
not available for this build's automated/simulated-controller checks.

## Previous changes in 1.6.15

- **Settings → Control → Crouch to Shield** adds Legacy4J's optional shield
  controls. It starts **Off**, preserving ordinary L2/right-click shields until
  you enable it. The option is saved and Reset to Defaults switches it off.
- When enabled, crouching automatically raises an equipped shield, preferring
  the offhand. Stand up to lower it. R3's existing crouch toggle and keyboard
  Sneak both work. L2/right-click no longer raises a shield by itself; normal
  block interactions and other items keep their native behavior.
- Attack, Use and Pick Block take priority over automatic blocking. Native
  durability, blocking delay and axe-disable cooldown remain. Menus, focus
  loss, sleep/resume buffers, riding and creative-flight descent do not start
  automatic shielding. This uses ordinary Minecraft use/release transactions.
- Holding **L1/R1** cycles the hotbar using LCE's original **0.3-second initial
  repeat delay** and **0.2-second repeat interval**. Taps still move one slot;
  cycling wraps across all nine slots. L1 wins simultaneous repeats. Menus and
  focus/disconnect guards stop gameplay scrolling; release a bumper carried
  out of a menu before scrolling again.

Shield behavior follows the current Legacy4J `LegacyShieldControls`; the older
1.20.1 reference remains the source for existing artwork and menus. This client
option requires actual crouching, so the newer reference's passenger exception
is omitted. `CONTROLS-REFERENCE.json` records both pinned code references.

## Previous changes in 1.6.14

- Hide the native mouse cursor from window creation through all intro and
  loading screens, for both the threaded loader and its main-thread fallback.
- Restore the previous cursor when loading finishes. Physical mouse use and
  controller navigation keep their existing cursor behavior in menus.

## Previous changes in 1.6.13

- Boat prompts use the LCE **L2 Sail / L2 Exit** bindings and original PS4
  trigger artwork. Steer with the left stick; partial stick movement gives
  partial thrust and steering. The right stick still looks around.
- Holding Sail while boarding cannot immediately exit. A fresh L2 press exits
  through Minecraft's normal server-validated dismount; holding that press
  afterward cannot place a block or use the held item. Release before using it.
  R3 crouch and Cross jump do not dismount a boat.
- Minecraft opens fullscreen before its window is created. **F11** remains the
  normal fullscreen/windowed toggle after launch.
- Forge's startup canvas uses original LCE ESRB, Mojang and 4J intro images,
  source fade timings, panorama, progress-bar artwork and rotating gameplay
  tips. Loading uses actual Forge progress. **Enter or Space** skips the intro.
  The loader and its original OpenGL ownership/pause/finish logic remain.
- The core loading hook is included in the same mod JAR. No extra coremod or
  OptiFine installation is required. Drivers with Forge's threaded splash
  disabled use a main-thread LCE fallback, refreshed at real loading steps.

The referenced seventh-generation boat predates oars. This build follows its
controls and prompts while retaining Java 1.11.2 boat types, two seats, rowing
physics, buoyancy, collisions and networking. It does not replace them with the
older fragile-boat physics. Startup status text describes Java loading tasks;
the platform-neutral Minecraft logo avoids Xbox-specific branding.
`STARTUP-BOAT-REFERENCE.json` records all new source paths and asset hashes.

## Previous changes in 1.6.12

- Fixed the **bright rectangle around the brewing arrow**. Java 1.11's image
  loader was brightening the original grayscale PNG's background. The arrow
  now keeps its source RGB values, matching the surrounding panel. Its
  original file, position, size and animation are unchanged.
- The correction survives resource reloads and preserves colored/transparent
  resource-pack replacements. Blaze-powder fuel and the Legacy4J layout remain.

## What changed in 1.6.11

- Brewing now uses **Legacy4J 1.20.1's brewing screen**: its 213×225 panel,
  bottle and ingredient positions, visible blaze-powder slot, coil, fuel bar,
  inventory placement and original progress images. Slot highlights and items
  share its inner-face measurements. The same layout works at 4× and Auto.
- **Blaze powder is required again.** The automatic fuel handler is removed;
  all brewing uses Minecraft 1.11.2's native rules. One powder supplies twenty
  brews, each brew spends one charge, and empty fuel blocks the next recipe.
  Quick Move targets the fuel slot through ordinary inventory clicks, avoiding
  1.11's ingredient-first limitation. Recipes, timing, inventory validation and
  saved data remain native.
- Existing powder, saved fuel charges and active brews are preserved. A stand
  used in 1.6.10 can have one remaining saved charge; this update lets it run
  out normally and never refills it automatically.
- The enchanting glyph font and larger animated book from 1.6.10 remain.

## What changed in 1.6.10

- Enchanting offers use **Standard Galactic glyphs**, following LCE's
  alternate-font renderer. The book uses LCE's orthographic rendering and
  control-height sizing, making the open model about 49 GUI pixels wide.
  Its native opening/page animation, enchant costs and Legacy4J layout remain.
- Brewing uses the **original LCE scene backgrounds and runtime skin images**,
  including the distinct compact scene at Auto/6× on a 1440p display. Panel
  placement, centered title, bottle/reagent positions, inventory spacing,
  item viewports and highlights follow the source movie and slot-list code.
  Arrow and bubble masks use the original progress-bar behavior and artwork.
- In single-player, brewing has LCE's **four working slots and no powder fuel
  requirement**. Blaze powder quick-moves into the ingredient slot. Existing
  saved fuel items are preserved in Java's hidden fifth slot, accessible with
  console menus disabled. Java 1.11.2 potion recipes, 20-second brewing time,
  hoppers and inventory transactions remain native. Multiplayer keeps Java's
  original fuel interface.
- `BREWING-REFERENCE.json` records the 12 new source exports, source hashes,
  measurements and Java adaptations. Existing creative tabs are unchanged.

## What changed in 1.6.9

- Help & Options has one **How to Play** entry; the duplicate Controls entry
  is removed. Its control sheets use the existing original PS4 Cross, Circle,
  Square and Triangle images, fixing the missing icons.
- Resume uses LCE UIController's **ten-count menu-close buffer**, translated
  to ten Java game ticks. Movement, look and gameplay actions wait while it
  expires. A held Cross/Jump must be released before it can become a jump;
  holding Resume cannot trigger one after the delay.
- Brewing uses the original LCE composite at its movie's half-pixel position,
  with 24×24 item viewports and highlights filling each large holder's inner
  face behind the items. Empty bottle artwork receives the highlight too.
  Arrow clipping retains the original scale; bubbles use the seven C++ states.
  Java 1.11's extra blaze-powder supply retains Legacy4J's fuel controls.
- Enchanting follows **Legacy4J 1.20.1**: its 215×217 panel, recessed offers,
  input/lapis positions, 21-pixel inventory pitch, six original enabled/disabled
  numbered icons, seeded labels, costs and requirement tooltips. Minecraft's
  real book animation and native enchant transactions are retained.
- Creative catalog and hotbar item icons fill the original holders' inner
  squares. The highlight covers that same inner face and renders below items,
  including stack counts and durability bars. Native drag previews remain.
  **Creative tab artwork, geometry, ordering and selection are unchanged.**

## What changed in 1.6.8

- **L2/right-click reopens placed signs**, including signs read back from a
  saved world. The server reauthorizes the native edit session, then opens
  the existing four-line console editor and onscreen keyboard. Done commits
  through Minecraft's normal sign update; Back retains the original text.
  Adventure/spectator and protected positions remain restricted. Sneaking
  keeps the ordinary item interaction, and command-bearing map signs retain
  their normal action.
- Waking applies LCE's **two-second delay to held Use**, preventing the wake
  press from placing blocks or using an item as the screen closes. It covers
  controller and physical mouse/keyboard input. Releasing Use permits a new
  deliberate press immediately; automatic wake follows the same protection.
- In-game PlayStation prompts share the menus' **5% left margin, spacing and
  bottom baseline**. Their order, size and the floating HUD placement remain.
- Panorama filtering repeats horizontally and clamps vertically. Its first
  and last rows no longer blend into one another, removing the thin edge
  lines. Original LCE image files, scroll speed and menu highlights remain.

## What changed in 1.6.7

- Empty helmet, chestplate, leggings, boots and shield artwork receives the
  inventory highlight too. Java's duplicate empty-equipment atlas draw is
  suppressed; the original reference sprites remain. Actual item sprites
  still render above the highlight.
- Regular chest, furnace, anvil, enchanting and brewing inventory cells use
  the same inner-face highlight. Compact large-chest holders scale it with
  their own inner face. The furnace's large result holder retains its smaller
  native 16×16 highlight, as requested; its progress artwork is unchanged.
- Sleeping follows LCE's active `Minecraft.cpp` / `LocalPlayer.cpp` path:
  the darkening world and an **L2 — Wake Up** prompt, with **no chat strip or
  large menu button**. A fresh L2 press or mouse right-click wakes through the
  native server packet. Holding Use to enter bed does not immediately wake
  you. Escape is retained as a keyboard shortcut; sunrise wakes normally.
- Death follows `UIScene_DeathMenu`: You Died!, Respawn and Exit Game, LCE's
  original button placement and red fade. Canceling Exit leaves you on the
  death screen. Back cannot dismiss it. Java's initial respawn-button delay
  and hardcore spectating behavior remain under the native implementation.
- Main-menu buttons now match **Help & Options: 225×20, 25-pixel pitch**.
  The blue/yellow highlight and right-aligned build metadata remain.
- The panorama uses LCE's original **820×144 day/night images**, copied without
  editing. Its skin movie supplies the six-source-pixels-per-second scroll;
  `UIComponent_Panorama` supplies the day/night threshold. Main menus use day.
  `SCENES-REFERENCE.json` records source and image hashes.

## What changed in 1.6.6

- The title-screen build number and copyright are right-aligned in the bottom
  corner, clear of the bottom-left Select prompt.
- Pause and Host Options now match Help & Options: **225×20 buttons on a
  25-pixel pitch**. Pause scrolls at compact scales so Exit remains accessible;
  controller, keyboard and wheel navigation wrap. Entering a submenu resets
  focus to its first row.
- Load, Create and Join rows share their original one-pixel black outside
  border. Rows still touch, fill the list width and retain their original
  blue/yellow selection. Shared edges belong to only one row for mouse input.
- Player-inventory hover fills the holder's inner face, underneath the item.
  The original 18×18 highlight scales with the 20×20 holder artwork, preserving
  its bevel and the established 21-pixel spacing. Native slot actions and the
  console cursor still use the same holder bounds. Creative's player inventory
  uses the same screen.
- OptiFine buttons already used the Help & Options dimensions in 1.6.5. Video,
  Details, Quality, Animations, Performance, Other and Shaders are checked again
  at 1440p in 4× and Auto; their native adapter is unchanged.

## What changed in 1.6.5

- Menu and inventory sounds are centered mono. The original recordings remain
  byte-for-byte intact. Their decoded UI audio is downmixed where necessary and
  sent identically to both speakers, bypassing Java 1.11's directional panning
  of mono world sources. Facing direction no longer changes UI balance.
  Music and positional gameplay sounds keep their native audio path.
- Settings use the same **225×20 buttons and 25-pixel row pitch** as Help &
  Options: categories, Audio, Control, Graphics, User Interface, OptiFine pages,
  Keyboard Bindings, Language and Skin Parts. Longer lists scroll using those
  dimensions instead of shrinking controls. At 1440p, lists fit up to eight
  rows at 4× or five at Auto/6×. Navigation still wraps.
- OptiFine-specific controls remain hidden when OptiFine is not loaded. Without
  it, Graphics shows the twelve ordinary game settings. OptiFine G5 remains an
  optional separate JAR.
- Crafting previews use the original LCE panel and selector cell artwork
  directly, removing the second square drawn inside each slot. Unavailable
  recipe icons use LCE's 16/31 fade and preview counts are hidden as in its C++
  renderer. Ingredients, result counts and actual crafting behavior remain.
- Menu PlayStation prompts now sit at the bottom left, using LCE's 5% HD safe
  margin. Existing in-game prompts and the floating HUD retain their positions.
  Trading's Inventory heading is centered clear of the inset pane's bevel,
  including when enchanted-book descriptions expand the menu.

## What changed in 1.6.4

- With **OptiFine 1.11.2 HD U G5** installed, Settings → Graphics uses the
  existing console style for Video, Details, Quality, Animations, Performance,
  Other, Shaders and shader-pack option pages. Sliders, disabled options,
  compatibility checks, animation presets, reset confirmation and saves use
  OptiFine's real controls and handlers. Square (F1 on keyboard) opens the
  original option description. Circle/Escape returns; navigation wraps.
- Install your **OptiFine_1.11.2_HD_U_G5.jar separately in the same mods folder**.
  OptiFine is optional and is not included in this download. Without it,
  Graphics keeps the existing twelve vanilla controls. The extended GUI scale
  range remains available with OptiFine, including 4×/6× at 1440p.
- Upgraded maps now use Minecraft's fixed, nested grid, choosing the tile
  containing **the player's position when crafting the upgrade**. Same-scale
  tiles meet without overlap: level 0 covers 128×128 blocks; levels 1–4 cover
  256, 512, 1024 and 2048 blocks per side. A map made just across one side
  covers the neighboring tile when both maps are at the same zoom level.
- Example: at level 1 the tile from X=-64 to X=192 meets its neighbor from
  X=192 to X=448. Exact boundaries belong to the tile starting there. Negative
  coordinates use the same grid. Upgrades can change the center; the selected
  tile follows your current location, even if the old map is elsewhere.
- Players inside the actual map area keep an arrow, including its outermost
  pixel. The normal outside dot appears after crossing the true edge. Tracking
  settings persist. Existing map IDs, explored terrain and centers stay as saved;
  the new grid applies to newly upgraded map IDs. Copies retain the selected ID.
  The equal paper border, coordinate margin and item-frame rendering remain.

## What changed in 1.6.3

- Pause follows LCE's six floating rows: Resume Game, Help & Options,
  Leaderboards, Achievements, Save Game and Exit Game. The original world's
  lighter LCE shade and centered Minecraft logo replace the enclosed pause box.
  Leaderboards opens Java's local statistics. Host Options is available through
  Square or keyboard H; saving and the permanent Survival rule still apply.
- Settings follows the common LCE scene's six category rows: Options, Audio,
  Control, Graphics, User Interface and Reset to Defaults. The individual option
  lists use original LCE panel artwork and tighter rows, showing up to ten
  settings at 4× scale and six at Auto/6× on a 1440p display. Scroll arrows sit
  outside the controls. Circle/Escape goes back, as on console.
- Up/Down wraps between the first and last available entry in the main menu,
  pause, Help & Options and settings. Keyboard arrows and mouse-wheel selection
  wrap too. Scrolling a settings list back to its beginning resets its viewport.
- Reset to Defaults uses a confirmation and restores the console mod's profile
  (controller, interface, movement and menu audio). Java's own video, sound,
  language and key bindings retain their values. The blue/yellow selection
  highlight, existing texture bytes, sounds and map behavior are retained.

## What changed in 1.6.2

- The held map image is smaller and centered in the paper, with equal borders
  on all four sides. All terrain pixels and player markers scale together;
  the coordinates stay in the clear top margin. Original LCE paper is retained.

## What changed in 1.6.1

- Upgrading a map retains its original center and expands its entire previous
  area. A position that was inside the source map remains inside the upgraded
  map. Tracking settings survive every zoom, including unlimited tracking.
- Held maps use the original LCE `mapbg.png` paper texture. The full map image
  and its icons are inset together, leaving a paper border and a clear top
  margin for the coordinates. No terrain is cropped and map save data is unchanged.
- Maps already shifted by 1.6.0 retain their saved area. If such a map is below
  level 4, zooming it once with this build includes the area clipped by its last
  upgrade. A level-4 map needs its original lower-level map or a save backup;
  the old build did not record where the previous map was centered.

## What changed in 1.6.0

- Signs use LCE's original wooden background and four-line entry layout. Select
  a line to open the existing console keyboard. Each line accepts 15 characters
  within Minecraft's 90-pixel limit. Returning from the keyboard keeps the draft;
  Done/Options sends one native sign update, and Back discards the sign draft.
- A Maps side tab provides Zoom Out and Copy Map selectors. At a crafting table,
  zooming consumes a filled map and eight paper, creates a new map ID and advances
  one level, up to level 4. Copies use blank maps, retain the source identity,
  name and mapped area, and work in personal or table crafting.
- Crafting finalizes the result before inserting its copy, following Legacy4J.
  Map callbacks therefore reach the actual inventory item. Failed crafts reserve
  capacity first, so they cannot charge materials or allocate a map ID. Existing
  pending upgrades from earlier builds finish when opening console crafting,
  without charging their ingredients again.
- The initial release rounded zoom centers to Legacy4J's grid; 1.6.1 corrects
  this to retain the complete source area. Held maps show LCE's floored
  `X: …, Y: …, Z: …` coordinates on the paper, including the offhand. Item-frame
  maps keep their normal presentation. Original map colors, icons and save data
  remain under Minecraft's map system.

## What changed in 1.5.5

- Trading navigation stays on offers. Up/Down, Triangle and L3 cannot enter
  inventory-slot selection, and the inventory pane is display-only for mouse
  clicks too. Cross trades, Left/Right and shoulders select offers, and Circle
  returns. Price/stock indicators and selected-book enchantments remain.
- Creative and crafting selected borders use the original LCE source spacing
  and widths, including fractional coordinates. Lower highlight corners meet
  the panel's white border, while tops and icons retain their fixed positions.
- Play and extended crafting tabs reach the frame's exact 7.5-pixel join,
  removing the leftover white stripe below the selected face.
- Crafting's inactive side tabs draw behind the frame; the selected side tab
  opens into it. Original upper/middle/lower vertical tab sprites are used,
  and their icons remain stationary. Existing inventory spacing is retained.

## What changed in 1.5.4

- Creative and personal/table crafting tabs keep their visible top borders and
  icons at the same height when selected. The original LCE selected bitmaps
  retain their exact half-height, with their transparent top margins registered
  against the inactive composite panel. No source artwork is edited.
- Load/Create/Join tabs keep the same rectangle and label position in both
  states. Banner, Firework and Dyeing subtabs also stay stationary. Inactive
  tabs still render behind the panel, and top-edge mouse clicks follow the art.
- Player-inventory holders now measure 21×21 pixels on the existing 21-pixel
  pitch, matching the contiguous chest-style cells. Inventory, hotbar and
  equipment holders touch without changing native slot IDs or item positions.
  Controller snapping uses the same enlarged holders and exact half-pixel centers.

## What changed in 1.5.3

- World, creation and server rows now fit inside the complete three-pixel list
  bevel. Each side is one GUI pixel farther inward and rows are two pixels
  narrower, while adjacent rows still touch. Icons and text remain aligned.
- Releasing the controller stick over an inventory/container square snaps the
  pointer to its center, following LCE's container input behavior. The drawn
  bounds are shared with snapping, including the large furnace result holder
  and compact chest slots. Half-pixel centers render accurately too.
- Snapping works while carrying an item. Native pickup, placement and sounds
  are retained. Empty space and physical mouse movement remain free; controller
  sensitivity/stick settings still apply. Focus-only menus retain no cursor.
- Delayed native cursor-position events are recognized by their coordinates,
  preventing slow frames from switching to the mouse after a snap.

## What changed in 1.5.2

- End Crystal appears only in Miscellaneous. Hay Bale and Bone Block appear
  only in Decorations, following the original Legacy4J category arrays.
  Java fallback entries are added after all reference tabs, preventing copies
  from remaining in an earlier category. Every unique item is retained.
- Flipped only the unlit furnace flame relative to 1.5.1. The working lit
  flame, fuel clipping and cooking arrow are unchanged. Both original texture
  files are retained without editing.
- World, creation and server rows touch vertically and fill the list frame's
  inside width. The extra side/top padding is removed. Drawing, mouse hits and
  controller focus share their final bounds; Back stays outside the list.
- Icons are two GUI pixels smaller and remain vertically centered. World
  screenshots and grass-block artwork now use the same horizontal alignment.
  The two text lines keep their centered vertical grouping and text column.
- Button Size changes the row height while rows keep the full list width.
  The blue highlight artwork/tint and in-game HUD remain unchanged.

## What changed in 1.5.1

- Furnace fire is rendered upright from the original artwork. Its 12 fuel
  stages and the arrow's 24 cooking stages retain a fixed image scale as they
  fill, removing the arrow's alternating-width stretch.
- Personal crafting uses its own composite panel's row origin. Both personal
  and table holders center correctly; the working table geometry is retained.
- World, creation and server rows keep their title and subtitle together as
  a vertically centered two-line group.
- Trading no longer highlights inventory underneath the hidden cursor while
  offers have controller focus. Inventory focus highlights one cell, including
  at shared cell boundaries. Book details and red availability boxes remain.
- Vertical settings, Language, Keyboard Bindings and texture-pack lists
  reserve a separate strip for scrolling arrows above Back, so the arrows
  cannot overlap the last option at either GUI scale.
- Picking up, placing, splitting and quick-moving items plays the existing
  reference press sound. Mouse and controller use the same native slot action
  path; a drag distribution produces one sound instead of one per inner step.

The blue highlight, in-game bottom-left prompts, floating HUD and permanent
Survival rule remain unchanged. No artwork or audio files were modified.

## What changed in 1.5.0

- Crafting row holders retain square proportions at 4× and Auto GUI scale.
  Inner holders, items and selection frames use their actual centers, including
  half-pixel positions where odd and even image sizes meet.
- Banner, Fireworks and Dyeing now follow Legacy4J's icon subtabs, vertical
  ingredient selectors, Add/Remove controls, upper-right item details and lower
  recipe/inventory panes. The earlier freeform buttons and colour palette are
  replaced. Banner has Copy/Shield, Fireworks has Star/Fade/Rocket, Dyeing has
  Armour/Item. Banner pattern creation adapts the reference Loom selectors to
  Minecraft 1.11's actual crafting recipes.
- Fixed six unsupported bark-log metadata variants and the console-only slab
  model. Creative entries are checked against actual registered item models.
  Elytra is grouped with tools, weapons and armour as requested.
- Save/server rows use the original convex menu-button sprites. Icons center
  inside the final button bounds; inactive Play tabs render behind the body.
- Menu glyph strips center as a whole using actual text widths. **In-game
  bottom-left prompts, floating HUD and the blue highlight remain unchanged.**
- Controller navigation in settings, title, world/server selection, crafting
  and trading uses focus, without a movable controller cursor. Inventory/chest
  cursor controls and sensitivity remain available.
- Settings, language, key bindings and texture-pack options use continuous
  vertical lists. Focus scrolls the list by rows; page buttons are removed.
- Server Name and Address are focusable controls. Cross opens the on-screen
  keyboard; controller entry preserves both fields when returning and saving.
- Trading shows actual known offers, without fabricated empty placeholders.
  LCE-style red boxes mark unavailable offers and missing payment items. Native
  stock, inventory space and payment validation still apply.
- The selected trade's native item details appear in the GUI without mouse
  hover. Enchanted books show their stored enchantment names and levels.

## Retained controls and presentation

Original LCE furnace, chest, anvil, enchanting and brewing artwork/layouts remain
in use. Crafting-family order follows the C++ registration sequence; creative
ordering uses the extended Legacy4J arrays. PS4 icons come from the original
Orbis skin. Permanent Survival world restrictions introduced in 1.4 remain.


- R3 is held to descend while flying; releasing stops descent. Ground crouch
  remains a toggle.
- Triangle opens the **player inventory** in Creative, with equipment and a
  character preview, without Java's disposal slot. Square opens the separate
  creative picker, both in the world and from the inventory.
- Java's creative categories are replaced by the **eight LCE categories** and
  **10×5 grid**, translated from `IUIScene_CreativeMenu`. The original 424-entry
  translation remains as a fallback; extended order comes from Legacy4J.
- Added the right-hand creative scrollbar. Wheel, triggers or the unused
  inventory stick change pages; each category remembers its position. Taking
  an item uses LCE's compatible-stack/empty-slot quick-select behavior.
- Reduced footer glyphs to 12 GUI pixels and kept them within the screen edge.
  Crafting, creative and Play tabs now join the panel edges.
- Added console chat with up to ten lines above the floating HUD, retaining
  native history, rich links and command completion. Achievement notices use
  the original Legacy4J pointer panel centered near the top.
- More World Options has world/game sections and an option-description pane.
  Selected game mode and difficulty are applied through the integrated server,
  subject to the permanent Survival rule.
- Join now shows actual server details and available player names before the
  Join action. Saved Java servers and LAN discovery provide the game list.
- Removed the World/Server Options footer button. **Square** opens options for
  the focused row; mouse users can right-click it. Back remains accessible.
- More World Options uses the same blue button highlight as other selections.
  **The original blue highlight texture and tint are unchanged.**
- Held crafting now waits **8 ticks**, then repeats every **2 ticks**: 400 ms
  and 100 ms at Minecraft's normal 20 ticks per second. Release stops repeating.
- Centered the visible Minecraft logo and removed the Legacy Console subtitle.
- Main menu music is **Moog City 2 and Beginning 2**. Audio settings can use the
  mix or either track alone. World music continues to use Minecraft's system.

See **LCE-PORT.md** for the pinned source files, translated functions and Java
adaptations. The source package includes all three asset provenance manifests.

## Permanent Survival world rule

When a single-player world is first created in **Survival with host privileges /
cheats off**, its creation settings are recorded in
`data/legacyconsole_origin.dat` inside that save. Load Game and Host Options
disable the mode/privilege controls for that world. The integrated server also
enforces Survival and no commands, including when opening the world to LAN.
Closing Minecraft and reopening the save keeps the restriction.

Worlds created in Creative or with privileges enabled remain editable. Older
Java saves have no reliable original-creation history: on first launch with this
version, their existing saved mode and cheat setting are recorded before launch
edits. This cannot reconstruct settings that changed before installation.

This is the user's requested **stricter rule**. The referenced LCE code allows
some later changes after an achievements warning; it does not enforce this
permanent prohibition. This rule applies while the mod is installed, to local
worlds and their LAN sessions. Dedicated servers keep their own permission rules.

## Interface and settings

Under **Settings → User Interface**, adjust GUI Scale, Button Size, Normal Button
Brightness and HUD Bottom Margin. For **2560×1440**, start with **4×**. Auto uses
6× at that resolution. Buttons default to 85% size. Normal buttons are darker;
the original blue highlight stays unchanged. Opening a submenu focuses its first
enabled control and discards the previous screen's selection.

The default Minecraft hotbar and status bars float above the screen edge. The
two in-game prompts are horizontal at the bottom left: Inventory and either
Crafting or Creative, according to game mode. Chat sits above this safe area.

Player inventory, chest, creative picker and other permitted container screens
use the original white console crosshair cursor. Crafting/trading and ordinary
menus instead use focus and discrete slot navigation.
The OS cursor hides during controller use and returns with mouse input. Pointer
motion runs every rendered frame. Under **Settings → Control**, adjust **Menu
Pointer Speed** and **Inventory Cursor**. Left stick is the default; right stick
or both can be selected. D-pad snaps between slots. Settings lists scroll
vertically with Up/Down or the mouse wheel, including Language, Keyboard
Bindings and Texture Packs.

Crafting uses horizontal recipe families and vertical variants, icon category
tabs, ingredient previews and inventory panels. Personal crafting has six tabs;
the workbench has seven, including Armour. The player inventory hides the manual
2×2 grid and result slot, keeping equipment, character preview, bag and hotbar.
Releasing a held craft, changing its recipe or leaving the screen cancels repeats.

Help & Options, settings categories, audio/graphics/controller pages, language,
key bindings, skin parts, pause and host options use the console interface.
Superflat layers/presets and all four Customized world sections retain native
generator values. Native anvil naming uses the console keyboard. Enchanting
retains the animated book, rune labels, lapis costs and native enchant packets.
Villager offers use the LCE seven-offer row and required-items panel; stock,
payment and rewards are validated by the world's merchant implementation.

## Controls

| Input | In game | Inventory / crafting / menus |
| --- | --- | --- |
| Left stick | Move | Inventory cursor; otherwise navigate |
| Right stick | Look | Menu pointer; optional inventory cursor |
| D-pad | Camera / hotbar shortcuts | Navigate or snap to slots |
| Cross | Jump | Select / take / craft one |
| Circle | Drop | Back |
| Square | Crafting in Survival; creative picker in Creative | Split / cycle recipe panel; inventory: Split / Place One |
| Triangle | Player inventory | Quick move; Play Game: Join Options; picker: player inventory |
| L2 / R2 | Use / attack | Crafting type: Crafting / Banner / Fireworks / Dyeing; other lists: pages |
| L1 / R1 | Hotbar | Category / tab / settings page |
| L3 | Change view | Crafting: focus inventory; creative picker: search |
| R3 | Toggle ground crouch; hold to descend while flying | — |
| Options | Pause | Back; keyboard: accept text |

Keyboard: **C** opens crafting in Survival or the creative picker in Creative;
**F8** opens settings. In crafting, Left/Right
chooses a family; Up/Down chooses a vertical variant; **Tab** changes category;
**Enter** crafts, **Shift+Enter** crafts all; **F** filters; **I** focuses the bag.
**X** cycles Inventory, Description and Ingredients, as Square does on a pad.
Mouse wheel cycles variants. Clicking a selected recipe crafts it; right-click
crafts all. Inventory mouse controls continue to work normally.

In crafting, **Shift+[ / Shift+]** changes the type group; **[ / ]** changes its
category or special recipe mode. Click the left-side icons for the same action.
Special editors use Left/Right to select an ingredient column and Up/Down to
cycle its items. Triangle adds the selected dye, shape, effect, rocket power or
star where that selector permits it; Square removes the last added ingredient.
Cross crafts, and Shift+Enter crafts all. Hold Cross to repeat after the initial
delay. L1/R1 switches icon subtab; L2/R2 switches type. L3 or I focuses the bag
using slot navigation. In Banner Copy, Triangle opens/closes the pattern view;
Circle also returns from that view. Native 1.11 pattern ingredients still apply.

Signs: select any of the four lines and press Cross to open the same onscreen
keyboard used elsewhere. Options/Done accepts the line and returns to the board.
Done/Options on the board confirms the whole sign. Circle in the keyboard cancels
that line edit; Circle on the board discards the draft. The original LCE board
artwork and 15-character limit are used.

Maps: from Crafting, L2 opens the Maps side tab; L2/R2 also cycle all five crafting
types. L1/R1 selects Zoom Out or Copy Map. Up/Down chooses an owned filled map;
Left/Right chooses a selector. Zoom Out needs a table, a map and eight paper.
Copy Map needs a filled map and at least one blank map; focus Blank Maps and use
Triangle to add more (up to three blanks in personal crafting, eight at a table).
Cross crafts. The map ID/level is shown, and level 4 cannot zoom further.

Trading: Cross trades once; Left/Right and shoulders select offers. The inventory
pane only displays items, and Triangle/L3 cannot switch focus into it. Unaffordable/out-of-stock offers have red holders; missing costs
are red too. The selected book's enchantments and levels appear above the lower
panes. Extra description lines use the available height and scroll if needed.
The controller cursor remains disabled in this screen. Anvil text entry accepts
through Options.

Creative picker: Cross takes one item; Square takes a stack. The picker first
merges into a compatible quick-select stack or uses an empty slot, as in LCE.
When quick select is full, choose the destination manually. Triangle opens the
separate player inventory. L1/R1 changes category; L2/R2, the mouse wheel or the
unused inventory stick scrolls pages. Drag the right scrollbar with the mouse
or hold Cross on it while moving the pointer. L3 or **F** opens search;
Tab/Shift+Tab changes category; Page Up/Page Down changes page.

In Play Game, Left/Right changes between Start Game and Join Game. Create New
World is first on the left, followed by saves. Square or a right-click opens
options for the focused entry; Cross opens its launch/join screen. L2/R2 pages
the lists. Triangle (keyboard J) opens Add Server, Direct Connection and Refresh.
Back and Escape return to the list.

In the on-screen keyboard, use the sticks/D-pad and Cross. Square inserts a
space, Triangle deletes a character, L1 changes case, R1 changes symbol page,
and Options accepts the text. In server forms, focus Name or Address and press
Cross (or Square) to open text entry; L1/R1 switches between those fields.
Changes are retained when the keyboard closes and saved through servers.dat.

## Movement and audio

Double-tap forward to sprint. Legacy Movement filters each left-stick axis
independently. Sprinting ends when forward movement drops below 0.8. Boats
use the filtered axes to steer and accelerate. Turn Legacy Movement off to
use the adjustable radial dead zone for gameplay.

The seven UI events use original reference Ogg files. Main menu music references
Minecraft's installed **Moog City 2** (`music/menu/menu2`) and **Beginning 2**
(`music/menu/menu3`). The menu mix contains only these two tracks. World music
uses Minecraft's normal system. Music and effect volumes are adjustable under
Settings → Audio.

## Crafting and scope

Crafting consumes ingredients directly from inventory and grants the result
through the world's crafting implementation. It does not fill a vanilla grid
with simulated clicks. Normal shaped/shapeless recipes and Forge ore recipes
are supported, including container remainders, output limits and crafting events.

This is a 1.11.2 Java adaptation, not a complete binary port of 4J's game.
Banner, fireworks and dye editors cover Minecraft's available 1.11 recipes;
features absent from 1.11 are skipped when translating newer arrays. Book cloning and crafting-grid item repair do not have dedicated console
editors. Sneak-use a crafting table for the manual fallback. Native anvil
repair and enchanting/trading are available through their console screens.
Split-screen, console account services and haptics are not included.

Single-player accuracy is the priority. If using native crafting on a remote
Forge server, matching mod versions are still required on both ends. Multiplayer
compatibility is not the focus of this release.

## Build and sources

Use Java 8 and the included Gradle 2.14 wrapper:

```
./gradlew setupDecompWorkspace
./gradlew test build
```

ForgeGradle 2.2 uses an obsolete HTTP asset endpoint. If it fails, run
`python3 tools/download_dev_assets.py`, then build with `-x getAssets`.
The installable reobfuscated JAR is in `build/libs/`.

The imported assets are included in source. `REFERENCE-ASSETS.json` records
source paths, revision and hashes. To reproduce the import, check out Legacy4J
revision `80ca31049dd5ea9f7169810f3cadd0aa38114a51` on branch `1.20.1` and run
`python3 tools/import_reference_assets.py /path/to/Legacy-Minecraft`.
`LCE-REFERENCE.json` records the four additional original creative assets.
`tools/import_lce_reference.py` rebuilds the translated creative catalog from the
pinned LCE checkout. `tools/import_lce_interfaces.py` copies 34 more original
PNGs and exports 18 embedded PS4 bitmaps from `skinOrbis.swf` without redrawing
them. `LCE-INTERFACES.json` records the source SWF, bitmap identifiers, canonical
RGBA hashes and exported PNG hashes. The current manifest set records 579 source assets: 327 unchanged copies,
248 bitmap exports, three decoded sound-bank waves and one extracted loading-tip
text file. Other manifest files record derived glyph/font data.
`tools/import_lce_recipe_order.py` translates the C++ registration sequence into
119 output positions in `crafting_lce_order.json`.
`python3 tools/import_lce_audio.py /path/to/MinecraftLCE-7thGen /path/to/vgmstream-cli`
copies/decodes the six LCE cues and writes their sound events. vgmstream r2168
is needed for the three XMA-bank waves. LCE-AUDIO.json records exact extraction
metadata. The obsolete audio synthesizer is disabled; its old optional
composition is unused.

See `TESTING.md` for checks and physical-hardware limitations, and
`THIRD-PARTY-NOTICES.md` for asset/library credits. Screenshots are from the real
Minecraft client. The development controller fixture is not included in the mod JAR.
