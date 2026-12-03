# Third-party notices

Version 1.14.0 bundles a Minecraft 1.11.2 resource-format conversion of the
original Plastic Texture Pack from Nejirus/mcps4155 revision
`95264b474a87a9eff55b2e0674a07c307a95f4d2`. Original Mojang/4J artwork retains
its upstream rights. `assets/legacyconsole/plastic_pack.json` records source
archive hashes, native atlas registrations, bitmap exports and output hashes.
`docs/PS4-155-PLASTIC.md` documents the compatibility adapters and omissions.
The pack contains compatible artwork and UI only, not the original executable,
complete media archives, unsupported newer blocks, parrots or colored beds.

Version 1.10.1 adds the original mcps4155 shared chest scene used by Shulker
boxes and statically recovered recipe, family and creative ordering data from
the same pinned executable. The new common furnace screen uses the already
audited mcps4 assets and translation. No executable or media archive is bundled.

Version 1.10.0 backports the original mcps4 FUI scene/sprite exports and the
Java translations audited in JavaLCE Release 1.0.16 (commit
`a122d5d0a9014db8739b7e6fd080847d217dc936`). The separate old trading scene and
its namespaced sprites come from `Nejirus/mcps4155` revision
`95264b474a87a9eff55b2e0674a07c307a95f4d2`. PS4-MENUS-REFERENCE.json and the
resource manifests record the input hashes, source routines and image channel
conversion. Original game artwork and strings retain their upstream rights;
no original game executable or full media archive is bundled. The uploaded
OptiFine G5 binary is a private test dependency, not a redistributed download.

Version 1.9.6 reuses the original LCE keyboard face images and adds the two
unchanged LayoutButton_Outline SD/HD bitmaps. LCE-WORLD-CUSTOMIZE.json records
these and the LaunchMoreOptionsMenu scene/code evidence. The flat customizer
translates Legacy4J LegacyFlatWorldScreen, FlatWorldLayerSelector and native
preset integration to Minecraft 1.11.2. Existing upstream notices/licenses apply.
The LCE revision has no layer customizer; no unavailable C++ implementation is
claimed. Hardcore/permanent difficulty locks are the user-requested Java rules.

Version 1.9.5 adds six unchanged menu/list selection bitmaps from the original
SD/HD skinGraphics files. LCE-MENU-BUTTONS.json records pixel hashes, source
movie timelines, colors and the translated FJ_MenuButton/FJ_Base behavior.
The existing source Mojangles7 atlas is reused; upstream rights remain.

Version 1.9.4 records original white field colors and the complete presented-
frame input-gate path in LCE-INPUT-DISPLAY.json. Its display shader translates
the Orbis Renderer::UpdateGamma transfer already used by LCE Look, with new
Java/OpenGL glue. Source input/render libraries are hashed as evidence and are
not included. Existing artwork and its attribution remain unchanged.

Version 1.9.3 reuses the original LCE panel and ListButton_Norm images.
Java omits the console storage-quota footer and repeats the original top
inset below the panels. Original full and fitted geometry are recorded in
LCE-PLAY-LAYOUT.json. No new artwork is introduced or existing image changed.

Version 1.9.2 restores the original unnamed FJ_Panel9Grid layer from LCE’s
LoadOrJoinMenu720/1080 scenes, reusing the previously extracted SD/HD vector
panel images and their source scaling grids. No additional artwork is added.
The complete scene placement is recorded in LCE-PLAY-LAYOUT.json.

Version 1.9.1 adds six original LCE SD/HD Play Game list and arrow bitmaps.
`LCE-PLAY-LAYOUT.json` records their source and decoded-pixel hashes, original
LoadOrJoinMenu and checkbox scene measurements, and translated C++/ActionScript
list/navigation/fade references from the same pinned LCE revision below.
These retain their upstream rights. Existing blue highlight art is unchanged.

