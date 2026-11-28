## 1.9.6: keyboard, launch options, immutable world difficulty and flat editor

FJ_KeyboardButtons uses TextInputBG / TextInputBGBorder and LayoutButton_Outline;
wide menu bevels are not key artwork. The existing keyboard layout and entry
callbacks remain. LCE-WORLD-CUSTOMIZE.json records source images and classes.
LaunchMoreOptionsMenuExtended explicitly centers its tab labels and saves focus
for each tab. Its source positions/pitch are retained; omitted online/PVP/trust
controls collapse before Fire Spreads and Host Privileges. The Java World Type
button has normal 20-unit height. Superflat has a single toggle; its customizer
occupies the world-type control while selected, avoiding duplicate selection.

Hardcore is a requested Java extension, absent from this old console revision.
It is the fifth difficulty stop and sets native Hardcore/Survival/Hard, disables
privileges and preserves native spectator behavior after death. Immutable
WorldPolicy version 2 stores original mode, privileges, Hardcore, difficulty and
fire rule. Locked Survival and Hardcore enforce these on load and server ticks;
privileged commands and LAN cheats remain denied. Existing version 1 policies
preserve original mode/privileges while capturing the current difficulty/fire
rule once. Creation captures the selected values before world-load events, so
initial defaults cannot overwrite them. Dedicated-server authority is unchanged.

The supplied LCE source has no flat-layer editor. Legacy4J 1.20.1 provides the
ported editor: Layers/Biomes/Properties, reversed visual/native order, layer
edit/add/delete/move, preset selection, biome/features, and block/height selector.
The 1.11 port uses native FlatGeneratorInfo/FlatLayerInfo metadata and 256-block
height, native biome registry and supported generation features. It retains at
least one layer because Java treats an empty preset as invalid. The root editor
applies on Back, matching Legacy4J; child selectors apply only on OK. Original
LCE panels/slot/checkbox/slider art and existing tab assets are reused. Viewports
shorten lists when needed. No new images are drawn or invented.

## 1.9.5: original menu-button rendering

`LCE-MENU-BUTTONS.json` records six unchanged SD/HD normal/selected menu and
selected list bitmaps, decoded-pixel hashes, all FJ_Button frames and original
label RGBA. Original source modes are RGB 111/111/111 for the gray face and
126/136/191 for the blue face. The source scales the whole bitmap; the port no
longer inserts Legacy4J nine-slice caps or multiplies these pixels by 0.67.

FJ_MenuButton::Init centers its label; FJ_Base removes parent text scaling.
UIController installs Mojangles7's bitmap font rather than SWF fallback curves.
The port uses the existing unchanged atlas and CFontData advances. It centers
visible label ink on a common capital baseline; this placement is an explicit
Java adaptation. The original black zero-blur shadow has distance one at angle
0.785385. White, yellow, disabled gray 204 and pale-yellow inactive selection
come from the original SD/HD DefineEditText values. Disabled faces are unchanged.

FJ_Button's first-focus timeline uses fifteen original alpha samples; press
shows the normal face/white label for eleven 30 Hz frames, then selection.
Button callbacks, hit boxes, scrolling and standard 225×20 dimensions remain.
Native Java-only narrow controls scale the same original artwork to fit their
existing layouts. The optional source yellow Outline is off by default and is
not added. Existing menu Gamma remains a separate final display transfer.

## 1.9.4: original field colors, presented-frame gating and display gamma

`LCE-INPUT-DISPLAY.json` records DefineEditText white RGBA in the SD/HD normal
and small FJ_TextInput symbols, plus the complete input/display source chain.
The existing original field images are reused by world fields, server editors
and the controller keyboard. Native server-name/address storage is unchanged.

UIController::SetMenuDisplayed marks a pending close with countdown ten.
CheckMenuDisplayed decrements it, then clears the input flag on the next call.
Windows64_Minecraft and Orbis_Minecraft invoke this after RenderManager.Present,
not in the 20-Hz game tick. The supplied Orbis input library confirms that
GetJoypadStick_LX/LY zero their result when the per-pad menu flag is set;
GetValue also gates game actions, preserving menu actions. The port now advances
on RenderTick.END and cancels the pending close when another GUI opens. The
previous release's held-confirm latch remains to prevent accidental jumping.
The source library is inspected, hashed and not bundled in the mod.

Orbis Renderer::UpdateGamma changes video-output transfer for the entire frame.
OptiFine normally finishes its shader pass before the later HUD and menu draws.
LCE Look 1.1.3 declares an explicit displayGamma bridge capability. When the
small GLSL 1.20 post program can compile, a narrow G5 ShaderMacros hook exposes
MC_LEGACY_CONSOLE_DISPLAY_GAMMA. The pack then delegates its final gamma curve;
the mod copies the completed frame and applies the identical packed setting /
reciprocal exponent after all rendering. OptiFine owns the one live Gamma value
and persistence. No hardware gamma ramp or desktop display setting is changed.
The bridge preserves GL state and resizes its texture with the window. Missing
OptiFine, Shaders OFF, unrelated packs and older packs do not enable this path;
standalone LCE Look retains its original world final curve.

## 1.9.3: symmetric frame insets and untinted source rows

The HD LoadOrJoinMenu scene contains SaveSizeBar at y=878 source pixels;
UIScene_LoadOrJoinMenu initializes the quota indicator only for _XBOX_ONE and
__ORBIS__. The Java port has no platform storage quota indicator. Its frame
now omits that empty reserved footer and repeats the source 12-logical-pixel
top inset beneath the two recesses, at both SD and HD scales. Recesses, rows,
titles and original scaling caps are not moved or redrawn. The original full
scene geometry remains recorded alongside background_without_storage_footer
in LCE-PLAY-LAYOUT.json and the extracted layout resource.

FJ_ListButtonIconLeft_Normal's Active_Unselected frame places ListButton_Norm
without a color transform. Its original shaded pixels now draw unmodulated;
previously the generic 67% brightness multiplier dimmed them a second time.
The user's existing blue selection and the fixed brightness of other menus
remain unchanged. All 628 previously verified reference assets are reused.

## 1.9.2: restore the unnamed Play Game backing layer

The root of `LoadOrJoinMenu720/1080.swf` starts with an unnamed depth-one
`FJ_Panel9Grid`. The previous importer retained only named display objects,
which discarded this visible raised outer frame. It now retains all root
placements, including this layer. Dimensions are derived from its original
scene matrix and the source vector bounds: 96×96 in SD, 159×159 in HD.
The existing extracted `panel.png` and its source scaling caps are reused;
no artwork changes or replacement images are introduced.

The opaque frame draws before the two `FJ_PanelRecessFade` children. Their
original alpha animation therefore blends against the source gray backing,
matching the original layer composition. Source list positions, row artwork,
blue highlights, checkbox spacing and controller behavior are unchanged.
`LCE-PLAY-LAYOUT.json` records the complete root and updated layout-data hash.

## 1.9.1: source checkbox density and two-panel Play Game

`LCE-PLAY-LAYOUT.json` records six original SD/HD list/arrow bitmaps, their source
SWF hashes and decoded RGBA hashes, original scene matrices, resource strings,
checkbox scene placements and pinned C++/ActionScript references.
`tools/import_lce_play_layout.py` reads the lossless SWF bitmap payloads and
scene tags directly; no replacement images are drawn.

`SettingsOptionsMenu720/1080` has successive checkbox positions separated by
30/45 physical pixels, yielding a 15-pixel pitch on the console logical canvas.
`SettingsUIMenu720/1080` uses 36/54 pixels, yielding 18. Checkbox controls now
occupy 12 logical pixels; the shared variable-height viewport keeps selection
and hit areas aligned without changing the existing 225×20 normal buttons.
OptiFine retains its native callbacks and multi-choice option presentation.

`UIScene_LoadOrJoinMenu::AddDefaultButtons` inserts Create New World before
saved worlds. `LoadOrJoinMenu720/1080` positions the Start Game and Join Game
panels and lists. `FJ_ButtonList` supplies five visible 30-pixel rows, zero row
gap, bounded ends and page-to-visible-edge then page-by-five behavior. Left/right
changes list while retaining each child list's selected entry. `FJ_PanelRecessFade`
supplies the original 20-frame, 30-Hz active/inactive panel transitions. Existing
recess panel pixels are reused; original normal row and arrow pixels are added.
The requested existing blue highlight is retained byte-for-byte.

Java's native save list, thumbnails, servers.dat, LAN discovery, server icons and
connection screens replace platform save/online services. A controller-accessible
Join Options menu contains Java Add Server/Direct Connection/Refresh actions;
it does not invent console friends, invitations or platform-only matchmaking.
Create New World has no invented icon, matching the source empty texture name.
Rows use one centered name line as in the source, with native Java font rendering.
The full Iggy runtime, console fonts and save/storage services are not ported.

## 1.9.0: contextual prompts, HUD sizes and original world widgets

`LCE-WIDGETS-ACTIONS.json` records 43 images extracted from the original SD/HD
skins and world scenes, 130 original resource strings, source scene placement
data and the pinned C++/ActionScript sources. `tools/import_lce_widgets.py`
extracts the original bitmap pixels and exports vector panel shapes with
JPEXS 26.4.0. No replacement artwork is drawn. Panel caps retain the source
DefineScalingGrid measurements. Texture-region drawing fills each destination
slice independently, retaining all borders and the flat panel center.