Version 1.9.0 adds original LCE SD/HD checkboxes, ticks, sliders, text fields,
horizontal pack-list borders/arrows, vector panels, More Options tabs and default
comparison artwork. `LCE-WIDGETS-ACTIONS.json` records all 43 source images,
original strings, scene measurements and translated C++/ActionScript references
at revision `acff48c2c7e18406fd6000b56945746ca9a6eb69` of
https://github.com/chrisGrando/MinecraftLCE-7thGen . These retain their upstream
rights. Installed Java pack icons are loaded from the user's packs at runtime
and are not replaced with console DLC assets.

Original Java glue and the unused legacy `quiet_horizon.ogg` composition are
under MIT, except the adapted shield controller and associated shield hooks
described below. Imported source and assets retain their upstream rights.
Console interface textures, retained alternate glyphs, menu panorama and
other retained interface artwork are imported from **Legacy4J 1.20.1** by Wilyicaro
(Icaro K. Bomfim) and contributors, at revision
`80ca31049dd5ea9f7169810f3cadd0aa38114a51`.

That branch is distributed under the MIT license (copyright 2023–2024
Icaro K. Bomfim). Its license is preserved in `licenses/Legacy4J-MIT.txt`
and `META-INF/licenses/Legacy4J-MIT.txt` in the JAR. See
https://github.com/Wilyicaro/Legacy-Minecraft/tree/1.20.1 .
`REFERENCE-ASSETS.json` records each imported path and SHA-256. Imported
Legacy4J sound recordings were removed in 1.8.0. The UI layout follows that branch and
Console Edition behavior, with new rendering and input glue for Forge 1.11.2.
Credit also belongs to the upstream asset contributors, including the
PlayStation component artwork contributors credited by Legacy4J.

This JAR also includes:

* Jamepad 2.30.0.0 (Java bindings and native libraries), Apache License 2.0.
  William Hartman and the libGDX Jamepad contributors.
  https://github.com/libgdx/Jamepad
  Published source: https://repo.maven.apache.org/maven2/com/badlogicgames/jamepad/jamepad/2.30.0.0/jamepad-2.30.0.0-sources.jar
* libGDX gdx-jnigen-loader 2.2.0, Apache License 2.0, libGDX contributors.
  https://github.com/libgdx/gdx-jnigen
* SDL2 2.30.0, linked into the Jamepad native libraries, zlib license.
  Copyright Sam Lantinga and SDL contributors. https://libsdl.org/
* SDL_GameControllerDB mapping database, zlib license, SDL community contributors.
  https://github.com/gabomdq/SDL_GameControllerDB

Copies of these licenses are in `licenses/` in the source package and
`META-INF/licenses/` in the built JAR. Gradle's wrapper and ForgeGradle have
their own upstream licenses. Minecraft and Forge dependencies are obtained
from their original repositories and are not bundled into this mod.

MinecraftLCE-7thGen, revision `acff48c2c7e18406fd6000b56945746ca9a6eb69`:
https://github.com/chrisGrando/MinecraftLCE-7thGen . Original Minecraft Console
Edition code and artwork belong to their respective Mojang/4J rights holders.
Version 1.4 translates its creative catalog, tab/page logic, quick-select and
recipe registration behavior, and adapts its container interfaces and chat
fading. Four original creative panel/tab files plus 34 other interface PNGs
are included unchanged. Eighteen PS4 glyph bitmaps are exported losslessly
from the original Orbis skin SWF. `LCE-REFERENCE.json` and `LCE-INTERFACES.json`
record paths and hashes, including source SWF and decoded bitmap hashes.
`LCE-PORT.md` describes the adaptations and distinguishes the user's stricter
world-lock rule from actual LCE's achievements warning.
The earlier current-main Legacy4J reference was superseded by the requested
1.20.1 branch.

The music references C418's original game tracks, already installed by Minecraft
1.11.2. Those recordings and the Minecraft logo are loaded from the game and
are not bundled here. This is an independent Forge 1.11.2 adaptation, not an
official Mojang, 4J Studios, Sony or Legacy4J release.

OptiFine by sp614x is an optional, separately installed runtime dependency.
The integration was checked against the user-supplied 1.11.2 HD U G5 JAR.
Its settings and shader logic run from that installed JAR; no OptiFine bytecode,
assets or JAR is included in this mod or its source archive.

Version 1.6.7 additionally uses the two original Common/Media/Graphics LCE panorama PNGs, copied without modification. Active sleep/death code and skin-movie layout references are recorded in SCENES-REFERENCE.json at the same pinned revision.

Version 1.6.10 additionally exports ten original brewing runtime bitmaps from
`skinGraphicsInGame.swf` and the two original brewing background symbols from
the 720/480 scene movies. Source/export hashes, slot-list and progress-mask
behavior, and the translated LCE alternate-font/book rendering are documented
in `BREWING-REFERENCE.json` and `LCE-PORT.md`. No replacement artwork was drawn.

Version 1.6.11 uses the pinned Legacy4J brewing screen/menu and icon-holder
code as its brewing layout reference. Its original brewing progress and bubble
PNG files are copied unchanged alongside the existing composite, coil, fuel
icon and fuel-bar artwork. `REFERENCE-ASSETS.json` records their hashes.

## LCE startup and boat references (1.6.13)

Original ESRB, Mojang and 4J introduction artwork, the plain Minecraft title
atlas, three lossless loading-panel/bar bitmap exports and eight gameplay tips
come from MinecraftLCE-7thGen revision
`acff48c2c7e18406fd6000b56945746ca9a6eb69`.
`STARTUP-BOAT-REFERENCE.json` records original paths, hashes, bitmap IDs and
text keys. Introduction timings and loading geometry follow its SWF scene
code and C++ UI scenes; boat control/prompt behavior follows Input.cpp,
Minecraft.cpp and Boat.cpp, adapted to native Java boats.
These assets and translated upstream portions retain their upstream rights
and credits to Mojang, 4J Studios and the original contributors. They are not
relicensed by this project's MIT license. No OptiFine binary is bundled.

## Legacy4J shield controls (1.6.15)

Shield control logic is adapted from `LegacyShieldControls`, `MinecraftMixin`
and `LegacyItemUtil` in Legacy4J revision
`f49505dab97480f687025f8a54208d2caa3ff86c`, with its current license preserved
in `licenses/Legacy4J-controls-LICENSE.txt` and the JAR's META-INF/licenses.
The adapted ConsoleShield and associated shield hook portions retain the
upstream LGPL-3.0 license and copyright (C) 2026 Icaro K. Bomfim.
Original authors and contributors retain their rights; the exact code paths
and SHA-256 values are recorded in `CONTROLS-REFERENCE.json`.
Held-hotbar repeat and slot behavior follow the pinned LCE Orbis/PS3/Windows
initialization, Minecraft.cpp and Inventory.cpp recorded in the same manifest.


## Display/HUD and additional controller artwork (1.7.0)

`LCE-DISPLAY-CONTROLLERS.json` records 121 additional original images from the
same pinned LCE repository: 31 HUD PNGs, 18 Xbox 360 PNGs, and 18 glyphs each
losslessly decoded from PS3 and Durango platform SWFs, plus 18 each from the
HD Orbis and HD Durango skins for 1080p and higher. Existing SD Orbis/PS4
exports are unchanged. HUD state/layout and safe-zone behavior follow
`UIScene_HUD.cpp`, HUD720/HUD1080 and their Hud ActionScript; menu key repeat
follows `UIController.cpp/.h`. Java engine integration and later-feature
fallbacks are documented in README.md. No replacement artwork was drawn.

The SDL GameControllerDB by Gabriel Jacobo and contributors is included at
revision `c0f11d40b91f57853ce9714c703e119d8243f91c` under the zlib license,
preserved in `licenses/SDL-GameControllerDB.txt` and the packaged licenses.
https://github.com/mdqinc/SDL_GameControllerDB

## LCE tooltip symbols and layout (1.7.1)