`Minecraft.cpp` chooses held-item prompts before overriding them with target
block/entity interactions. `LceActionPrompts` translates that decision tree
using read-only Java predicates, since Java 1.11.2 has no test-only `useItem`
overload. Chest/ender-chest labels are Open; workstations are Use; fishing uses
Use for both casting and retrieval. Shulker boxes, shields and other later Java
items use the matching original action label. The existing editable-sign
feature also displays Use. Native adventure/breakability/cooldown restrictions
are retained where Java exposes them.

The 1.9.0 port interpreted `UIController::SetMenuDisplayed` /
`CheckMenuDisplayed` as a ten-game-tick gate. Version 1.9.4 corrects this to
presented frames after checking the complete platform-loop/input-library path. The existing held
confirm/use latches prevent sign Done, wake and resume from leaking a button
into gameplay. `IUIScene_AbstractContainerMenu` maps its X action to right
click; the player inventory now delegates Square to that same native half-stack
pickup / one-item placement transaction instead of opening crafting.

`UIScene_SettingsUIMenu` stores three HUD sizes (0..2), shown as 1..3. The port
uses the source HUD720/HUD1080 Small/Normal/Large timeline roots, scale factors
and five-percent bottom safe zone, including the source crosshair sizes.
Native Java's 1.9 combat cooldown indicator is retained below the crosshair.
Unsupported HUD resolutions/debug rendering keep the existing Java fallback.

The fully-open `CreateWorldMenu1080` and `LoadMenu1080` positions are converted
to the existing 640x360 canvas, which also provides consistent 720p/1440p/4K
placement. The sidebar is initialized open on first draw, as requested; the
original opening animation is not replayed. `FJ_TexturePackList` supplies the
fixed horizontal slots, scrolling window, preview focus and confirm-to-apply
behavior. Entries and icons come from the actual Java resource-pack repository,
including Minecraft's own default icon, rather than the console DLC catalog.
Custom packs show their own metadata; the original default comparison artwork
is used only for Default. Native resource reload and incompatible-format
confirmation remain intact.

`LaunchMoreOptionsMenu1080` supplies the World/Game tabs, seed placement and
original checkbox/text-input art. Java's World Type replaces console finite
World Size in its source position, preserving native Flat/Customized editors.
Fire Spreads writes the native doFireTick rule when the world starts; Host
Privileges uses Java allowCommands. Platform-only trust, online and DLC systems
are not invented. Existing strict Survival-origin locks remain enforced.
Minecraft's native font supplies editable text; the complete console Iggy
engine and console-specific save/online services are not ported.

## 1.8.4: scene-owned inventory pointer and native focus transitions

LCE `Minecraft.Client/Minecraft.cpp` removes Java's screen-change mouse
release/grab path. `Common/UI/UIScene_AbstractContainerMenu.cpp` initializes
and positions its own container pointer; it is not a global pause-menu widget.
The Java port now retires pointer mode synchronously in GuiOpenEvent and draws
only for the initialized current container. It retains vanilla mouse capture
for keyboard/mouse compatibility, while recording the current/center warp
coordinates before that capture changes. Synthetic recenter events therefore
do not count as choosing the mouse. Real mouse input still takes over normally.
No replacement cursor image, menu geometry or extra input delay is introduced.

## 1.8.3: early startup music and world pause

The user requested music during the rating card. Forge progress callbacks and
its intro-completion wait start the existing Console Audio stream once the
normal game sound engine is ready. No second mixer or substitute recording is
used. Startup sound-definition refreshes retain an owned queued/playing stream;
normal reloads afterward still reset the sound engine. The main-thread fallback
allows initialization during the rating card, then renders any remaining intro
frames at finish. Original logo artwork, stage timings and final 4J hold remain.

`Minecraft.cpp` calls `soundEngine->tick` outside its paused-world branch and
explicitly retains streaming music when changing levels. The Java adapter now
filters only its currently owned music instance from SoundManager.pauseAllSounds,
using the existing isSoundPlaying condition as the hook. All other native pause
and resume bookkeeping remains in place. Stopped world channels are removed
from the paused list on level exit, matching Forge's stop-all cleanup.

Java suspends SoundManager.updateAllSounds with a paused world. Console Audio
therefore reads its own stream's native status and updates only that stream's
volume during pause, keeping completion/next-track behavior live without ticking
world effects. Resource reload, shutdown, category controls and other mods'
sounds retain their native paths. This is a Java lifecycle adaptation of the
cited LCE behavior; it does not replace the whole sound engine.

## 1.8.2: focus end ramp

`Minecraft.Client/Orbis/Miles/include/mss.h` declares `DEFAULT_DLRS=32` for
level ramps and `SAMPLE.fade_to_stop` as the sample count for a stop fade,
fixed to the volume-ramp count. Its sample structure also has pop-fade state.
The Java playback adapter now tapers only the last 32 frames of the decoded
PS4 focus PCM, reaching zero before OpenAL stops the source. All earlier
frames and the original packaged WAV are unchanged. Streaming tracks the
absolute frame position so an internal read boundary does not apply a ramp.
This is an adaptation of those declarations; the full Miles mixer source
is not present and identical console mixing is not asserted.

# Active focus cue and silent initialization — version 1.8.1

The PS4 Common SoundEngine loads Minecraft.msscmp and starts the named
Minecraft/UI/focus event. The old MenuSounds.xap Xbox Scroll1 cue has different
wave/pitch settings and is superseded for focus. tools/lce_miles.py reads the
v8 bank's named event/wave tables, extracts the exact BCF1 bytes, and validates
the embedded sample count, channels and file size. vgmstream r2168 decodes the
Bink stream once to PCM16; no resampling, normalization or trimming is applied.

The active PS4 focus preset has gain bounds 1.0/1.0 and pitch-factor bounds
0.943874/1.059463. Common/Audio/SoundEngine.cpp playUI sets bUseSoundsPitchVal,
so these are the relevant settings, rather than the old Xbox +531-cent base.
The remaining five UI recordings/settings are retained from 1.8.0. Centered
playback still prevents OpenAL positional panning.

UIScene::_handleInitFocus calls handleFocusChange without PlayUISFX; only
_handleFocusChange plays eSFX_Focus. The Java port keeps initialization silent,
plays navigation feedback at actual controller/keyboard changes, and observes
mouse-driven button IDs across draws. New button objects with the same ID do
not count as new selections. Drawing ConsoleButton has no audio side effect.

The user's latest startup preference overrides FullScreenProgress after the
intro. StartupSequence still reports timeline completion for the fallback loop,
but its rendered logo remains 4J. The final logo fades in and stays opaque;
Enter/Space selects that same hold. Forge's normal finish and GL/cursor handoff
release the screen. All logo assets and their placement are unchanged.

## Previous 1.8.0 source comparison

# LCE sounds and gameplay presentation — version 1.8.0

`LCE-AUDIO.json` records all six original UI waves. Press is wood click,
Focus is Scroll1, Craft is pop, CraftFail is btn_Back, Back is Back3, and Scroll
is Scroll3. MenuSounds.xap supplies -16.7/-3.2/-12 dB cue levels and Focus's
531-cent pitch with ±100-cent variation. Inventory and pause/crafting opening
use Press; completed crafts use Craft, including held single-craft repeats.
The old Legacy4J files are absent from the live resource set. The live asset
manifest retains their hashes only in retired_sound_files for historical credit.

Three missing uncompressed WAVs are decoded from LCE's XMA bank. XAP specifies
their original sample rates and PCM frame counts; only bank padding is removed.
This extraction is a decode of compressed source recordings, not a claim of
recovering the original pre-compression PCM. Playback downmixes stereo to mono
and duplicates the result into both OpenAL channels to prevent camera panning.

`Gui.cpp` supplies the animated-character fullscreen coordinates, 12-unit
model scale, body-relative orientation, fixed -40/10 look and 30/5 render-frame
linger timers. Java renders its own player, equipment, skins and cape layers;
world shadow/fire/debug overlays are skipped. The optional coordinate display
moves beside the model. No split-screen layout is introduced.

`Minecraft.cpp` supplies Ride/Exit/Open/Use/Hit and Mine tooltips. Use must be
released after boarding before it can exit. Native Java sneak packets perform
the actual dismount, but controller R3/cross do not invoke them while aboard.
Java 1.11 minecart physics and native server movement packets remain in use;
this does not reproduce the complete old C++ cart simulation. Console chest
and hopper interfaces reuse their native containers and slots.

Common/Audio/SoundEngine.cpp has a shared 22-track overworld range in menus,
Survival and Creative on PS3/PS4, rather than Java's gamemode-specific pools.
GetRandomishTrack's heard flags and finite retries are translated directly.
The initial delay is zero; track completion sets random.nextInt(20*60*3).
Although the old source comment calls this three minutes, Orbis_Minecraft.cpp
and PS3_Minecraft.cpp invoke playMusicTick once in the platform render loop,
not Minecraft's 20 Hz world tick. At the console's 60 Hz target, 3599 updates
are about 59.98 seconds. LceAudioClock preserves that cadence independently of
PC refresh rate/FPS and catches up elapsed audio updates on a slow renderer;
this clock conversion is the Java adaptation, rather than using the stale
comment as the effective timing specification.
The overworld order is calm1..3, hal1..4, nuance1..2, creative1..6, menu1..4,
piano1..3. Nether1..4 has its own range; the stock End selects the dragon-alive
track. The corresponding installed Java audio files are referenced, without
redistributing Bink music or importing Legacy4J's different 20–60-second timer.
Minecraft.loadWorld's stop-all call is adapted to stop world effects and queued
sounds while preserving the current console music stream, matching LCE setLevel.
Resource reload and application shutdown keep their normal sound cleanup.