143 original embedded bitmaps are exported losslessly from the pinned Orbis,
PS3, Durango and Windows Xbox skins. Normal FJ_Tooltips frames retain the
original display-list dimensions, layering and padding. UIComponent_Tooltips,
UIScene, FJ_ToolTip/ToolTips and IUIScene_CraftingMenu supply spacing, safe zones
and paired bumper layout. LCE-GLYPHS.json records paths, hashes and adaptations.
Original Mojang/4J artwork rights are unchanged. Java supplies label rasterization.

## LCE prompt bitmap font and descriptions (1.7.2)

The unchanged Mojangles7 TitleUpdate atlas is copied from MinecraftLCE-7thGen
revision `acff48c2c7e18406fd6000b56945746ca9a6eb69`. Its codepoint/cell
metrics and alpha-mask/advance behavior are translated from `UIBitmapFont`
and `UIFontData`, as installed by `UIController::SetupFont`. Original item
use-description bindings and text come from `Tile.cpp`, `Item.cpp` and
`Common/Media/strings.resx`. Crafting panel prompts/cycling follow
`IUIScene_CraftingMenu.cpp`. `LCE-PROMPT-TEXT.json` records exact source,
asset and generated-data hashes. Original ownership and notices remain;
private use does not change upstream licensing.

Version 1.8.0 removes all seven Legacy4J UI recordings. The replacement six
cues originate in the pinned LCE Common/Media/Sound WAVs and MenuSounds.xwb
bank. Original WAVs are copied where available; the other three are decoded
with vgmstream r2168 and trimmed to XAP source frame counts, with XAP sample
rates. Original cue gain/pitch metadata is translated from MenuSounds.xap.
The WAV payloads use .ogg resource names only for Minecraft 1.11's resource
lookup; the runtime detects RIFF and reads PCM, avoiding another lossy encode.
The vgmstream executable is a development tool and is not bundled. Its source
is at https://github.com/vgmstream/vgmstream/tree/r2168 .

The original Common/Media/splashes.txt is copied unchanged. Animated-player,
minecart action, music scheduling and splash behavior are adapted from LCE
C++ as recorded in LCE-GAMEPLAY-PRESENTATION.json. Minecraft's installed music
files and player renderer are used without bundling game code or recordings.

Version 1.8.1 replaces only the focus cue with the active PS4 soundbank event
Minecraft/UI/focus, extracted from PS4_GAME/Sound/Minecraft.msscmp at the same
pinned LCE revision. Its embedded BCF1/Bink recording is decoded once to PCM16
with vgmstream r2168, retaining native rate/count and event pitch bounds.
LCE-AUDIO.json records the whole-bank, embedded-stream and PCM hashes. No Bink
runtime or source bank is bundled. The original 4J intro PNG remains unchanged;
the hold-until-ready presentation is the user's requested adaptation.

The 1.8.2 navigation stop ramp is adapted from DEFAULT_DLRS=32 and
SAMPLE.fade_to_stop in the same pinned repository’s
Minecraft.Client/Orbis/Miles/include/mss.h; its hash is in LCE-AUDIO.json.
The original sound asset remains unchanged.

Version 1.11.0 additionally uses mcps4155's original day/night panorama JPEGs
and FUI timeline positions. The images are copied byte for byte. The PS4 map
marker atlases and host/player behavior are backported from the audited 1.17.1
build. Source revisions, hashes and target adapters are recorded in
PS4-FEATURES-1110-REFERENCE.json.

### PS4 1.55 DLC music and UI corrections (1.15.3)

LittleBigPlanet, Festive and Halloween 2015 original music comes from
`Nejirus/mcps4155` revision `95264b474a87a9eff55b2e0674a07c307a95f4d2`.
Original cue names/credits remain in the native catalogs. Sources, hashes and
Java playback adaptations are recorded in `PS4-155-PACK-AUDIO.json` and
`docs/PS4-155-TEXTURE-PACKS.md`. Vorbis conversion uses vgmstream r2168 and
FFmpeg libvorbis; Meanies Theme is downmixed to stereo for Minecraft/OpenAL.