UIScene_MainMenu reads the original splashes.txt, skips index 4, and overrides
indexes 0..3 on the four source holiday dates. Splash custom region is at
(612,126), size 500×50 in MainMenu720; MainMenu1080 scales it by 1.5. Translation
to the region's bottom center, -17° rotation, 100/(textWidth+32) sizing and the
one-second 1.8–1.7 pulse are retained. Java's logo remains as requested.

The five Legacy4J creative firework presets are supported by converting [I;…]
arrays to 1.11's native [ … ] syntax. Their original NBT remains otherwise
unchanged. Ominous banner is filtered because it postdates 1.11.2. Existing
creative tab artwork, ordering and geometry are preserved.

## Previous source comparisons

# OptiFine slider integration correction — version 1.7.3

The console controls continue to call Minecraft/OptiFine's native setters.
`NativeOptionStep` advances beyond a 5% normalized nudge only when the option's
own denormalizer snaps it back to the current value. This fixes the integer
0..4 mipmap-level and G5 0..3 mipmap-type domains while retaining continuous
5% steps. G5 AA values are 0/2/4/6/8/12/16 and AF values 1/2/4/8/16, as in
its native setters; native shader incompatibility checks still run.

Mouse callbacks compare effective native values and original shader option
strings before invoking reload handlers. The shared slider also tracks the
last requested pointer position and the physical left-button state, so a
release consumed during a resource reload cannot leave it dragging. These
are Java/OptiFine integration fixes, not new console lighting equations.
The supplied HD U G5 JAR remains separately installed and is not redistributed.
Its SHA-256 is `d6c2d406d3397b92c34d41424597fd51e1fa58e03ccd8e9302607d3c24b98afe`.

## Previous 1.7.2 source comparison

# LCE prompt text and crafting controls — version 1.7.2

`UIController::SetupFont` substitutes `UIBitmapFont` at runtime for the English
and western-language SWF font. Using the embedded outline font or Java's glyph
origins misses that replacement. `tools/import_lce_prompt_text.py` copies the
unchanged TitleUpdate Mojangles7 PNG and translates `UIFontData.cpp`: 23×20
cells, 8×13 bitmap pixels, first duplicate-codepoint binding, advances from the
rightmost opaque pixel plus one, and five-pixel whitespace. `LceFontTexture`
uploads the original alpha as a white mask, as the C++ does. The original PNG
is retained unchanged; no substitute artwork or descriptions are drawn.

At normal tooltip font sizes 20/30, the source renderer selects bitmap scales
2/3 at 720p/1080p. Both are one atlas pixel per automatic GUI unit. The original
leading one-pixel letter bearing now appears after the existing two-source-pixel
TextField inset. Labels center by actual string ink bounds within each original
glyph frame. Existing text colors and Java-style shadows remain adaptations;
this does not implement the complete Flash/Iggy filter and font renderer. Body
text outside prompts/How to Play retains the native Java renderer.

`IUIScene_CraftingMenu::UpdateTooltips` and `handleKeyDown` supply Create only
when craftable, Exit, Square/X's three view labels, hidden Triangle/Y, and
paired LB/RB Change Group. Both personal and table interfaces use these
prompts and bindings. Square cycles the actual right-hand panel, with source
use-description IDs and resx text, and grouped ingredient counts. Inventory
slot rendering and hit tests are disabled outside the inventory panel. Java
recipes without an original use-description stay blank, following the source
release fallback. Optional Java keyboard/mouse bulk crafting and keyboard
filtering remain; held Create still repeats single crafts. The explicit L3
inventory interaction mode remains a Java extension with its own slot actions.

`LCE-PROMPT-TEXT.json` records the original atlas and all source/data hashes.
The 143 glyph exports and glyph geometry from 1.7.1 remain unchanged.

## Previous 1.7.1 glyph layout port

# LCE glyph layout port — version 1.7.1

`LCE-GLYPHS.json` pins the same LCE revision as the existing interfaces.
`tools/import_lce_glyphs.py` parses the normal `FJ_Tooltips` timeline states,
resolves nested display-list matrices and bitmap fills, and losslessly exports
143 original embedded bitmaps. It retains the separate background/symbol
layers in the SD PS4 and Xbox frames. No texture is redrawn, cropped or
resampled. Large exported `ButtonA` images are not substituted for normal
footer symbols. Additional Java actions absent from the tooltip timeline use
LCE's original exported button symbols at their native resolution scale.

`LceGlyphLayout` translates `FJ_ToolTip.UpdateText` and `ToolTips.UpdateLayout`:
right-bound label placement, source TextField inset/gutter, two trailing spaces,
source action order and sequential widths. The Button A/label bounding bottom
sets a common origin even if A is hidden. `UIComponent_Tooltips` and `UIScene`
supply the 5% HD safe zone; the old arbitrary height-minus-14 baseline is gone.
The bundled SD normal wrapper places its label container at (45,12), then the
TextField at (2,2); UpdateText replaces X with the glyph's right bound. The HD
wrapper retains that authored container origin and uses the 30px tooltip font
instead of 20px. Java labels retain the native Minecraft rasterizer, shadow and
letter-width measurement, an explicit adaptation rather than an exact font port.
Space advance is taken from the embedded Mojangles7 DefineFont3 metrics:
10240/20480 em, yielding 10px at 720p or 15px at 1080p (5 GUI units). The
renderer applies that advance within labels and for both trailing spaces.

The 720p scene converts two source pixels to one GUI unit. The 1080p scene
converts three. PS3 retains the 720p skin; Orbis, Durango and Windows Xbox
symbols choose their source HD skin at 1080p+. 1440p/4K scale the HD geometry.
All prior imported artwork and source manifests remain byte-identical.

Crafting2x2/Crafting3x3 scenes have no small bumper symbols beside their tabs.
`IUIScene_CraftingMenu.UpdateTooltips` passes an empty visible LB label (-2)
followed by RB/Change Group. The Java crafting screens now use that pair in the
bottom action strip while retaining their current craft/filter commands. World
menus use the same pair for their existing tab commands. How to Play remains
an instruction list with the shared natural symbol dimensions, not a port of
LCE's controller diagram.

# Version 1.6.15 source comparison

Primary: [MinecraftLCE-7thGen](https://github.com/chrisGrando/MinecraftLCE-7thGen),
revision `acff48c2c7e18406fd6000b56945746ca9a6eb69`.
Paths below are beneath `Minecraft.Client` unless otherwise stated.
C++ behavior and scene placements are adapted to Java 1.11.2 containers and
rendering; this is not a binary port of the console runtime.

| LCE source | Java adaptation |
| --- | --- |
| `Common/UI/IUIScene_CraftingMenu.cpp`, `UIScene_CraftingMenu.cpp`, PS3 crafting XUI scenes | Original table/personal composite panels, seven/six category tabs, vertical family variants, source selectors and 27-pixel recipe-cell pitch. Selected highlight renders after neighboring cells to avoid clipping. |
| `Minecraft.World/Recipes.cpp`, `ToolRecipies.cpp`, `StructureRecipies.cpp`, `FoodRecipies.cpp`, `WeaponRecipies.cpp`, `OreRecipies.cpp`, `ArmorRecipes.cpp`, `ClothDyeRecipes.cpp` | Registration calls are read in C++ order with helper calls expanded at their registration sites. `crafting_lce_order.json` records 119 output priorities; `LceRecipeOrder` applies them before extended fallback ranks. Workbench and sticks keep their intended default positions. |
| `Common/UI/IUIScene_CreativeMenu.h/.cpp`, `staticCtor`, `populateMenu`, `switchTab` | Eight categories, 5×10 catalog, fifty picker slots and nine quick-select slots; separate player inventory and per-category page memory. The translated original catalog remains available as a fallback. |
| `IUIScene_CreativeMenu.cpp`, `handleSlotListClicked`, `getEmptyInventorySlot`; `UIScene_CreativeMenu.cpp`, `ScrollBar`, `updateScrollCurrentPage` | Native selection merges into compatible quick-select stacks or finds an empty slot. Normalized slider positions round to valid pages. Wheel, triggers and the unused stick share pagination. |
| `IUIScene_FurnaceMenu.cpp`, `UIScene_FurnaceMenu.cpp`, `FurnaceMenu720.swf` | 214×215 GUI panel, ingredient at 77/25, fuel at 77/72, 32-pixel result frame at 153/42. Original arrow/flame images are clipped by native cook/burn fields. Result item is centered at 161/50. |
| `IUIScene_ContainerMenu.cpp`, `UIScene_ContainerMenu.cpp`, PS3 container XUI scenes | LCE panel tiles, contiguous holders and inventory separation. Java's native chest, large chest, dispenser and shulker containers remain authoritative. Compact large-chest layout is a Java screen-fit adaptation. |
| `IUIScene_AnvilMenu.cpp`, `UIScene_AnvilMenu.cpp`, `AnvilMenu720.swf` | 208×215 panel; three 30-pixel holders at 14/55, 83/55 and 166/55. Original hammer, plus, failure cross and arrow; console text entry sends native naming packets and retains level costs. |
| Legacy4J `EnchantmentScreenMixin.java`, `EnchantmentMenuMixin.java`; LCE `UIControl_EnchantmentButton.cpp`, `XUI_Ctrl_EnchantmentBook.cpp` | Legacy4J's 215×217 panel, offers, slots and numbered icons; LCE's alternate glyph font and orthographic book sized from its 122×78 control. Native animation and enchant transactions remain. |
| `IUIScene_TradingMenu.cpp`, `UIScene_TradingMenu.cpp`, `TradingMenu720.swf` | 298×180 panel, original seven 27-pixel offers (eight visible cells in 1.5 at the user’s request), required-items pane and inventory pane. `GuiMerchant` inheritance preserves native offer-packet delivery; the actual merchant validates price, output capacity, stock, use counts and rewards. |
| Legacy4J `BrewingStandScreenMixin.java`, `BrewingStandMenuMixin.java`, `LegacyIconHolder.java` | Current five-slot brewing screen, original composite/coil/fuel/progress sprites and exact slot offsets. Unmodified 1.11.2 fuel requirement and quick-move behavior. Earlier LCE scene exports remain recorded as historical provenance. |
| `Common/Media/Graphics/PanelsAndTabs`, PS3 `Media/CraftingPanels`, common interface PNGs | 39 original PNGs are copied unchanged across the two LCE manifests: four creative files and 35 further panels, slots, selectors, progress and enchanting/anvil/brewing images. No replacement artwork was drawn. |
| `OrbisMedia/Media/skinOrbis.swf`, ButtonA/B/X/Y and other controller symbols | 18 actual PS4 bitmaps are decoded from DefineBitsLossless2, unpremultiplied to RGBA and exported as PNG. Source SWF hash, symbol, bitmap ID, size, RGBA hash and output hash are recorded. |
| `UIScene_LoadOrJoinMenu.cpp`, `updateTooltips` | World options remain contextual: Square or mouse right-click opens options for the selected entry. Back stays accessible. |
| `UIComponent_Chat.h/.cpp`; `Gui.cpp`, `getOpacity`; `LocalPlayer.cpp` | Retained ten-line console chat and ten-second squared fade, rich text/history/completion. Holding R3 while flying descends and release stops it; ground crouching remains a toggle. |

## Newer features and world menus

Secondary: [Legacy4J 1.20.1](https://github.com/Wilyicaro/Legacy-Minecraft/tree/1.20.1),
revision `80ca31049dd5ea9f7169810f3cadd0aa38114a51`.

- Creative/crafting JSON arrays are copied unchanged. `ConsoleItemNames`
  converts supported flattened IDs into 1.11 registry IDs, metadata and NBT.
  Unsupported later-version entries are skipped. New blocks and variants are
  interleaved within extended category order instead of appended.
- `LegacyCraftingScreen` and its extended groups guide Banner, Fireworks and
  Dyeing editors. The server reconstructs a native recipe from the selected
  grid and verifies output and exact ingredient NBT. Client output is not
  accepted as authority; crafting does not automate inventory clicks.
- `PlayGameScreen`, `CreateWorldScreenMixin`, `LoadSaveScreen`, `JoinGameScreen`
  and `Assort.Selector` guide replacement Play/Create/Load/Join screens.
  Create uses a 245×228 form; Load uses 245×233. The adjacent 159-pixel preview
  uses the original pointer panel and actual resource-pack icon/description.
  Join uses actual Java server ping, MOTD and available player names. Native
  save creation, seed parsing and server joining remain in use.
- Newer brewing fuel holder/coil/length bar and enchanting lapis requirement
  follow Legacy4J's adaptations because they are absent from the 7th-gen UI.
- `CommonColor` supplies yellow selected text. The blue button artwork and
  its white tint multiplier are unchanged.
- Retained chat safe-zone and achievement pointer-panel placement follow
  `ChatComponentMixin`, `AdvancementToastMixin` and `ToastComponentMixin`.
  The 7th-gen achievement renderer is disabled behind `#if 0`; Java achievements
  do not implement PSN/Xbox platform trophies.

## Version 1.6.15 shield and held hotbar controls

- LCE `Orbis_Minecraft.cpp:960`, `PS3_Minecraft.cpp:834` and
  `Windows64_Minecraft.cpp:721` set `SetKeyRepeatRate(0.3f,0.2f)`.
  `Minecraft.cpp` calls `GetValue(LEFT_SCROLL,true)`, else
  `GetValue(RIGHT_SCROLL,true)`, then `Inventory::swapPaint`. Java uses the
  same immediate press, delay, interval, left priority and nine-slot wrap.
  A monotonic clock prevents catch-up bursts during slow frames. Menu/focus
  input guards clear repeat deadlines and require release of a carried hold.
- Legacy4J revision `f49505dab97480f687025f8a54208d2caa3ff86c` adds
  `LegacyShieldControls`. Its offhand-first selector, owned-use tracking,
  native start/stop, queued/held Attack/Use/Pick priority, cooldown handling,
  `MinecraftMixin` release guard and `LegacyItemUtil.isLegacyShield` manual-use
  bypass are adapted to Java 1.11.2's hands and controller APIs.
- The new local Control option defaults off, matching the reference's client
  force-legacy setting. This request does not introduce its newer gamerule.
  The user's strict crouch requirement excludes mounted players and creative
  flight descent. Existing wake, resume and boat-exit guards take priority.
- Shield updates occur at the reference's point immediately before the native
  active-hand check, after hotbar and menu key processing. Block/entity use and
  other item use remain native; only a shield started by the automatic
  controller is protected from the ordinary missing-Use-key release path.
- No interface assets change. `CONTROLS-REFERENCE.json` pins code paths/hashes;
  the older Legacy4J 1.20.1 asset reference remains unchanged.

## Version 1.6.14 startup cursor

The client thread installs a transparent native cursor immediately after
Minecraft creates its display/input devices, before either loading renderer
starts. The startup finish hook restores the previous cursor and frees the
startup cursor. It does not enter the controller's cursor mode or change mouse
grab, pointer position, assets, scene geometry, intro timing or loading progress.

## Version 1.6.13 boats and cold startup

- `Input::tick` supplies analog left-stick axes. `Minecraft.cpp`'s boat entity
  tooltip selects Use=**Sail** before boarding and Use=**Exit** while aboard,
  with Action=Mine when targeting the boat. `Boat::interact` toggles riding.
  The Java adapter uses the original Orbis trigger glyphs and a fresh-press
  gate. Exit uses Java's sneak/dismount packet, preserving server authority;
  the held exit press stays blocked from item use until released.
- The source boat is pre-oar. Native 1.11.2 steering coefficients are scaled
  by the analog stick instead of reducing it to directional booleans. This
  retains native variants, two seats, paddles, collision, water physics and
  packet processing. The reference's old speed/fragility model is not ported.
- `UIScene_Intro.cpp`, `Intro720.swf` and its `Intro.as` establish PC/PS4
  ESRB→Mojang→4J order: 261/94/100 frames at 30 fps, with nine-frame fades.
  All three full-canvas PNGs are original reference files. Enter/Space skips;
  controller startup skipping is not implemented before SDL initializes.
- `UIScene_FullscreenProgress.cpp`, `FullscreenProgress720.swf` and `skin.swf`
  establish the bar at (320,390), size 640×20 on the 1280×720 canvas; its
  fill is (322,392), 636×16. Tip panel (240,510), 800×110, has the original
  eight-pixel border and seven-second text rotation. Three original lossless
  bitmaps are exported from `skinGraphics.swf`. Eight tips are copied from
  `strings.resx`; the current source panorama is reused unchanged.
- The source's plain Minecraft title atlas supplies the wordmark at the logo
  component's reference origin. Xbox 360 Edition branding is omitted for this
  Java/PlayStation control profile. Font rendering uses the native Java bitmap
  font at boot because the console's Iggy text runtime is unavailable.
- The client-only Forge core plugin sets fullscreen before Display creation,
  and replaces only the splash canvas. Original context locks, Display updates,
  pause/resume, error handling, progress stack and thread join remain. Real
  progress fills the bar; loading completion leaves it visible briefly even
  on a fast machine. F11 remains native. When Forge's threaded splash is
  disabled, the vanilla splash hook draws the LCE fallback on loading steps,
  preserving Minecraft's GL state; it cannot animate during a blocking step.
- `STARTUP-BOAT-REFERENCE.json` records source hashes, frame/geometry evidence,
  four verbatim images, three lossless bitmap exports and one extracted text
  file. Previous 306 imported files remain byte-for-byte unchanged.

## Version 1.6.12 brewing-arrow image decoding

- The unchanged Legacy4J `brew_progress.png` is a grayscale PNG. Modern
  NativeImage preserves its raw sample values. Java 1.11 instead uploads
  `BufferedImage.getRGB`, which converts gray 198 to RGB 228 and gray 139 to
  RGB 195. The arrow's opaque background then becomes a visible bright box
  against the panel's RGB 198. Its white arrow texels are already correct.
- A dedicated `SimpleTexture` loader expands the arrow's original 8-bit gray
  samples into equal RGB channels before native upload. The PNG bytes, UVs,
  crop, animation and layout stay unchanged. This loader is registered only
  for the brewing progress texture; existing buttons and other artwork retain
  their previous rendering. Resource reload uses the same loader, including
  texture blur/clamp metadata. Colored replacements keep their RGB and alpha.
- Fuel accounting, inventory clicks and powder Quick Move remain byte-identical
  outside the brewing screen's texture registration. No fuel handler returns.

## Version 1.6.11 Legacy4J brewing and native blaze-powder fuel

- `BrewingStandScreenMixin` supplies the 213×225 small panel, centered title
  at Y11, inventory label at 13/115 and 96×96 composite at 58.5/22.5.
  Coil 43/42 (51×33) and fuel bar 65.5/66 (27×6) retain the original images
  and foreground draw positions. Fuel width uses `clamp((27*fuel+19)/20,0,27)`.
- `BrewingStandMenuMixin` supplies item origins 60/76.5, 94.5/87, 129/76.5,
  94.5/25.5 and 19/25.5, including its half-pixel offsets. Working holders are
  27×27. Inventory starts at 13/126, hotbar at 13/195, on a 21-pixel pitch.
  `LegacyIconHolder` supplies holder corners and 18/20 inner-face scaling;
  items, highlights, hit regions and cursor centers share those measurements.
- Original Legacy4J `brew_progress.png` and `bubbles.png` are copied unchanged.
  The arrow uses the source's integer 84-pixel crop before half scale, and
  bubbles use native `{29,24,20,16,11,6,0}` lengths at 1.5 scale. Labels use
  `CommonColor.INVENTORY_GRAY_TEXT` (0x323232).
- The source layout is unchanged internally at both requested GUI scales.
  At 240 GUI pixels high, Java raises the centered panel six pixels to clear
  the existing footer. This replaces the earlier separate LCE compact scene.
- The automatic `LegacyBrewing` world tick handler and its registration are
  deleted. Powder quick-moves into fuel using normal server-validated pickup
  clicks; 1.11's native Quick Move checks ingredient first and otherwise fails
  when that slot is occupied. Other quick moves, native slot IDs, tile data,
  timers and fuel logic remain unchanged. The screen uses the native container.
  Existing charges are preserved, including any final charge saved by 1.6.10;
  no fuel migration or automatic replenishment runs.
- Existing enchanting/font/book, creative tabs and unrelated UI logic retain
  their production class bytes. `REFERENCE-ASSETS.json` records current source
  images/code, while `BREWING-REFERENCE.json` separates current geometry from
  historical 1.6.10 export provenance.

## Version 1.6.10 LCE brewing scenes and enchanting renderer

- `UIControl_EnchantmentButton.cpp` renders the generated names through
  `altFont`. Java now uses `standardGalacticFontRenderer` for both generation
  width and drawing. Normal level numbers and requirement tooltips remain.
- `XUI_Ctrl_EnchantmentBook::OnRender` scales an orthographic model by the
  displayed control height × 1.5, with negative X and the original 20° tilt.
  `EnchantingMenu720.swf` places its 122×78 control at 26/48. Converted to GUI
  units this is 61×39 at 13/24, with model scale 58.5. The former perspective
  viewport is removed. Native open/flip interpolation remains; Java's book
  texture is pixel-identical to LCE's original book image.
- Brewing backgrounds are unmodified renders of symbol 1 in the original
  720/480 movies, at their native 425×450 and 260×290 dimensions. Ten stand,
  arrow and bubble bitmaps are exported directly from `skinGraphicsInGame`.
  An independent SWF decoder verifies all ten RGBA exports. The runtime
  bitmaps differ slightly from the loose development PNGs; this renderer uses
  the runtime images. Existing holder/highlight RGBA is identical to runtime
  bitmaps 131/133, so those files are reused.
- The full movie's panel starts at Y94 in 720p; the compact movie uses Y96
  in 480p. Both scenes use their own `Panel.as` placements, slot sizes and
  centered title. Coordinates are divided by two for Java GUI units, with the
  compact scene selected below 300 GUI pixels high. This preserves the
  distinct source layout at both requested 1440p scales.
- `FJ_SlotList_Slot::SetSlotID` rounds its scale for the item viewport inset.
  Its highlight is separately the 18×18 image at 1/1 within the 20×20
  prototype. Java preserves those different viewports, fractional hit regions
  and exact cursor centers; it does not round adjacent selectable frames into
  overlapping cells. Empty bottle images receive highlights before item draw.
- `FJ_BrewingArrow` reverses a nonzero countdown; `FJ_ProgressBar` reveals the
  bubble mask from below. C++ supplies seven bubble states. The unchanged
  images are cropped at fixed scale rather than stretched with progress.
- `BrewingStandMenu.cpp` and `BrewingStandTileEntity.cpp` have four working
  slots and no fuel gate. An integrated-world adapter supplies Java's gate
  without inserting or consuming powder. Native slot IDs and all saved fuel
  items are preserved. Powder quick-moves into ingredient slot 3, as in LCE.
  Native 1.11.2 recipes, 400-tick brew duration, packets and hoppers remain;
  dedicated multiplayer uses the native Java screen and fuel behavior.
- `BREWING-REFERENCE.json` records source hashes, export dimensions and scene
  measurements. No creative-tab, furnace-progress or general theme assets
  change in this release.

## Version 1.6.9 input, brewing, enchanting and creative slots

- LCE `UIController::SetMenuDisplayed(false)` sets `m_iCountDown` to 10.
  `CheckMenuDisplayed` retains the input gate until the countdown finishes.
  `UIScene_PauseMenu::handlePress(BUTTON_PAUSE_RESUMEGAME)` navigates through
  that path. Java translates the ten-count delay to ten game ticks after
  closing Pause, including Resume, Circle and Options/Escape. The held confirm
  press additionally waits for release before Jump is accepted, so it cannot
  become a jump when the timer expires. The separate 40-tick wake/use buffer
  is retained.
- `UIScene::_customDrawSlotControl` sizes item viewports by width/16 and
  height/16, including decorations. `UIControl_SlotList::setHighlightSlot`
  selects the underlying movie highlight. Creative now scales its native
  slot renderer to the original `Crafting_SlotLarge.png` inner face: the
  unchanged 54px image has a 3px bevel, leaving 48px (24 at normal half scale).
  The original inner highlight renders first; native item/count/durability
  rendering follows. `ItemRenderer::renderGuiItem` keeps Z at 1 in
  its viewport scale; the Java wrapper preserves native item depth as well. Compact holders use the same source ratio. Slot hit tests
  and cursor snapping follow the whole visible holder. No tab draw code,
  assets, layout constants, category data or pagination was changed.
- Forge 1.11.2 makes `GuiContainer.drawSlot` private. A single-method access
  transformer makes that renderer protected, letting the console screens
  scale it without copying native click, split, drag-preview or item drawing
  implementations. Other holders delegate unchanged, including the protected
  furnace output/highlight behavior. No transformer changes native gameplay.
- `BrewingStandMenu720.swf` places the composite at 119/46 in 720p space,
  converted to 59.5/23 GUI units. Its unchanged PNG puts 54px bottle holders
  at local 0/89, 69/110 and 138/89 and reagent holder at 69/2. The Java item
  viewports and highlights use the precise 48px inner faces. Arrow and bubble
  anchors also retain the movie's fractional positions. `UIScene_BrewingStandMenu`
  maps `(brewTime / 2) % 7` to progress values `{0,30,25,20,15,10,5}` over 30;
  Java now uses this sequence and clips original artwork at a fixed scale.
  That LCE version has no blaze-powder slot: the required 1.11.2 fuel slot,
  empty icon, coil and fuel bar remain sourced from Legacy4J, with its 65.5/66
  bar position and ceiling-based fill width. This version difference is kept
  functional instead of removing required Java fuel.
- Enchanting now follows Legacy4J's pinned 1.20.1 screen and menu mixins,
  superseding the earlier LCE-only layout. Panel, slot/label origins, recessed
  frame, 120×21 offers at 21px pitch and half-pixel offer origin match that
  source. Six enabled/disabled numbered images are copied byte-for-byte from
  its Minecraft texture overrides. Seeded generated names use the source's
  normal font, wrapping width and disabled/hover colors; level and lapis
  tooltips follow its availability checks. Empty item artwork and item scales
  use LegacySlotDisplay/LegacyIconHolder's 21px holder and 18.9px inner face;
  the empty enchanting placeholder keeps its native 16px size, centered within
  that face.
  The 1.11 native book controller supplies open/flip interpolation; its model
  is projected into this layout using the existing OpenGL viewport adapter.
- The help sheet's obsolete face-button aliases are replaced with names of
  the already-imported PS4 images. Removing the duplicate Controls entry is
  the requested presentation change; How to Play keeps both control sheets.

## Version 1.6.8 sign reuse, wake input and edge sampling

- `Minecraft.cpp` suppresses Use autorepeat while sleeping and writes
  `lastClickTick[1] = ticks + ticksPerSecond * 2` when waking. Releasing the
  control resets its click history. `UseActionBuffer` translates that held-use
  delay to 40 Java ticks. Both controller injection and native mouse/key queues
  are suppressed while buffered; a release restores deliberate use. The delay
  is restarted when the client sleeping flag clears, including automatic wake,
  and cleared on a world change. On a requested wake Java also clears its local
  bed pose after sending STOP_SLEEPING; the server supplies the final position.
  This avoids retaining Java's sleeping screen after the server has woken the
  player. Sleep keeps its existing prompt-only display.
- `SignItem::useOn` opens `openTextEdit` when placing a sign. The referenced LCE
  `SignTile` does not implement reopening an existing sign. At the user's
  request this build extends that editor to existing signs: an allowed server
  RightClickBlock interaction reauthorizes the tile and invokes native
  `EntityPlayerMP.openEditSign`, retaining its editor-open and update packets.
  The 1.11 `setEditable` method is client-only, so common/server code sets its
  private flag through Forge's mapped reflection helper rather than calling
  the stripped API. Normal permission checks and command signs are preserved.
- Gameplay hints now use the same `ConsoleTheme.footer` as menus, matching
  `UIComponent_Tooltips`' 5% HD safe-zone inset and the existing bottom baseline.
  No HUD bars, glyph artwork or glyph dimensions change.
- The original panorama stays horizontally repeating. GL_TEXTURE_WRAP_T now
  uses CLAMP_TO_EDGE so bilinear filtering samples each vertical boundary from
  its own row, removing the one-row wrap bleed without cropping or editing art.

## Version 1.6.7 containers, active sleep/death and panorama

- Regular holder highlighting is shared by player inventory, storage and utility
  screens. It fills 18/20 of each holder behind actual item rendering. Empty
  equipment artwork is drawn before that highlight; `GuiContainer`'s additional
  Java equipment-atlas draw is suppressed at those empty slot coordinates.
  Large/composite working slots keep native overlays, including the explicitly
  protected 32-pixel furnace result holder with its smaller 16-pixel highlight.
- The active `Minecraft.cpp` sleep path comments out `InBedChatScreen`; its old
  chat-strip renderer is not the console sleep UI. `LocalPlayer::handleMouseClick`
  wakes only on a new use-button press, rejects held repeats and blocks other
  sleeping input. `Minecraft.cpp` selects `IDS_TOOLTIPS_WAKEUP`. Java presents
  only the existing PS4 L2 glyph and Wake Up hint, sends native STOP_SLEEPING
  once, remains unpaused, and closes when the client leaves its sleeping pose.
  Escape is a retained keyboard adaptation; no text field or chat menu is shown.
- `UIScene_DeathMenu` supplies Respawn, Exit Game, consumed Cancel and an exit
  confirmation that can return to death without respawning. `DeathMenu720.swf`
  places buttons at (440,400)/(440,450); its title instance is (490,206), centered
  in its 300-pixel label. `Gui.cpp` / `Player.h` supply the 21-tick, alpha-220,
  RGB-0x200000 death fade. Native Java font rendering, respawn delay and hardcore
  spectating are adaptations; no platform-trial or no-save exit path is added.
- Common `Panorama_Background_S.png` (day) and `_N.png` (night) are copied
  byte-for-byte. `skin.swf`'s Panorama/Panorama_Night symbols each scale the
  820×144 bitmap fivefold and move it left one pixel per frame at 30 fps over
  4100 frames. Java translates that to six source pixels per second, retaining
  the full image and wrapping seam. `UIComponent_Panorama::tick` selects night
  after time 14000 in the Overworld; menus and Nether use day. Menu shade uses
  the existing original 0x3f black overlay from MenuBackground.
- Main buttons adopt the user's Help & Options dimensions without changing
  their established vertical origin, blue artwork, selected text or footer.
- `SCENES-REFERENCE.json` pins all relevant C++/SWF/image hashes. Its source
  bytes are additionally checked against Git blob IDs from the pinned tree.

## Version 1.6.6 alignment and inventory hover

- `UIControl_SlotList::setHighlightSlot` clears the preceding slot before
  selecting another; `UIScene_ContainerMenu::setSectionSelectedSlot` delegates
  section selection to that control. Player inventory follows this one-slot
  highlight model. The imported Legacy4J `icon_holder.png` has a 20×20 face
  including a one-pixel bevel, leaving an 18×18 interior. Its original
  `slot_highlight.png` fills that interior, scaled together to the current
  21-pixel holder. No source image is edited or newly drawn.
- The highlight is painted in the background pass before native item rendering.
  Java's later white 16×16 overlay is suppressed only for inventory hover, so
  opaque item texels retain their original colors. Mouse hit testing uses the
  same full holder and exclusive upper bounds as cursor snapping, avoiding
  overlap on touching slots. Armor, offhand and hotbar retain native slot IDs.
- Both original world/server button sprites have a single opaque black outer
  pixel. Adjacent rows overlap only that pixel; the next row owns its hit area.
  This preserves contiguous rows, the inner bevel, full width and the user's
  selected blue/yellow artwork, without re-encoding either texture.
- Pause and Host Options adopt the user-selected Help & Options geometry of
  225×20 on a 25-pixel pitch. The six pause actions keep their LCE order and
  scroll where needed. This explicitly supersedes the smaller 200-wide source
  pause geometry. The existing OptiFine adapter already shares these dimensions.
- Build metadata moves to the right screen margin; the left safe-zone prompts
  and separate in-game HUD positions remain as previously implemented.

## Version 1.6.5 UI corrections

- User-selected geometry takes precedence over the compact detail rows from
  1.6.3: all settings now match Help & Options at 225×20 on a 25-pixel pitch.
  `ConsoleOptionLayout` shares this geometry across native and OptiFine lists.
  Lists scroll, including the sixth root action at compact scales, rather than
  resizing individual buttons. Native option callbacks and save logic remain.
- `Crafting_Panel.png` / `Crafting_Panel2x2.png` already contain the 54-pixel row
  cells; `Crafting_3SlotLargeV.png` / `Crafting_2SlotLargeV.png` contain the
  selector cells. The additional Legacy4J holder layer is removed. Selector
  source x=13 is registered against the original panel row; item centers and
  the selected highlight retain their established positions.
- `UIScene_CraftingMenu::customDraw` disables decorations for H/V previews;
  `IUIScene_CraftingMenu` selects alpha 31 when craftable and 16 otherwise.
  Java draws one preview item without a count. For the fade, compositing the
  exact source slot grey (RGB 139) over the icon produces the requested alpha
  without adding another visible border or modifying any source image.
- `UIComponent_Tooltips::getSafeZoneHalfWidth` uses 90% HD safe width, giving
  a 5% inset on the left. Menu footers follow that anchor. `ConsoleHud` and its
  separate in-game hints are unchanged. `UIScene_TradingMenu` retains separate
  required-items and inventory labels; the Java Inventory heading now centers
  in its 156-pixel pane instead of touching the bevel.
- `UiSoundCodec` delegates to the installed OGG decoder. Only the mod's UI
  recordings are converted after decoding: existing mono samples are copied
  identically to both output channels, and stereo samples use their channel
  average in both. OpenAL does not spatialize that two-channel buffer, so the
  user hears a centered mono signal. No audio is re-encoded or replaced;
  music, other namespaces and world effects keep their original decoding.
  This is a Java 1.11 audio-backend adaptation, rather than a C++ asset change.

## Version 1.6.4 OptiFine integration and fixed map grid

- Original LCE menu/panel/button assets and the existing vertical settings layout
  present OptiFine's live GUI controls. `OptifineMenus` detects G5 optionally;
  `ConsoleOptifineScreen` adapts each native screen's button list and calls its
  original actions. Shader packs use `GuiSlotShaders.elementClicked`, including
  its compatibility callback. Shader sliders use the native ShaderOption API
  and GuiShaderOptions callback to refresh profiles and persist changes.
- Native reset/message dialogs and original TooltipProvider descriptions keep
  their text. Controller navigation scrolls and skips disabled controls. Only
  graphics activation sounds are deferred until after their native callback,
  avoiding Java 1.11's asynchronous sound/resource-reload race. Other menu and
  inventory audio keeps its existing path and original files.
- The reference is the user-supplied OptiFine G5 JAR, SHA-256
  `d6c2d406d3397b92c34d41424597fd51e1fa58e03ccd8e9302607d3c24b98afe`.
  There is no OptiFine compile dependency, extracted asset or bundled JAR.
  OptiFine is a Java extension; these new graphics controls do not exist in LCE.
- The requested tiling upgrade rule supersedes 1.6.1's center retention. Native
  `MapData.calculateMapCenter(playerX, playerZ, newScale)` chooses the containing
  tile, anchored at -64 with width `128 << scale`, rather than rounding the old
  map center. This is Java's nested map grid; no new map-placement formula or
  artwork is invented. Old data and copies retain their IDs and centers.
- Java's native marker threshold is ±63 pixels while map coverage extends from
  -64 inclusive to +64 exclusive. `MapTracking` repairs only existing off-map
  player dots inside the actual coverage bounds, preserving native edge bytes,
  yaw rounding and dimension-specific spin. Server PlayerTick END runs after
  native inventory updates and before map packets. Actual outside markers,
  disabled tracking and different dimensions keep their native behavior.

## Version 1.6.3 pause, settings and navigation

- Common `xuiscene_pause.xui` supplies six 400×40 source buttons at x=440,
  y=250..500 on a 50-pixel pitch. `UIScene_PauseMenu` supplies their actions,
  primary-host save visibility and the menu/logo component lifecycle. Java
  projects those dimensions at 1/2 scale and fits the pitch for compact GUIs.
  The enclosing panel and Game Menu heading are removed. Native Java statistics
  back the Leaderboards row; Java achievements remain available. The PS3 C++
  branch removes platform trophies; this PC adaptation keeps Java's real screen.
- Common `xuiscene_settings_All.xui` and `UIScene_SettingsMenu` provide Options,
  Audio, Control, Graphics, UI and Reset to Defaults in six 450×40 rows. This
  common layout uses floating category buttons. The separately supplied older
  PS3 settings-root XUI has a framed variant; the build follows the common root.
  Help & Options follows its source action order and floating layout for the
  four implemented Java actions. Platform reinstall/debug services are omitted.
- `MenuBackground720.swf` has a black fill with alpha 0x3f. The Java world shade
  uses that original ARGB value. The original Minecraft logo is loaded from the
  game and positioned using the reference y=56 component origin. These screens
  retain the existing title-menu background when no world is loaded.
- Detail XUIs use `GraphicPanel`, 32-pixel checkboxes and a 36-pixel pitch.
  Original LCE panel slices are retained at their half-scale eight-pixel borders.
  The expanded Java lists use 16-pixel controls on an 18-pixel pitch in a 236-wide
  panel so their labels fit. A continuous viewport shows up to ten rows at 4×,
  or six at 1440p Auto; extra Java options are retained through scrolling.
  Up/down hints are outside the panel, beyond every button's draw/click bounds.
- Explicit `NavUp`/`NavDown` links in the pause/help XUIs connect the first and
  last buttons. Generic vertical focus now follows this wrap behavior, skips
  disabled/hidden controls and retains the nearest column. Container and trading
  navigation retain their existing paths. Settings wraps its complete list and
  brings the selected row into view. Keyboard and wheel selection use the same
  behavior. New submenu focus remains on its first entry.
- Reset confirmation follows `ResetDefaultsDialogReturned`. This Java adaptation
  resets only the mod profile named in its confirmation; native Java preferences
  remain under the game's own settings. Host Options moves to Square/H on pause
  so its existing policy and LAN behavior remain accessible within six main rows.
- `MENUS-REFERENCE.json` records the pinned code/XUI/SWF hashes and adaptations.
  Existing art, blue highlight, sounds, HUD, inventories and maps are unchanged.

## Version 1.6.2 uniform map border

- Held terrain and icons now occupy a centered 100×100 square at (14,14).
  The original LCE paper quad remains -7..135, giving equal 21-pixel margins
  in map space on the left, top, right and bottom. The complete 128×128 native
  map is scaled, with no crop or saved-area change. Coordinates remain at (0,4)
  in the clear top margin; the frame branch retains its native full-size content.
- This is the user's requested spacing adjustment to the 1.6.1 inset described
  below. The original paper asset, caption font and map texture cache are retained.

## Version 1.6.1 map corrections

- Legacy4J `MapItemSavedDataMixin.createFresh` rounds a fresh map to a signed
  grid. Applying that formula to a 1.11 zoom can exclude half the old area at
  grid ties. Zooming now keeps the source `xCenter` and `zCenter` after the
  native scale callback, so the complete old bounds fit inside the result.
  The callback still creates a new ID and scale, and original map data is not
  rewritten. `unlimitedTracking`, which 1.11's callback drops, is retained too.
- LCE `MapItem::inventoryTick` retains the source x/z/scale/dimension when
  transferring map data; `getSavedData` and `onCraftedBy` initialize the console
  map around the origin or a rounded player/spawn center. This older LCE source
  uses fixed scale-3 maps; the levels 0–4 zoom behavior here is an explicit
  adaptation for Java 1.11, not a claim that LCE implements that recipe.
- Original `Common/res/misc/mapbg.png` is copied verbatim to Java's native
  `textures/map/map_background.png` resource. LCE `ItemInHandRenderer.cpp`
  draws this paper at -7..135 around a 128-square map. Those outer bounds and
  the existing Java hand poses are retained.
- Per the requested clear caption margin, held terrain and icons are uniformly
  inset to 114×114 at (7,14), using the reference seven-pixel border unit.
  The full source texture remains visible. The coordinate caption stays at
  (0,4), above the terrain. This extra inset is a requested adaptation; LCE's
  `Minimap::render` itself draws its 128-square terrain at (0,0).
  Item-frame content retains its native full 128-square layout and no caption.
- The asset manifests now cover 284 destinations: 266 verbatim files and 18
  original PS4 bitmap exports. Existing artwork, blue highlights and HUD are unchanged.

## Version 1.6.0 signs and maps

- `UIScene_SignEntryMenu.cpp` initializes four 15-character input rows, opens a
  keyboard for the selected row, and commits the four labels only on confirmation.
  `PS3/Media/xuiscene_signentry.xui` supplies the 288×312 board, row positions and
  Done/title placement. `SignEditBackground.png` is copied unchanged. The existing
  `ConsoleKeyboard` replaces platform keyboard APIs, retaining controller input,
  line cancellation and a separate final sign confirmation. Vanilla
  `CPacketUpdateSign` and the server's sign-owner validation perform the write.
- Legacy4J `RecipeMenu.tryCraft` calls `onCraft` before inserting `result.copy()`;
  its crafting menu calls `onCraftedBy`. `NativeCrafting` now uses the same order,
  after capacity validation. A map that changes identity reserves a free output
  slot before its callback allocates an ID. The copy inserted into the inventory
  contains the finalized ID/NBT. Vanilla 1.11 `RecipesMapExtending` and
  `RecipesMapCloning` validate the selected dynamic grids and ingredients.
- The Maps selector is an explicit 1.11 extension of Legacy4J's custom-ingredient
  framework; it is not claimed to be an existing 1.20.1 Maps tab. It supplies the
  two native map operations without adding a later-version cartography block.
  Native map packets synchronize owned maps for recipe previews. Old pending
  upgrade tags are finalized once when opening console crafting.
- `MapItemSavedDataMixin.createFresh` supplies the signed nearest-grid formula.
  The 1.6.0 zoom implementation applied it to the source center at its new scale;
  1.6.1 replaces this with the bounds-preserving behavior described above. Existing
  source data is retained. Copies share the original ID/data rather than
  allocating a new explored area. Native scale/exploration restrictions remain.
- LCE `Minimap::render` replaces the debug map name with
  `X: %d, Y: %d, Z: %d`, using `floor(player->x/y/z)`. The map renderer follows
  that format and feet height. A four-map-pixel inset adapts the caption to
  Java's hand projection; long coordinates shrink to the 128-pixel map width.
  Native map texture caches, colors and icons are retained. The frame flag
  suppresses the player caption, matching Legacy4J's `MapRendererMixin` and
  LCE's conditional player caption. No coordinate HUD panel or new texture is drawn.
- `SIGN-MAPS-REFERENCE.json` records the pinned source paths/hashes. The asset
  manifests now cover 283 destinations: 265 verbatim files and 18 PS4 exports.

## Version 1.5.5 corrections

- The PS3 creative XUI places 83×78 selected images at an 80-pixel pitch.
  Crafting XUI places 107×85 images at a 98-pixel pitch, three source pixels
  left of each inactive cell. Rendering now projects those source coordinates
  through the same horizontal scale as the composite panel, instead of
  rounding and widening each selected tab independently.
- Creative's three-row top margin and lower white corner register together.
  Crafting XUI places selected controls five source pixels above its panel;
  keeping the user-requested stationary top instead needs a two-row offset.
  Three source rows are therefore removed from the selected bitmap's flat
  gray face only. The original upper and lower borders retain their native
  half-scale pixels: the lower white corner ends on panel source row 74.
  This is an explicit fixed-top Java adaptation; no source PNG is edited.
- Legacy4J `small_panel` metadata maps its white frame to a 7.5-GUI-pixel
  join. Selected top tabs now extend exactly to it; vertical group tabs meet
  either that join or the LCE composite's 4.5-pixel join. Fractional nine-slice
  dimensions retain the existing corner sizes and ordinary integer rendering.
- `LegacyCraftingScreen::renderBg` draws group tabs around the main panel.
  Our container paints inactive side tabs first and the selected one after
  the frame, suppressing their later generic button pass. Original upper,
  middle and lower sprites are selected in source order. Extension into the
  frame does not recenter the side icons.
- `IUIScene_TradingMenu` handles Left/Right by changing the selected offer;
  Java trades already draw payment directly from the player's inventory.
  The user-requested display-only inventory removes our separate inventory
  focus mode, consumes its former controller shortcuts, blocks native slot
  clicks/hover, and removes the obsolete Inventory footer action. The actual
  merchant still validates stock, prices, capacity and item NBT.

## Version 1.5.4 corrections

- `UIScene_CreativeMenu::updateTabHighlightAndText` and crafting
  `showTabHighlight` dispatch `SetActiveTab`. The original PNG registration
  supplies the precise vertical geometry: creative selected images have three
  transparent top rows; crafting selected images have two. Both inactive panel
  headers begin with their opaque edge at source row zero. Keeping a 0.5× native
  vertical scale places creative at `guiTop - 35.5` and crafting at
  `guiTop - 35`, aligning their opaque edge with the header at `guiTop - 34`.
  Their highlight bands start at the same height too. The 85-pixel crafting
  image retains its 42.5-pixel height instead of being stretched to 43.
- Category icons no longer have a selected-state vertical offset. The Play
  high/low tab sprites use a shared 33-pixel rectangle at `panelY - 28` and a
  fixed label baseline. Extended crafting icon tabs likewise use a shared
  origin. Inactive tabs remain behind the body; selected connectors remain
  in front. Existing horizontal layout and all original images are retained.
- `ConsoleInventory` uses the same 21-pixel holder size as its existing pitch,
  matching the contiguous storage layout. Nine cells occupy 189 pixels with
  equal 13-pixel margins in the 215-pixel panel. Equipment and hotbar holders
  use the same size. Rendered bounds and controller centering share one source;
  the native item coordinates and inventory slot IDs remain unchanged.

## Version 1.5.3 corrections

- The original recess PNG is 48×48, rendered at logical 24×24 source scale.
  Its inner dark/white bevel reaches three GUI pixels inward. Rows previously
  started at two, covering the final bevel pixel. Their inset is now three:
  original dark pixels remain visible along the top/left and white pixels along
  the right. Row count uses the same inner height; adjacent rows still touch.
- `IUIScene_AbstractContainerMenu.cpp` calculates `vSnapPos` from
  `GetItemScreenData`, then assigns the pointer to that center when
  `!bStickInput` and `CanHaveFocus`. `ControllerMenus` now follows that behavior
  after the existing selected-stick/deadzone processing, before pickup actions
  and during rendering. Actual visible holder bounds determine the target.
- Inventory and storage renderers share their holder bounds with snapping,
  including the 32-pixel furnace output and 18-pixel compact chest cells.
  The original pointer bitmap is drawn using fractional GUI coordinates to
  retain exact centers for odd-sized holders. No artwork is modified.
- Physical mouse activity still switches input immediately. Only coordinate
  matches to the controller's own queued native cursor updates are ignored;
  their matching window tolerates slow-frame delivery. Pointer-disabled menus,
  crafting and trading remain excluded from analog cursor handling.

## Version 1.5.2 corrections

- The unchanged Legacy4J creative array lists `hay_block` and `bone_block`
  in Decoration and `end_crystal` in Misc. All eight reference arrays are now
  loaded before the Java fallback pass. A fallback copy cannot reserve a place
  in an earlier tab before the reference assigns the item to its intended tab.
  Native model checks remain in place, and the user's Elytra equipment override
  remains unchanged. The same unique items remain available.
- Only the unlit furnace layer's rendering orientation is reversed from 1.5.1.
  Its original `flame_off.png` is drawn without the erroneous inversion; the
  `flame_on` draw call, clipping geometry and cooking arrow are unchanged.
  This is a renderer correction and does not alter either imported bitmap.
- Legacy4J `CreationList` uses `layoutSpacing(l -> 0)` and `RenderableVList`
  keeps rows at the list width. Play rows now share their final bounds across
  rendering/hit testing/focus and touch without gaps. Their outer edges meet
  the existing recess bevel, with no extra gray side/top gutter. The visible
  row count is derived from the actual row height and the pane's usable area.
- The shared icon cell retains its text column while the artwork inside it
  shrinks by two GUI pixels. Native world/server icons and creation sprites use
  the same x origin and vertical centering. Existing source sprites and blue
  highlight tint remain unchanged; no new artwork was created.

## Version 1.5.1 corrections

- `UIScene_FurnaceMenu::tick` calls `getLitProgress(12)` and
  `getBurnProgress(24)`. `UIControl_Progress.cpp`, `XUI_Ctrl_FireProgress.cpp`
  and `XUI_Ctrl_BurnProgress.cpp` confirm those 12/24 progress ranges.
  `ConsoleStorageScreen` quantizes native fuel/cooking fractions to those
  ranges. `ConsoleTheme.clippedSprite` clips source and destination at an
  identical fixed ratio. It avoids independent rounding that previously
  stretched alternating arrow widths. Rendering flips both original flame
  layers vertically to correct their upside-down presentation; the source
  PNGs are unchanged. The flip is a Java rendering correction, rather than a
  claim that the cited C++ implements the same transform.
- The original PS3 crafting composites have different horizontal origins:
  the table row begins at source x=21, personal at x=26, with 54-pixel cells.
  At half scale, table inner holders retain their existing half-pixel offset;
  personal holders now use x=15 without that extra half-pixel shift. Recipe
  items, selected columns and hit regions use the corresponding origin.
- The shared Play entry control groups its title and subtitle at native
  nine-pixel font height, then centers the entire two-line group vertically.
  Original convex/blue sprites, icon positions and button scaling are kept.
- Trading's offer/inventory focus follows the distinct trade and inventory
  slot lists in `UIScene_TradingMenu`. Java's hidden-pointer hover is suppressed
  during controller offer focus. Exact cell bounds replace Java's expanded
  one-pixel hover bounds, which can otherwise highlight two adjacent cells.
  Inventory snapping includes the dynamic item-description height.
- `RenderableVList` reserves a scroll indicator area below its visible rows.
  Settings and their Language/Keyboard Bindings/texture-pack lists now reserve
  that area separately from Back, reducing the visible row count when needed.
- `IUIScene_AbstractContainerMenu::handleKeyDown`, `ACTION_MENU_A`,
  `ACTION_MENU_X` and `ACTION_MENU_Y`, calls `ui.PlayUISFX(eSFX_Press)` for
  pickup/place, split and quick move. `ConsoleContainerScreen`, trading and
  the creative picker use the existing imported `ui.confirm` sound for native
  slot actions. Controller quick move now dispatches through the screen's
  slot handler, just as mouse/keyboard actions do. Java's internal drag-start
  and drag-add messages are silent; its drag-end message emits one press.

## Version 1.5 corrections

- The LCE crafting composite's 54-pixel row cells retain their original square
  proportions. Compact layouts compress the empty band and lower recesses
  separately, so inner recipe holders remain centered inside the outer row.
- `LegacyCraftingScreen` and `CustomRecipeIconHolder` now directly guide the
  special editors: 348×215 body, 51×43 icon tabs at 49.5-pixel pitch; one/two/
  three ingredient columns at x=77, x=52/114 or x=21/76/131, y=39; up/down
  cycling, Add/Remove actions, upper-right result details and lower recipe/
  inventory recesses. Banner has Copy/Shield subtabs, Fireworks has Star/Fade/
  Rocket, Dyeing has Armour/Item. Later-version decorated pots and coloured beds
  have no corresponding 1.11 recipes and are omitted.
- Banner pattern creation adapts `LegacyLoomScreen`'s selector presentation to
  native 1.11 crafting patterns, because Java 1.11 has no loom. Triangle toggles
  that view from Banner Copy. Native banner, dye and pattern-item requirements
  still apply; the mod does not create nonexistent loom blocks.
- `SettingsScreen`, `RenderableVList` and `PanelVListScreen` guide continuous
  vertical option lists, scrolling one row when focus reaches the viewport
  edge. Language, keyboard bindings and texture-pack lists follow the same
  behavior. Previous/next page buttons are removed.
- `ControlTooltip.Renderer` guides centering the complete menu footer from
  actual glyph/text widths. The in-game bottom-left prompts and floating HUD
  are unchanged. Controller cursor movement is restricted to container screens
  that explicitly permit it; crafting/trading use discrete focus and slot snaps.
- Play tabs draw inactive artwork before the main body. Save/server rows use
  the same original convex button sprites as other menu controls; their icons
  are centered vertically within the final scaled button bounds.
- Newer all-bark wood names resolve to the existing log variant, so duplicate
  aliases collapse. The creative catalog rejects actual missing item models,
  including console-only double-slab variants unavailable in Java 1.11.

Two user-requested exceptions to the pinned references are explicit: elytra is
placed with tools/weapons/armour even though Legacy4J lists it with transport;
trading fits up to eight known offers per row rather than the seven in this
7th-gen scene. No placeholder offers are fabricated. Per the user’s correction,
unavailable known trades stay visible with LCE red-box indicators.
The blue highlight source art and tint are unchanged; no new artwork is drawn.

The trading indicators follow `IUIScene_TradingMenu::updateDisplay`, `canMake`,
`UIScene_TradingMenu::setTradeRedBox` / `setRequest1RedBox` / `setRequest2RedBox`
and `UIControl_SlotList::showSlotRedBox`. The existing original Legacy4J red
holder sprite supplies the red inlay on Java’s renderer. The native merchant
and inventory determine stock, payment and output capacity; indicators update
when either changes. No future merchant levels or hidden offers are invented.

`IUIScene_TradingMenu::GetItemDescription` reads the offered item’s hover-text
lines. `TradeDescription` uses the native Java tooltip data in the same way,
so stored enchanted-book enchantments and levels appear directly in the GUI
when selected. The description band grows to fit the available GUI height;
longer descriptions scroll through their remaining lines. Mouse hover is not
required, and the controller cursor remains disabled throughout trading.

## Permanent Survival rule

LCE Create/Load/LaunchMoreOptions and achievements-warning paths were examined.
Actual LCE allows some subsequent Creative/privilege changes after a warning.
The user explicitly requested a stricter permanent prohibition. `WorldPolicy`
records creation mode and privilege state once and enforces the lock on the
integrated server and in Load/Host Options. This is not presented as a literal
translation of LCE's warning behavior.

Old Java saves do not identify their original creation settings. Their existing
mode/cheat state is recorded before first launch edits. Creative origins and
privileged Survival origins stay editable; dedicated-server rules are unaffected.

The menu tracks are Minecraft's installed `music/menu/menu2` (Moog City 2) and
`music/menu/menu3` (Beginning 2). The logo loads from the native game atlas.
Java's logical GUI scale, compact layouts, Forge inventories and missing console
account/network APIs necessarily differ from the console executable.


## 1.7.0 display and input port

`ConsoleDisplayScale` selects the 640×360 logical scene at Auto; no forced
physical-resolution change is made. Its constructor hook also runs with
OptiFine G5's ScaledResolution. Manual Java scaling is retained.

LCE's Normal HUD root is (366,516) at 720p and (553,775) at 1080p before the
5% bottom safe zone. skinHud scales its child components by 2/3, while
skinHDHud uses 1; both Normal roots scale by 1.5. The hotbar's bitmaps are
3× internally. Projecting these nested transforms into the GUI canvas gives
273×33 hotbar, 30-unit slot pitch, 24-unit items, 36×36 selector, 13.5×13.5
status icons, and the original 42-unit hotbar offset below the root. Layout
and state changes are implemented in LceHudLayout/LceHudRenderer rather than
using the disabled RENDER_HUD C++ drawing path. Original PNGs are unmodified.
1080p's authoring origin is retained when scaling to 1440p and 4K.

UIController.h's menu timing (300/100 ms) is independent of the existing
Orbis hotbar timing (300/200 ms). SDL canonical positions feed the same
LCE-style action code for all supported pads. Glyph selection changes only
artwork, never action mappings. Startup cursor ownership crosses from Forge's
loader to menu input without temporarily restoring the native pointer.
