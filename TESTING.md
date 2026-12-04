## Legacy Console 1.15.4 — panel text and LittleBigPlanet tabs

The full mod and compatibility suites, native DLC validator and LittleBigPlanet
source-texture validator pass. Native checks preserve all three inherited tab
alpha masks/dimensions and require themed colors; Festive's custom tabs remain
byte-derived from its source images. Palette regressions cover loading-tip and
confirmation colors and restoring Default. The live Forge fixture opens both
world-options tab states, loading tips, the actual Exit Game confirmation and
inventory for LittleBigPlanet, Festive, Halloween 2015 and Default.

Exact artifact hashes, source checks, client captures and fixture source are in
[docs/validation/1.15.4](docs/validation/1.15.4). Music and shader content are
unchanged. OptiFine, physical controllers and an actual PS4 capture were not
rerun for this patch.

## Legacy Console 1.15.3 — DLC UI and audio

The four updated v2 packs use native label imports, Festive More World Options
images, every player-preview recess tile, white Halloween option descriptions
and LittleBigPlanet's green pack description. Native catalog/audio details are
in [docs/PS4-155-TEXTURE-PACKS.md](docs/PS4-155-TEXTURE-PACKS.md).

Validation: the complete Java suite, compatibility suite, four source texture
validators, 36 exact native recess-tile comparisons, three native Festive tab
comparisons, all 28 Vorbis stream hashes/sample rates/frame counts/channel
counts, and targeted real Forge client menu/container captures and 28 actual
music stream playback checks. Final evidence and artifact hashes are in
[docs/validation/1.15.3](docs/validation/1.15.3).

OptiFine G5, physical controllers and a real PS4 framebuffer comparison were
not run. Java item meshes remain Java models; Halloween does not apply a
pack-specific icon reduction in the recovered PS4 slot renderer.

# Legacy Console 1.15.2 validation

Java 8 / Forge 13.20.1.2588 pass **377 mod tests and 28 compatibility tests**.
The native pack converter verifies 2,542 exact atlas crops and 64 shulker material
composites against mcps4155, plus archive/output hashes, original catalog image
bytes, model UVs, valid 1.11.2 paths, required UI/HUD coverage and animation metadata.

A real Forge client renders all five console packs and Default at 2560×1440,
collecting **78 captures** of title/panorama, create, graphics, superflat, join,
load and loading views, then world/HUD, creative, inventory, crafting, chest and
furnace views in a disposable integrated flat world. Every pack switch verifies
that the actual selected resource list matches options.txt. The run finishes
with Default restored. The installer test also verifies that all five missing
packs are added without overwriting existing customized copies.

See `docs/validation/1.15.2/` for the client fixture, report, captures and final
artifact hashes. A pack-only texture no longer used after a theme switch can
produce Minecraft’s stale texture-map warning during reload; the active menus
and return to Default are rendered in the fixture. OptiFine G5 and physical
controllers were not rerun. Plastic v7 and LCE Look 1.1.3 are unchanged.

## Previous 1.15.1 validation

# Legacy Console 1.15.1 validation

Java 8 / Forge 13.20.1.2588 pass **376 mod tests and 28 compatibility tests**.
The original PS4 selector PCM hash, sample length, fixed gain/pitch and centered
UI playback are verified. Menu reload tests include the new join scene and
fallback when an older pack omits it.

The exact release JAR is rendered in a real Forge client with Default and
Plastic v7. The fixture covers 720p, 1080p, 1440p, 4K, 16:10 and 4:3; all
three UI scale stops; empty/populated player lists; and scrolling. It checks
that the panel clears the controller footer and captures the resulting screens.
Controller callbacks, mouse icons and mouse arrows emit the PS4 pack-scroll
cue only for changed selections. End stops and focus restoration stay silent.
Default → Plastic → Default reloads without missing textures. The updated pack
has the same texture/panorama bytes as v6; only its menu manifest changes.

See `docs/validation/1.15.1/` for the client report, fixture, screenshots,
test totals and final artifact hashes. OptiFine G5, live remote connections and
physical controllers were not rerun for this UI/audio change. LCE Look 1.1.3 is
unchanged. The previous Nether/server validation remains below.

## Previous 1.15.0 validation

# Legacy Console 1.15.0 validation

Java 8 / Forge 13.20.1.2588 pass **374 mod tests and 28 compatibility add-on tests**.

The pinned PS4 1.55 executable supplies 192 exact chunk-byte comparisons after base terrain,
surfaces and caves, 36 population caller traces, 24 quartz/magma vein cases, 48 fortress layouts
with 6,148 individual pieces, and 16 complete in-bounds fortress grids with 28 starts.
Each piece's type, order, rotation, generation depth and X/Y/Z bounds match in Forge.

The final JARs are exercised in a real dedicated Forge server, checking the common Nether
provider hook, ordinary-world preservation, fortress assembly and candidate grids, actual eye
insertion and portal-opening packets, one-time safe reset-player spawn, population and chunk
save markers. Only disposable QA worlds are used.

A real client renders the Reset Nether options and confirmation with Default and Plastic v6
at 2560×1440. Both new world sounds reach the live sound engine; unit checks also verify every
decoded PCM byte and the original mono/stereo channel counts. The in-game confirmation warns
about removing Nether builds. Backup/relocation tests preserve inventories, XP and other dimensions,
and reject corrupt NBT or linked save paths before moving regions.

Evidence and exact final artifact hashes are under `docs/validation/1.15.0/`.
See [recovery details and adaptation limits](docs/PS4-155-NETHER.md). These checks do not assert
whole-world identity for every decoration, loot roll, entity AI or fluid simulation outcome.
OptiFine G5 and physical controllers were not rerun for this update. Plastic v6 and LCE Look
1.1.3 are unchanged.

## Previous 1.14.7 validation


Java 8 / Forge 13.20.1.2588 pass **364 mod tests and 28 compatibility add-on
tests**, with no failures or skipped tests.

The original mcps4155 binary supplies five complete polling-map cases, covering
player overlap, finite edges and different world sizes. All ordered chunks and
edge flags match the Java port. **1,800 candidate queries** across three seeds
match the original RNG stream, scan order and attempt budget under controlled
world services with no selected mob. These isolated native executions do not
start the PS4 game or validate a live PS4 world's entity positions.

Original biome constructors yield **23 profiles and 129 weighted entries**;
entity flags, weights and group bounds match the bundled tables. Java tests
also check cadences, category/species limits, replenishment, unloaded-chunk and
location rejection, biome-entry identity, supported entity lookup and the
common WorldServer bytecode hook with verifiable frames. Parrots are absent
from the runtime tables because they do not exist in Java 1.11.2.

A real Forge dedicated server runs the final release JARs with a private
fixture in an initially empty Legacy world (seed 15). An 81-chunk controlled
forest/grass surface reaches **50 general animals, 8 wolves and 8 chickens**,
with squid reaching their 15-per-species limit. The fixture invokes the actual
transformed WorldServer tick at 80-tick intervals and deliberately excludes
all multiples of Java's 400-tick creature interval. After removing half the
land animals, the same native world-tick path replenishes those populations.
Disabling doMobSpawning stops further additions. The controlled checks advance
world time directly; they are not wall-clock arrival-time measurements.

Evidence, source extracts, the private fixture, reproduction tool and exact
artifact hashes are under `docs/validation/1.14.7/`. Both JARs match the native
server run and exclude the fixture and Minecraft classes. Existing entities
are not deleted; limits affect natural spawning. Ordinary Java worlds, other
dimensions and Java's hostile pass retain their original dispatch.

Java entity construction, AI, initial variants and persistence/despawning
remain in use; full live PS4 entity-position/seed parity is not claimed.
Physical controllers, client rendering and network joins are not rerun for
this server spawning change. Plastic v6 and LCE Look 1.1.3 are unchanged.

## Previous 1.14.6 validation

Java 8 / Forge 13.20.1.2588 pass **355 mod tests and 28 compatibility add-on
tests**, with no skipped or failing tests. New coverage checks every boundary
chunk, side and corner at every Y level for all four Nether sizes, world-type
scoping, Creative/Survival protection, saved secondary-dimension options and
the common portal-scale transformer against the native provider bytecode.

The original mcps4155 `NetherDimension::getXZSize` machine code returns
**288, 352, 512 and 640 blocks** for Classic, Small, Medium and Large. Its
original UI tables supply the corresponding **3, 3, 6 and 8** portal ratios.
This executes an isolated routine with synthetic LevelData access, not the
full PS4 game.

A real dedicated Forge server running the final production mod and compatibility
JARs verifies **32 face/corner chunk cases and 233,037 wall cells** across the
four sizes. Checks cover collision, native Creative and Survival harvesting
being refused, protected floor/ceiling, normal netherrack mining, previously
explored boundary repair, native Anvil chunk save/reload, preserved exterior
builds, actual WorldProvider ratios, normal Java Nether behavior and the
unchanged End border. The fixture changes saved size options and replays
chunk Load to test cached chunks; normal play keeps its saved world size.

Evidence and artifact hashes are under `docs/validation/1.14.6/`. Neither
release JAR contains the fixture or Minecraft classes. The update supplies
the finite shell over Java Nether terrain; block-for-block PS4 Nether terrain,
wall RNG and fortress parity are not claimed. Full portal searching/placement,
client rendering and network joins are not rerun for this release. The
existing Plastic v6 and shaderpack are unchanged.

## Previous 1.14.5 validation

Java 8 / Forge 13.20.1.2588 pass **349 mod tests and 28 compatibility add-on
tests**. The audio regression exercises a queued owned stream after the intro
ends, nested bundled-pack refreshes, exception cleanup, disabled music and
missing/uninitialized stream states. Outside the protected scope, native
sound reloads remain enabled.

A real Forge/OpenAL startup with selected Plastic v5 migrates to v6 while the
original startup music is playing. Resource-manager callbacks and the first
title frame observe the same music object, sound engine, streaming source
and channel. Playback time advances through the rating card, intro and first title frame;
the stream remains playing after the pack upgrade. The old ZIP is
removed and v6 is saved. A separate final-JAR launch verifies an existing v6
selection and the same startup continuity without migration. These are engine
and stream-state observations with the null audio device, not a listening test.

**144 native HUD cases** render Default and Plastic at 720p, 1080p, 1440p,
4K, 4:3 and 16:10, at all three HUD size stops, for left/right main-hand
preferences and empty/shield offhands. Frame pixels are compared with the
active native offhand bitmap, including Plastic’s original blue pixels.
Empty hands leave the background clear; every case checks GL errors and
horizontal containment. Captures use the actual production HUD renderer.

The native console sprite is 22×22, drawn at the HUD’s existing scale with
the item inset from `FJ_HotbarOffhandSlot`. The final production JAR is used
for the complete HUD render pass and the separate launch with v6 already
selected. Neither release JAR contains the private validation fixture or
Minecraft classes. Plastic v6 passes **1,640 traced textures and 1,660 ZIP
entries**. Evidence is under `docs/validation/1.14.5/`.

Native rendering uses Mesa software OpenGL. OptiFine G5, physical controllers
and a dedicated-server connection are not retested for these client changes.

## Previous 1.14.4 validation

Java 8 / Forge 13.20.1.2588 pass **349 mod tests and 28 compatibility add-on
tests**. The Alternate Blocks transformer is executed against an ASM fixture
that reproduces OptiFine’s initializer, saved value loading and reset: new and
reset defaults are Off; saved On/Off values and vanilla GameSettings are kept.
OptiFine G5 itself is unavailable in this environment.

Host Options, player permissions, player lists and teleport pages use native
mcps4155 skin widgets, including Plastic’s original blue panel and checkboxes.
Native scene geometry matches the existing Host layouts. Superflat uses native
left/middle/right tab frames, the separate biome icon/name positions and the
inner text-field inset. Its text centering adapts to Java’s font metrics.

The initial **150 native render cases** cover three superflat tabs, eight Host
states, both panoramas and loading with Default/Plastic at 720p, 1440p, 4K, 4:3
and 16:10 using all three UI stops, plus two additional pack switches. A
follow-up with the final loading renderer checks **10 loading cases** across
the same profiles, the native text viewport and every bundled tip. The Host
panel framebuffer color is compared with the original skin widget. All cases
check GL errors and visible button bounds.

Separate JVM launches verify selected v4 → v5 migration, persistence after
Exit Game, explicit Default remaining Default, explicit Plastic remaining
Plastic, and recovery of a missing retired pack filename. Selection is checked in memory, options.txt and
the native pack repository; the loaded Plastic panorama must match its source
JPEG hash. The retired ZIP is removed only after the saved replacement is
read back successfully.

An isolated execution of the original `FJ_HtmlText_WithPanel` layout block
confirms a 20-HD-pixel text inset and the native scroll-arrow reserve, giving
(380,785,1160,98.8) within the loading panel at (360,765,1200,165). Source
geometry, code addresses, captures and restart reports are stored under
`docs/validation/1.14.4/`. Plastic v5 passes its validator for **1,639 traced
textures and 1,659 ZIP entries**. Its older village panorama is the exact
image in the pinned mcps4155 Plastic archive, not a substituted Default image.

The final JARs are byte-checked against the native restart/loading run. Native
rendering uses Mesa software OpenGL without a physical controller. The full
150-case menu pass preceded only the loading-text correction; its affected
loading view is covered again by the final 10-case pass. Dedicated-server
connections are not rerun for these client presentation/default changes.

## Previous 1.14.3 validation

Java 8 / Forge 13.20.1.2588 pass **343 mod tests and 28 compatibility add-on
tests**. New checks cover list-arrow visibility and containment, the recovered
fullscreen loading scene and 80-frame timer, fallback for older customized pack
manifests, and the exact original Plastic panorama JPEG hashes. Plastic v4
passes its validator for **1,620 traced textures and 1,640 ZIP entries**.

Eight direct executions of mcps4155’s FJ_List layout/visibility code agree with
the port’s overflow conditions. The requested Down/Up ordering reverses the
native Up/Down slots; the bottom inset and viewport tests come from the binary.
The recovered `FJ_Button::SetText2` branch centers the superflat count inside
its authored 70-pixel field; icon and label coordinates come from the FUI.

The final production JARs pass **262 native render cases**: six settings/wrapper
pages, three superflat tabs, eight Play-list states, six loading-view states
and both panoramas, using Default/Plastic at 720p, 1440p, 4K, 4:3 and 16:10
with all three UI stops. Two additional pack switches recheck the six settings
pages. The original selected Plastic v3 migrates to v4 and is deleted.
Forge accepts the matching compatibility add-on in the native client; its
transformer/dependency acceptance passes the add-on suite. The two JARs are
byte-identical to the native-tested files. A dedicated-server connection is
not rerun for these presentation-only changes.

The final render report and selected captures are stored under
`docs/validation/1.14.3/`. The shared OptiFine wrapper is rendered using native
Video Settings and private shader-list/options delegates with G5-compatible
fields. This tests the production wrapper’s panel rendering and pack changes;
OptiFine G5 itself is not available in this environment. Rendering uses Mesa
software OpenGL and does not establish hardware/controller behavior.

## Previous 1.14.2 validation

Java 8 / Forge 13.20.1.2588 pass **338 mod tests and 28 compatibility add-on
tests**. The new checks cover the actual left/middle/right large-tab timeline
frames and Forge's dependency acceptance of the new server release. Plastic v3
passes source hashes, unchanged tab alpha masks, native palette checks and
resource validation for **1,616 traced textures and 1,636 ZIP entries**.

The production JAR passes **250 native menu cases**: 25 real screens with
Default and Plastic across 720p, 1440p, 4K, 4:3 and 16:10, using all three UI
size stops. The matrix now includes saved-world More World Options, Texture
Packs and Help & Options. It checks bounds and GL errors, the left-hand loaded
world tab, and that Create has exactly the new-world choice.

A further **16 title-screen cases** use the real pack picker to run Default →
Plastic → Default → Plastic, rendering Help, Texture Packs, Settings and Audio
after each switch. The fixture observes the cached missing Plastic background
before reapplying it and verifies that it recovers. The captures show the
panorama, native blue pack/settings panels, and the corrected tab joins.
Original, selected Plastic v2 migrates to v3. A follow-up native run adds 50
layout and 16 title cases and verifies that original v1/v2 ZIPs are deleted
after migration. Unit checks preserve files with customized contents. The UI
classes/resources match the full matrix; the follow-up changes only bundled
pack cleanup. See [cleanup cases](docs/validation/1.14.2/native-cleanup.json).

A dedicated Forge server with the final mod and add-on JARs accepts an
unmodified 1.11.2 protocol client, which opens `minecraft:crafting_table` and
receives no Legacy Console channel. The final files are byte-identical to the
JARs used by the native client and server. Test fixtures and Minecraft classes
are absent from the production artifacts.

See [native cases](docs/validation/1.14.2/native-menus.json),
[artifact checks](docs/validation/1.14.2/artifact-checks.json),
[vanilla connection](docs/validation/1.14.2/vanilla-client.json), and
[menu source details](docs/PS4-155-MENUS.md).

The render pass uses Mesa software OpenGL without OptiFine or a physical
controller; it does not establish hardware-specific or new G5 behavior.

## Previous 1.14.1 validation

Java 8 / Forge 13.20.1.2588 pass **335 mod tests and 27 compatibility add-on
tests**. The added coverage checks native scene controls, tab/list navigation,
Default/Plastic background and skin reloads, blue Plastic tab artwork, original
localized pack metadata and the original comparison image. The Plastic pack
validator passes **1,589 traced textures and 1,609 ZIP entries**.

A separate private test mod opened 22 real screens under the production JAR in
**220 native Forge render cases**: Default and Plastic at 1280×720/UI 0,
2560×1440/UI 1, 1440×1080/UI 2 (4:3), 3840×2160/UI 2 and
3024×1964/UI 1 (16:10). Each checks visible button bounds, creative slot bounds
and GL errors. It exercises all three Play tabs; create/load and their Plastic
previews; world/game options; creative; settings; and the superflat tabs,
layer actions, layer editor and presets. Captures use the actual framebuffer.
The fixture also checks the in-world Play browser guard, unmodified v1 → v2
selection migration, previewing Plastic before applying it, and Default reset.
The tab follow-up repeats this matrix using the original front-end silhouettes,
Plastic material colors and corrected nine-grid corner limits.

An actual dedicated Forge server accepted a vanilla 1.11.2 protocol client with
the new compatibility add-on. That client opened `minecraft:crafting_table`
and received no Legacy Console channel. The tested server entrypoint and compatibility transformer bytecode match
the final release; the follow-up changes client tab rendering and pack resources.
Neither production JAR includes the private menu fixture or Minecraft classes.

Evidence: [native menu report](docs/validation/1.14.1/native-menus.json),
[release byte checks](docs/validation/1.14.1/artifact-checks.json),
[vanilla connection](docs/validation/1.14.1/vanilla-client.json), and
[menu provenance/adaptations](docs/PS4-155-MENUS.md).

The native pass uses Mesa software OpenGL without OptiFine or a physical
controller. It verifies layout/reloads and the existing input routing, not
hardware-specific controller behavior or a new OptiFine G5 audit.

## Previous 1.13.7 structure validation

Java 8 and Forge 13.20.1.2588 pass **327 mod tests and 26 compatibility add-on
tests**. The new checks cover every village factory's bytecode, both faces of
the finite boundary, normal Java collision behavior outside console bounds,
and candidate counts/coordinates from 32 complete native village/temple grids.

The original PS4 1.55 geometry routines match the real transformed Minecraft
classes in 347 village graphs (3,693 pieces), comparing class, full constructor
bounding box, facing, depth and list order. The sample spans five seeds, four
world sizes and three biome scales. All 287 desert temple, jungle temple and
witch-hut footprints/orientations also match. The native harness receives the
port's biome samples, so this isolates structure geometry rather than proving
independent terrain/biome parity.

The production release JAR and Join Compatibility 1.3.12 ran on a dedicated
Forge server. WUBZY/Classic/Small generated the previously rejected village at
chunk (-27, 18), with four pieces. Seed 9/Large/Small generated the border
village at (-16, -158), with 28 pieces. Both populated real structure blocks;
saved piece classes, horizontal coordinates, facings, depths and dimensions
matched the native oracle. No test fixture is included in either release JAR.

See [the source comparison, reproduction commands and limits](docs/PS4-155-VILLAGE-TEMPLE-AUDIT.md)
and [the machine-readable results](docs/validation/1.13.7/structure-audit.json).
A follow-up native comparison passes 720 controlled ground-height/clip cases
for the unchanged village-average and temple-offset routines. A local body
trace also matches 14 default/neutral-palette building instances in local
positions and block registry names, subject to the explicit source-water and
foundation-order normalizations in the audit. This does not compare every
block-state property or biome material palette. Final terrain-derived Y
coordinates have not been compared against a PS4 save. No runtime or biome
changes were needed for these follow-up checks.

## Earlier release validation

# Legacy Console 1.13.6 validation

Java 8 and Forge 13.20.1.2588 pass 323 mod tests and 25 compatibility add-on
tests. The HUD tests compare all three scale stops against the PS4 1.55 FUI
matrices at 720p, 1080p, 1440p and 2160p. Potion-label tests cover II, IV, V,
X and higher custom levels; the add-on tests include exact matching and
mismatched Legacy Console versions.

A production Forge client received actual Minecraft-format multicast LAN
announcements. With a saved server already in `servers.dat`, a newly opened
Play screen discovered and rendered the LAN world directly beneath it.
The actual Add Server editor also saved a server and returned to a list
containing both saved and LAN rows. No LAN row was injected by the fixture.

The renderer was captured at each of the twelve resolution/size combinations
with native water detection, reduced air and sixteen absorption points.
Separate captures covered four absorption points, a half heart, and surfacing
with air restored to 300. The air row disappears on surfacing; there is no
later-version air recovery animation. Diamond armour remains above the gold
row at each size, confirmed in additional 1080p captures. An inventory capture displayed
Regeneration IV instead of a translation key. The fixture sets player state
for these rendering checks; it does not verify eating an apple or supply HUD
drawing code.

A matching modded client joined a dedicated server running Legacy Console
1.13.6 and Join Compatibility 1.3.11. A separate vanilla 1.11.2 protocol
connection joined, opened a native crafting table and received no Legacy
Console custom packets. The private test fixture is absent from release JARs.

Source provenance and remaining HUD fallbacks are documented in
[the PS4 1.55 HUD reference](docs/PS4-155-HUD.md).

## Earlier release validation

# Legacy Console 1.13.5 validation

The Java 8 build passes 322 mod tests and 24 compatibility add-on tests. New checks cover the actual Minecraft class transformations, native PS4 feature-cell vectors and room ordering, independent mansion random states, and igloo rotation and basement serialization.

A dedicated Forge 13.20.1.2588 server generated a fresh Legacy Large world with Small biomes and seed WUBZY (82944867). The located mineshaft, village, stronghold, desert pyramid, monument and mansion all generated structure blocks. Three snowy igloos sampled terrain at Y 63, 70 and 63. All 39 floor blocks in each had solid support underneath. The mansion had 2,330 foundation columns extending to ground. The monument's base was Y 39 and its room graph matched after serialization and reconstruction. A fossil sample contained 24 bone blocks at Y 44–47.

A Small-world smoke test also generated all six structure families and rebuilt the monument graph after reload. The server generated a random seed because Minecraft treats a numeric zero in server.properties as a request for a random seed. The saved test seed was 125357752685706514.

A Classic world with seed 9 generated the swamp hut at chunk (3, 7). Its stilts followed the native downward air/water fill rule. The same world generated a mineshaft, village and stronghold, and correctly reported no eligible monument or mansion.

A vanilla Minecraft 1.11.2 protocol connection joined a server with Legacy Console 1.13.5 and Legacy Join Compatibility 1.3.10, opened a native crafting table and received no Legacy Console packets. The add-on tests require exact version matches for modded clients.

The source and native harness are described in [the PS4 1.55 reference notes](docs/PS4-155-STRUCTURES.md). Sampled placement, vertical support and serialization checks pass. Complete PS4 seed and block-for-block structure parity remain unverified.

## Earlier release validation

# Legacy Console 1.13.4 validation

Java 8 and Forge 13.20.1.2588 pass 317 mod tests and 23 compatibility add-on
tests. The movement tests cover the PS4 dead zone at the first signed integer
step, the 0.8 sprint threshold, independent boat steering and thrust, and the
separate radial inputs used by menus and the camera.

On a dedicated Forge server, simulated raw stick input started a sprint with a
forward double tap and kept the player straight through slight sideways drift.
A full-travel 30° tilt sustained sprinting. At 32° the player walked with lateral
input. Turning Legacy Movement off restored radial movement. The same client
rowed a boat forward and back without turning through small sideways
deflections, then steered to each side with one paddle. These checks exercise
the release JAR with simulated controller data.

The matching client joined with Legacy Join Compatibility 1.3.9 on the
server. A separate vanilla 1.11.2 protocol connection reached the play state.

## Earlier release validation

# Legacy Console 1.13.3 validation

Java 8 and Forge 13.20.1.2588 pass 314 mod tests and 22 add-on tests.
On a dedicated server at night, a nearby zombie caused one localized bed
warning in chat per interaction with either HUD setting. The existing action-bar
message stayed in place. The daytime warning also went to chat. A vanilla 1.11.2
connection and a matching Legacy Console 1.13.3 client joined with the 1.3.8
add-on on the server and opened their respective crafting menus.

## Earlier release validation

# Legacy Console 1.13.2 validation

Java 8 and Forge 13.20.1.2588 pass 313 main mod tests and 21 compatibility
add-on tests. The new cases cover the 1.11.2 daytime bed translation key and
action-bar packet type, plus the add-on's handshake for 1.13.2.

On a local dedicated Forge server, two real daytime bed interactions each
produced one localized chat entry with the Console HUD on and off. The
previous action-bar text remained visible. Sleeping at night entered the
sleep screen without adding a daytime warning.

The server ran Legacy Console 1.13.2 and Legacy Join Compatibility 1.3.7.
A client using the vanilla 1.11.2 protocol joined and opened a native crafting
table. A matching Legacy Console client joined with no add-on installed on the
client and opened the console crafting menu.

## Earlier release validation

# Legacy Console 1.13.1 validation

**311 automated tests pass** on Java 8 and Forge 13.20.1.2588. New checks port
the 1.17.1 full-width chat-strip math and sleep-announcement rules/strings.
Native bytecode checks verify that the mount-hint redirect is confined to the
passenger packet, sleeping flags still update before announcements, and the
native loader corrects its final image immediately before its window swap.
Existing HUD, controller, menu, loading and world tests remain in the suite.

The focused production-client fixture uses Forge 13.20.1.2588, OptiFine G5 and
the supplied LCE Look 1.1.3. Its final-presentation probe reproduces the gamma
mismatch in the published 1.13.0 JAR. In 1.13.1 it compares normal menus with
native loading at gamma 0, 50 and 100, then native and GUI loading while a
world exists but shader delegation is pending. It also samples actual
entering-level window presentations. This extends 1.13.0's raw-canvas color
test to include the display-gamma pass and actual window-swap boundary.

Native passenger packets test horse, donkey and mule hint suppression while
unrelated overlays remain intact. Native bed entry, wake requests and world
sleeping-flag updates exercise the exact self/other-player messages, spectators,
duplicate suppression and silent all-asleep transitions without replacing the
native sleeping flag. Message strips are checked at both framebuffer edges
across six resolutions, two chat scales and two chat widths with the sleeping
screen open. The report records measured comparisons and packet contents.

Source hashes/adaptations are in `MESSAGE-PRESENTATION-1131-REFERENCE.json`;
final results, original captures and production-JAR hashes are in
`docs/validation/1.13.1`. The optional private fixture is in
`tools/integration/presentation-qa` and is excluded from the production JAR.
Its panorama clock/day selection is fixed for reproducible pixel comparisons,
and it stages the pending-delegation state explicitly. Chat-edge measurements
repeat a captured server message to keep its normal opacity and use a flat
underlay before the real chat render. A final fresh native bed entry supplies
the actual-world capture. Large framebuffers are read
from Minecraft's FBO rather than the smaller desktop window.

These are software OpenGL tests with one actual client and two server-side
player identities whose native chat packets are captured. They do not verify
independent remote clients or physical PS4, controller, 4K or Retina hardware.
The earlier 1.13.0 HUD/riding and 1.12.1 world/loading checks remain below.

## Earlier release validation

# Legacy Console 1.13.0 validation

**302 automated tests pass** on Java 8 and Forge 13.20.1.2588. New coverage
ports the source information-layout and horse-navigation fixtures, checks all
HUD presets and display profiles, and verifies selected-item identity, subtype,
name, enchantment, count and durability behavior. Source stick-click placement
and Xbox 360 glyph sizing are checked. Loading hooks, including the native
server-wait replacement and full-frame rendering scope, pass bytecode stack
verification. Existing world-generation and menu tests remain in the suite.

The production client uses Forge 13.20.1.2588, Java 8, OptiFine 1.11.2 HD U G5,
shaders OFF and the supplied LCE Look 1.1.3. The HUD matrix covers on-foot,
horse, donkey and mule states at all three HUD sizes and six framebuffers:
1280x720, 1920x1080, 2560x1440, 3840x2160, 1440x1080 (4:3) and 3024x1964.
Native checks exercise equipment and cargo transactions, riding inventory,
jump charging/release, dismounting, and popup expiry without resets on wear.
Loading timing is observed through the native renderer during actual Classic /
Small Biomes / seed `TNT` creation. Fixed-time panorama comparisons check exact
RGB agreement under neutral versus world fog, lighting, lightmap and sRGB
state, including LCE Look. The report records the measured results.

`HUD-RIDING-1130-REFERENCE.json` pins the 1.17.1 source commit, code/asset hashes
and 1.11.2 adaptations. Final results, the tested production-JAR hash and
representative captures are in `docs/validation/1.13.0`. The optional fixture
in `tools/integration/hud-riding-qa` is excluded from production. Its private
poll shim supplies button states to the real controller tick; the production
control decisions, native key processing, menus and server transactions run
unchanged. It waits for the normal menu cooldown before sending a new press.

These are software OpenGL framebuffer checks on Linux, with simulated
controller input. Physical PS4, controller, 4K and Retina hardware and remote
multiplayer are unverified. Popup time is held during layout captures only;
separate live ticks check expiry and wear behavior. The earlier 1.12.1 world,
menu, loading-message and pause-background validation remains documented below.

## Earlier release validation

# Legacy Console 1.12.1 validation

**286 automated tests pass** on Java 8 and Forge 13.20.1.2588. New regression
coverage decodes the supplied log's packed pumpkin value, runs the actual
translated pumpkin feature through the native block adapter for all four
facings, and retains rejection of unsupported later block IDs. Loading tests
were carried over from the 1.17.1 build: original asset hashes, connection
frames/opacity, uniform layout, startup random-key sorting, shared tip cursor,
seven-second timing, scene changes and wraparound. The native Forge progress,
OptiFine G5 reflective call shape, world-transition and resource-reload hooks
also pass bytecode stack verification. Existing world-generation tests remain
in the suite.

Production-client verification uses Forge 13.20.1.2588, Java 8, OptiFine
1.11.2 HD U G5, shaders OFF and the supplied LCE Look 1.1.3 pack. It covers:

- Classic / Small Biomes / text seed `TNT`, including seed conversion to 83226,
  populated-world play and save/reload with the same generator settings.
- The supplied crash log's seed -8428197595225861141 with Large / Medium,
  including the reported extra chunk coordinates. Forced pumpkin placements
  are covered separately by the native-registry unit regression.
- Classic / Small / blank seed through the actual Create button and balanced
  seed search, then saving/reloading the chosen seed.
- PS4 panorama on main-menu Help & Options, Settings, Graphics, Create,
  World Options, Play, Join and Load; live game behind day/night pause menus.
- Real entering/saving/resource-reload callbacks and native spawn-area progress.
  An accepted loopback TCP connection tests native Cancel Join and return to
  its original parent. A native GuiScreenWorking completion retires normally.
- Loading layouts at 1280x720, 1920x1080, 2560x1440, 3840x2160, 1440x1080
  (4:3), and 3024x1964, with OpenGL errors checked at capture.

The final report, production-JAR SHA-256 and representative captures are in
`docs/validation/1.12.1`. The optional fixture in
`tools/integration/regression-1121-qa` is excluded from the released mod.
These are software OpenGL framebuffer checks on a constrained Linux desktop,
not physical 4K/Retina, PS4, Mac or controller hardware tests. The join fixture
uses one client and a local pending-login socket, not independent remote
multiplayer clients. FoamFix from the supplied log was not part of this runtime
matrix; its separate parallel model-baking exception remains outside these
checks. Full PS4 1.55 seed parity remains unverified.

## Earlier release validation

# Legacy Console 1.12.0 validation

**264 automated tests pass** on Java 8 and Forge 13.20.1.2588. New coverage
checks native Legacy biome/chunk generation, supported pre-aquatic biomes at
all world sizes/scales, ocean continuation, fixed bounds, native level.dat
reading, seed zero, structure clipping and finite village locating, map grid
rounding, and verified map/border bytecode hooks. The common-code API-contract
scan excludes client-only Minecraft APIs. Inherited native PS4 fixtures compare
noise/math, surface, ores, trees, plant rules, lakes, dungeons, fluids and snow,
including ordered block probes/writes and subsequent RNG state.

The production JAR passes **14 native client cases** with Forge 13.20.1.2588,
OptiFine 1.11.2 HD U G5, and Java 8. Both options tabs render at 1280×720,
1920×1080, 2560×1440, 3840×2160, 1440×1080 (4:3), and 3024×1964 (16:10-like
MacBook framebuffer). Native world captures use shaders OFF and the supplied
LCE Look 1.1.3 loaded. No OpenGL errors were reported.

Native checks create a Classic seed-0 world, verify the console-selected
initial spawn, terrain/ores/trees, finite stronghold/village lookup and borders,
first-map scale and Classic blank margins, save/reload settings and map history,
and client border packets on travel to the Nether and back. Existing Java-world
options retain Superflat. Dimension transfers use a fixture teleporter rather
than testing portal collision, search or construction.

The packaged production JAR is byte-for-byte identical to the tested JAR;
`docs/validation/1.12.0/report.json` records its SHA-256 and checks. The optional
fixture is in `tools/integration/legacy-world-qa/` and is excluded from production.
These are software OpenGL framebuffer checks on a constrained Linux desktop;
physical 4K/Retina displays, PS4/Apple hardware and physical controllers remain
unverified. There is one native client, not an independent remote multiplayer
pair. Dedicated-server compatibility has an API-contract scan, not a new
standalone server-process smoke test.

The carried-over oracle data is from the newer pinned PS4 executable. The
mcps4155 inspection is recorded separately in `mcps4155-audit.md`. Native 1.11.2
structure pieces/templates, lighting and update physics remain adapters, and
**full PS4 1.55 seed parity is not established**.

## Earlier release validation

## Legacy Console 1.11.0 validation

227 automated tests pass on Java 8 and Forge 13.20.1.2588. New coverage checks
host permission boundaries, rejected self-promotion and unknown actions,
per-world Online Game persistence, native map copying with every supported
blank-map count in both crafting grids, stable color slots, off-map colors,
packet snapshot ownership, name-tag bounds, original panorama timing, and
read-only spawn-egg/flint availability. Bytecode verification covers the map,
name-tag and exhaustion hooks. The dedicated-server API-contract scan passes.

The production JAR passes 60 menu/world-render cases at six framebuffer/UI-size
profiles, plus two focused 1440p world-render cases with shaders OFF and the
supplied LCE Look 1.1.3 actually loaded. Forge 13.20.1.2588 and OptiFine G5 are
used throughout. The native server checks exercise day/night, world/player
spawn, weather, difficulty, game modes, build restrictions, flight grants and
self-toggle, exhaustion, invisibility, teleport directions, rejected guest
changes, and read-only snapshots. Actual death/immediate respawn leaves the
connection attached to the living replacement player. Native player-color and
map packets reach the client with matching decoration order. The focused world
checks exercise the production name-label hook and OptiFine's untextured pass;
the green off-map marker and green name-tag border were visually reviewed.
No OpenGL errors were reported by these checks.

The packaged production JAR is byte-for-byte identical to the tested JAR.
Results, its SHA-256, and representative original captures are recorded in
`docs/validation/1.11.0/`. The optional private fixture is included under
`tools/integration/ps4-features-qa/`; it is excluded from the production JAR.

These are software OpenGL framebuffer tests. The desktop constrains its actual
window; this is not physical PS4, controller, 4K-monitor or Apple hardware testing.
A Forge FakePlayer supplies the second server identity, rather than a second
independent client. Host action fixtures invoke the same validated server service
as the network handler; menu polling and map/player-color packets traverse the
native connection. Native crafting transactions also have separate automated tests.

The 1.10.1 validation below remains applicable to the previously ported menus.

# Legacy Console 1.10.1 validation

201 automated tests pass on Java 8 and Forge 13.20.1.2588. New checks compare
1.55 crafting families, the original diamond-before-gold tool matrix, special-page
exclusion, creative TabSpec ordering, all seven offer-frame centers, glyph-relative
HTML padding and synchronized furnace progress. Existing native transactions,
controller behavior and dedicated-server API-contract checks remain covered.

The 132-case production-client matrix exercises 22 menu contexts at six framebuffer
profiles with OptiFine 1.11.2 HD U G5, both shaders OFF and LCE Look 1.1.3. All 258
wildcard ingredient alternatives resolve to concrete models, and the complete
ingredient scan reports no missing models. Slot bounds, framebuffer dimensions,
shader state, transparency and OpenGL errors are checked.

Visual review found untranslated furnace captions after the matrix; the original
Ingredient/Fuel labels were added and six focused furnace cases rerun. Six final
trading cases exercise both ends of the row, with the pointer deliberately over
inventory items: no tooltip events occur, no free controller cursor is exposed,
and the selector is at source position (134,96) or (614,96). The original 108x108
frame stays centered on its 80x80 cell. Trading HTML uses the recovered 0.8/1.0
panel growth and 0.35/0.5 glyph-relative insets, with Java's eight-unit glyph quad.

The final tested production JAR is byte-for-byte identical to the packaged release;
the private QA mod is excluded. Machine-readable results are in
`docs/validation/1.10.1/`. The native catalogue extractor reproduces its checked-in
JSON byte-for-byte from the pinned executable. This does not claim complete
creative-catalog parity: computed subtype/NBT entries retain registered Java
variants, and Java-only items remain available.

These are software OpenGL framebuffer tests, not physical PS4, controller, 4K-monitor
or Apple hardware tests. The desktop limits its actual window. Menu fixtures use
synchronized-field inventories rather than live server clicks for every control.
The earlier seven-resolution/three-stop matrix is retained below. The optional
fixture accepts `-Dlegacyqa.only=12` for trading or `18` for furnace and
`-Dlegacyqa.output=...` for its report directory.

The website preview relay remains unavailable; local link/file integrity and the
native hosting deployment result verify publication, without claiming browser QA.

## Previous 1.10.0 validation


193 automated tests pass on Java 8 and Forge 13.20.1.2588. The additional
coverage compares every supported original PS4 banner row against Minecraft
1.11.2's actual dynamic recipe at three colors, checks native banner metadata,
validates atomic multi-layer costs and missing-material/invalid-layer rejection,
and checks empty, locked and full slot prompts. Bytecode verification covers
both Forge quad coloring and the vanilla fallback for scoped item opacity.
The earlier native crafting, trading, recipe allocation, controller, layout,
world-policy and dedicated-server API-contract tests also pass.

420 production-client render cases pass with the supplied OptiFine G5 and
LCE Look 1.1.3. The initial 312-case matrix covers thirteen menu contexts at all
three console UI sizes across 720p, 1080p, 1440p, 4K, 4:3, 16:10 and
3024×1964 profiles. The final 108 cases additionally exercise the PS4 hover
panel, description/ingredient modes, R2 description popup, inline armor icon,
inventory effects, and measured item transparency. Both shaders OFF and an
actually loaded LCE Look pack are checked. The measured transparency ratio is
0.5191 versus the original 16/31 (0.5161), within framebuffer quantization.
No OpenGL errors were reported by these render checks.

The cloud desktop constrains its actual window. Larger requested resolutions
are rendered in Minecraft's real framebuffers, with their dimensions and slot
bounds asserted and the original framebuffer images captured. These are not
physical 4K monitor or Apple hardware tests. Controllers and PS4 hardware were
not exercised; original PS4 behavior is checked through the pinned scene data,
native disassembly and the prior audited Java translations. Render fixtures
use synchronized-field inventories; they do not claim a live server click test
for every workstation button. Automated tests exercise the server transaction
implementations and reject client-only common-code API calls.

Machine-readable cases and limits are in `docs/validation/1.10.0/`. The optional
integration fixture source is under `tools/integration/ps4-menu-qa/` and is not
included in the production mod. Original reference hashes and target API
adaptations are in `PS4-MENUS-REFERENCE.json`.

The website preview relay was unavailable (`timed out waiting for relay
readiness`). Static local link/file integrity and the hosted deployment result
are verified; no browser layout pass is claimed for the new download page.

## Previous 1.9.6 validation

# Legacy Console 1.9.6 validation

188 automated tests pass. New data checks cover reversed layer storage, metadata,
reordering, height-overflow rejection without partial changes, biome/feature
roundtrips and isolated drafts. World-policy tests cover native Hardcore locks,
persisted Survival difficulty/fire rules and version 1 migration without changing
original provenance. The optional 1.3.6 add-on retains 20 tests, extended to 1.9.6.

The release adds two unchanged original keyboard outline bitmaps, for 636 source
assets. Every previous asset and shaderpack 1.1.3 remain unchanged. Native tests
use the production Forge/OptiFine G5 client, software OpenGL and a development
SDL fixture; physical controller hardware is not exercised.

Native 1440p checks pass for controller Shift/Symbols/Space/Delete and real name
entry; source key face/outline pixels; centered world-option tabs, one Superflat
toggle, normal-height terrain control and 15-unit game-option rows; tab focus;
layer add/edit/delete/reorder, metadata and height; preset/code application;
biome/properties; and actual generation of four red-wool layers above dirt/bedrock.

Hardcore is created, saved and reloaded at Hard with Survival, cheats off and
locked launch/host controls. A player command cannot enable Creative. Native
death allows only spectating, which survives saving/reloading without restoring
Survival. A separate Survival world captures Easy before world load and retains
Easy and locked host controls after reload. The final picker keeps all grid
frames on its last page; its last valid row can reach the height control. The
720p checks cover these layouts and canceling an unfinished layer edit. The
final production client joins dedicated Forge with add-on 1.3.6, then both client
and server shut down normally. The final selector navigation change leaves the
1440p-tested world policy and generator/editor model classes unchanged.

## Previous 1.9.5 validation

# Legacy Console 1.9.5 validation

181 mod tests and 20 optional 1.3.5 add-on tests pass. The supported-version
fixture now includes 1.9.5, preserving mixed unmodded clients, matching console
clients, mismatched rejection and unchanged client-side server validation.
The release adds six original bitmaps, for 634 source assets in total. Every
pre-existing artwork file remains unchanged. Shaderpack 1.1.3 is unchanged.

The new importer verifies lossless SD/HD bitmap pixels and records label colors
and full button timelines from the original pinned SWFs. Native validation uses
production Forge/OptiFine G5, software OpenGL and an SDL fixture; physical
controller hardware is not exercised. Pixel comparisons disable display Gamma
so source image RGB can be compared directly. Source RGB is the reference;
Gamma changes the final displayed colors when enabled.

Native checks pass at 1280×720 and 2560×1440. Neutral controller startup retains
focus and hides the cursor. Main, Help & Options, settings, native OptiFine
wrappers, server editor and in-game pause screens use the source renderer.
Checked border/face bands match the original nearest-sampled SD/HD textures;
software-GL texel-boundary differences stay below 1.2%, with source RGB retained.
Normal/selected/disabled label pixels are white/yellow/204-gray. Standard menu
buttons remain 225×20. A final-JAR client joins dedicated Forge with the updated
1.3.5 add-on, then both client and server shut down normally. The two gamma
implementation classes are byte-identical to 1.9.4; no shaderpack rebuild is needed.

## Previous 1.9.4 validation

# Legacy Console 1.9.4 validation

181 automated tests pass; the optional 1.3.4 add-on has 20 passing tests.
Input regression checks advance the countdown by presented frames, keep it
independent of game ticks, preserve held-confirm protection and reset on world
change. Gamma tests compare all 101 slider values with the inspected renderer
operations. The optional G5 hook retains original macros and other methods;
without OptiFine it remains inert without an OpenGL context.

Native production checks cover white field text in create/world/server forms,
controller keyboard entry and persistence of actual server names/addresses.
Menu transitions are traced frame by frame: movement resumes after the source
countdown, while held Resume cannot jump. Fresh confirm after release works; the same
unchanged held-confirm latch protects sign Done as covered in earlier checks.
Gamma 0/50/100 changes actual title/menu/HUD pixels using the source transfer;
the selected pack's live option drives it. Shaders OFF restores ordinary menu
colors. The new pack compiles in standalone and companion-mod paths; world,
held-map, lightmap and fog checks retain the previous release's behavior.
Native checks use OptiFine G5, software OpenGL and the development SDL fixture;
physical controller hardware is not exercised. Both production JARs start and
stop normally on dedicated Forge. All 628 original source assets are unchanged.

## Previous 1.9.3 validation

# Legacy Console 1.9.3 validation

176 automated tests pass; the optional 1.3.3 add-on has 19 passing tests.
The frame regression now checks equal original 12-pixel top/bottom insets at
720p, 1080p, 1440p and 4K, including small manual GUI canvases. The original
full source frame geometry is retained separately in provenance. Existing
source geometry, fade, navigation, checkbox and gameplay tests remain intact.

Native production-JAR checks at 1280×720 and 2560×1440 compare row pixels
against the actual SD/HD ListButton_Norm texture, confirming no extra dimming.
Panel pixels retain the original active/inactive fade over the gray backing.
The rendered top/bottom frame spacing is checked, with no empty storage-meter
footer. Column changes, Create/Load/Join Options callbacks and cursor hiding
pass. The final client also joins a local Forge server with the new add-on;
both production JARs shut down normally. All 628 source assets, including the
blue-highlight pixels, remain unchanged. LCE Look 1.1.2 is unchanged.

Native checks use uploaded OptiFine G5, software OpenGL and the development
SDL fixture; physical controller hardware is not exercised. The previous
native evidence below covers unchanged settings and gameplay behavior.

## Previous 1.9.2 validation

# Legacy Console 1.9.2 validation

176 automated tests pass; the optional 1.3.2 add-on has 18 passing tests.
The new source-layer regression checks the unnamed depth-one FJ_Panel9Grid,
its SD/HD matrix-derived bounds, containment of both recessed children and
visibility at native and small manual GUI scales. Existing navigation,
checkbox, gameplay, input and source-layout tests remain in the suite.

Native production-JAR checks at 1280×720 and 2560×1440 render both columns
and switch focus in each direction. Pixel samples verify the original gray
backing, opaque active recess and half-alpha inactive recess over that backing;
the gap and margins never expose the panorama. Screenshots are inspected for
the original raised corners/bevels, titles, rows and footer placement. Create,
load and Join Options navigation remain functional. All 628 source assets,
including the existing blue-highlight bytes, remain unchanged. Only scene-data
extraction and Play Game composition change; no new images are introduced.

Both production main/add-on JARs start and stop normally on dedicated Forge
13.20.1.2588. The exact-version whitelist retains older releases. The prior
1.9.1 real-server joins and mixed-height checkbox evidence below cover those
unchanged behaviors. Native checks use OptiFine G5, software OpenGL and a
development SDL fixture; physical controller hardware is not exercised.
LCE Look 1.1.2 is unchanged.

## Previous 1.9.1 validation

# Legacy Console 1.9.1 validation

175 automated tests pass on Java 8 / Minecraft 1.11.2 / Forge 13.20.1.2588.
New checks compare SD/HD Play Game placements, list rows and panel fade endpoints
with the original SWFs at 720p, 1080p, 1440p and 4K. Small manual GUI canvases
keep both panels inside the screen. Pure navigation tests cover Create first,
empty Join, bounded edges, independent selections and source page scrolling.
Mixed-height layout tests cover both original checkbox pitches, focused-row
visibility and non-overlapping hit areas/footer throughout long settings lists.
The optional 1.3.1 add-on has 17 passing transformer tests.

Native production-JAR checks run at 2560×1440 with uploaded OptiFine G5,
software OpenGL and the development SDL controller fixture. Create, saved-world
setup and world options open from the left list. Five-row scrolling, list bounds,
column memory and controller cursor hiding pass. Triangle opens Join Options;
controller-accessible keyboard entry saves a real name/address in servers.dat.
The right-hand entry opens server options and joins the loopback-only production
Forge server running main 1.9.1 and add-on 1.3.1. The client has no add-on;
FML negotiation and normal disconnect back to the Join list succeed.

Options checkboxes have 12-pixel height and a 15-pixel pitch; User Interface
checkboxes use 18. Skin parts and OptiFine Animations also use the 15-pixel
pitch. Native checkbox callbacks toggle and restore their underlying settings.
All mixed-height rows remain reachable, with no footer overlap. Regular buttons
retain 225×20 geometry. Existing blue highlight artwork and all 622 previously
verified source images/recordings/text resources are unchanged. Six original
SD/HD list/arrow images bring the verified total to 628. All cited source,
scene-data and decoded-pixel hashes are checked. LCE Look 1.1.2 is unchanged.

Final native 1280×720 checks use the original SD scene and skin: both panels,
Create first, saved-server navigation, list paging and source checkbox pitches
remain aligned. The neutral detected controller starts focused with the native
cursor hidden. Both final production JARs start and stop normally on dedicated
Forge. Native fixtures verify software input behavior, not physical controller
hardware, and software OpenGL does not replace a hardware rendering check.

The earlier 1.9.0 native evidence below covers unchanged input buffering,
contextual prompts, inventory splitting, HUD sizes and world/pack setup.

## Previous 1.9.0 validation

# Legacy Console 1.9.0 validation

168 automated tests pass on Java 8 / Minecraft 1.11.2 / Forge 13.20.1.2588.
New tests compare all three HUD roots/scales and world-control positions with
the extracted original SWF measurements, cover chest Open/workstation Use and
special block labels, and keep checkbox presentation opt-in for actual binary
options. The existing input-buffer, crafting, map, sound and transformer tests
remain in the suite. The optional 1.3.0 add-on has 16 passing transformer tests.

Native 2560x1440 production-JAR checks use the uploaded OptiFine G5, software
OpenGL and the development SDL controller fixture. Nine temporary installed
Java packs exercise horizontal scrolling and their real pack.png icons:
left/right only previews, controller confirm applies that exact entry through
Minecraft's repository, and Default restores the native default resources.
The sidebar displays the correct pack immediately on first entry. No test
packs or controller fixture classes are included in the distributable JAR.

Create/load and More Options render original LCE panels, fields and tabs.
Native mode selection, difficulty limits, seed keyboard editing, Superflat,
Bonus Chest and Fire Spreads callbacks pass. A new world actually starts with
seed 12345, the native flat generator, Survival, cheats off and doFireTick false;
the saved level.dat and origin data confirm those settings. Reopening it keeps
game mode and Host Privileges locked, including mouse attempts on disabled rows.

Gameplay checks show Open/Mine for chests, Use/Mine for crafting tables,
furnaces, anvils, enchanting tables and brewing stands, Mine for stone, and no
Mine for Survival bedrock. Held fishing rods show Use, snowballs Throw,
potions Drink, and an actively drawn bow Release. A real server-owned sign
edit sends exactly one sign update: holding Cross on Done leaves the player
grounded with jump input false, while a fresh press after release jumps.

Actual inventory transactions split 32 stone into 16/16, then place one while
retaining 15 on the cursor. Square never opens crafting. Inventory/chest to
pause transitions keep pointer mode off and the native cursor hidden. All three
HUD sizes are selected through the actual settings slider and rendered with
aligned items/status bars/crosshairs; normal is restored afterward. Gameplay
glyph padding is unchanged. OptiFine's binary VBO callback toggles and restores
its native setting; shader Old Lighting/Old Hand Light remain multi-choice
controls. Binary shader-pack controls additionally require two native values.

The final build also runs at 1280x720 with OptiFine G5 and the unchanged LCE
Look 1.1.2 enabled. SD widgets, installed-pack scrolling, the first-entry sidebar
and HUD rendering pass. A neutral detected controller starts with the first
title button focused and the native cursor hidden; HUD size survives restart.
The actual shader-option checkboxes toggle LCE Lightmap and Radial Fog through
OptiFine's callbacks and restore the source defaults afterward. Default/On/Off
and profile controls retain their native multiple-choice presentation.

Both production JARs start and stop normally on dedicated Forge. The old 579
assets remain unchanged; 43 original widget images bring the verified total to
622. Scene/string data and every cited source hash are also checked. The shader
ZIP remains LCE Look 1.1.2, byte-for-byte unchanged. Native controller fixtures
verify software behavior, not physical PlayStation/Xbox hardware or speakers.

## Previous 1.8.4 validation

# Legacy Console 1.8.4 validation

161 automated tests pass on Java 8 / Minecraft 1.11.2 / Forge 13.20.1.2588.
Three transition regressions cover immediate pointer retirement without waiting
for a controller tick, repeated transitions into pause, and preserving mouse
input mode. The pointer draw also requires the initialized, current container.

A development-only observer records the real screen transition, first-frame
pointer state, pointer sprite draws and native cursor ownership. Controller
state is supplied through the existing SDL fixture; no physical controller was
available. The rendering environment uses software OpenGL and null audio.
Three inventory → gameplay → pause and three chest → gameplay → pause cycles
pass in the production 1.8.4 JAR with OptiFine G5 at 2560×1440. The 1.8.3
baseline records nine pause openings with stale pointer mode immediately after
the native screen change. The fixed build records zero stale transitions and
zero pointer sprite draws over pause, across 52 observed pause draws. Native
cursor ownership remains hidden under controller input. A real mouse move
restores the desktop cursor, and controller navigation hides it again. Startup
is hidden with the neutral controller; the world saves and exits normally.

The software renderer batches multiple ticks between some frames: the baseline
reproduces stale first-frame state rather than an actually presented flashing
frame. The fix clears that state before any draw can occur. This is not a
physical Windows/controller hardware test.

The final main 1.8.4 and optional add-on 1.2.4 also start and stop normally on a
dedicated Forge server. Fifteen add-on transformer tests retain missing-client
acceptance and matching console versions. All 579 source assets are unchanged;
only ControllerCursor and ControllerMenus bytecode differs from 1.8.3 after
the version constant is normalized. Earlier music, shader and UI validation
below is retained for their unchanged code.

## Previous 1.8.3 validation

# Legacy Console 1.8.3 validation

158 automated tests pass on Java 8 / Minecraft 1.11.2 / Forge 13.20.1.2588.
New coverage verifies that only the current owned music instance skips pause,
including another sound with the same ID/category, native stopped-sound behavior,
and disabled/uninitialized console music. The ASM tests verify both development
and production SRG pause hooks against the actual SoundManager structure, with
its native pause/resume/channel bookkeeping retained. Compatibility 1.2.3 has
14 passing transformer tests. The startup reload policy also preserves queued
streams while retaining ordinary reloads after intro, without music, and when
console music is disabled; both MCP/SRG sound-handler hooks verify.

Startup checks cover Forge's shared splash with OptiFine G5 and the main-thread
fallback without OptiFine. Actual native playback begins while the rating card
is displayed. The same stream UUID/source and instance continue through Mojang,
4J, the main menu and the transition checks. The fallback allows sound-engine
initialization during its intro and renders any remaining timed frames at
finish; both paths retain the opaque 4J hold and hidden cursor. Sound definitions
still refresh during startup, but the active engine survives. Ordinary later
reloads retain the native engine reset.

The original 1.8.2 production JAR reproduces the reported sequence: actual
OpenAL state changes from PLAYING to PAUSED on pause, remains PAUSED at title,
and returns to PLAYING on world reentry. Its playback clock stays stationary
in pause/title. Identical MusicRecord identity alone did not catch this issue
in the earlier transition checks.

Native 1440p OptiFine G5 checks of the final production JAR inspect the stream's
UUID, native OpenAL source, PLAYING/PAUSED state and advancing playback clock.
The same stream advances through menu → world → pause → title → world. A native
looping world effect pauses independently; leaving the world stops it and clears
its queued resume entries. Relative music volume updates while paused. A forced
end through the native sound handler exercises completion and the existing
playlist delay/next-track path while the world remains paused. The test world
saves and the client exits normally. The production main/add-on JARs also start
and stop normally on a dedicated Forge server.

All 579 source assets, every sound recording, and shaderpack LCE Look 1.1.1 are
byte-identical to 1.8.2. Prior scaling, startup, UI and network evidence below is
retained; those unaffected features were not all rerun. SDL input is simulated,
OpenGL is software-rendered and OpenAL uses null output. Physical audio hardware
and controllers were unavailable.

## Previous 1.8.2 validation

# Legacy Console 1.8.2 validation

152 automated tests pass on Java 8 / Minecraft 1.11.2 / Forge 13.20.1.2588.
The new regressions verify the real PS4 recording ends at zero, all samples
before its final 32 frames remain identical, and the final local discontinuity
falls from 112 PCM units to at most 6. Whole, streamed and mixed reads produce
identical output; no ramp is applied at intermediate chunk boundaries. Existing
coverage verifies the raw source hash, duration, native rate, equal left/right
channels and unchanged output for the other five effects and ordinary OGGs.
The optional compatibility add-on has 13 passing tests.

A native 1440p OptiFine G5 client uses the production reobfuscated JAR, simulated
SDL input and OpenAL null output. Checks inspect the actual sound-library PCM
buffer and native OpenAL size/rate/channel metadata, confirming the expected
centered stop-ramped output reaches OpenAL. Initial main/pause/crafting focus
remains silent; moving to a different choice dispatches one focus cue. The
isolated test world saves and exits normally. The final main/add-on JARs also
start and stop together on a dedicated Forge server.

All 579 source assets, including every sound recording, remain byte-identical
to 1.8.1. LCE-AUDIO.json adds the pinned Orbis Miles header reference and explains
the playback-only adaptation. Shaderpack LCE Look 1.1.1 is unchanged. Prior
startup, resolution, gameplay and network evidence below is retained; those
unaffected features were not all rerun for this audio change. Physical speakers
and controllers were unavailable; software buffer checks do not establish
perceived audio quality on the user's hardware.

## Previous 1.8.1 validation

# Legacy Console 1.8.1 validation

150 automated tests pass on Java 8 / Minecraft 1.11.2 / Forge 13.20.1.2588.
The focus cue PCM is pinned to the decoded active PS4 bank recording's SHA-256,
11,822-frame count, 44.1 kHz sample rate and native pitch bounds. Existing
centered playback tests still cover all six cues. New regressions cover silent
initial highlight/submenu entry, stable button IDs across redraw/rebuild,
controller-to-pointer changes, the held 4J logo and preservation of the fallback
intro-completion sentinel. The optional compatibility add-on has 12 tests.

Native checks use production classes with a development-only SDL input fixture,
actual keyboard/mouse events, software OpenGL and OpenAL null output. A test-only
loading delay holds the splash long enough to inspect its post-intro state;
this delay and all agent classes are excluded from the mod JAR. Both Forge's
shared-context splash with OptiFine G5 and its main-thread fallback without
OptiFine retain the original 4J image, full opacity and hidden loading cursor.
The normal finish/GL/cursor handoff then reaches the main menu. No progress
panorama or final-logo fade-out is shown.

The runtime checks count actual SoundHandler dispatches: initial main/pause,
personal/table crafting and submenu selection are silent; the separate opening
press cue still plays once for pause/crafting. Each controller/keyboard button
change produces one focus cue, wrapping included. Stationary redraws do not add
cues. A physical pointer entering another button produces one cue. The active
PS4 focus WAV loads into two native OpenAL channels with identical PCM samples.
GUI textures, blue/yellow highlights, logo assets and layout remain unchanged.

The main 1.8.1 and compatibility 1.2.1 production JARs start and stop together
on a dedicated Forge server. Network packets and crafting handlers are unchanged.
This fixes audio selection/dispatch and startup presentation; earlier scaling,
creative, minecart, music and shader validation below is retained evidence.
Physical sound hardware and controllers were not available.

## Previous 1.8.0 validation

# Legacy Console 1.8.0 validation

143 automated tests pass on Java 8, Minecraft 1.11.2 and Forge 13.20.1.2588.
New coverage includes all six LCE PCM waves, exact input/output samples and
centering, source cue levels/pitch ranges, the 22-track shared pool, bounded
heard-track retries and resets, source frame delays, the 60 Hz audio clock
at 20/60/240 Hz callers, paper-doll state timers, splash date selection,
five firework presets, exclusion of the later ominous banner, and the
world-load sound hook. A Forge event regression confirms that note-block
sounds in the RECORDS category do not take ownership of background music;
actual jukebox records do. The optional compatibility add-on has 11 tests.

Native checks use production reobfuscated classes with a development-only
raw SDL-state agent, actual keyboard/mouse input, software OpenGL and OpenAL's
null output device. The agent is excluded from production JAR classes.
At 1440p with the supplied OptiFine HD U G5, checks cover single pause/crafting
opening cues, successful crafting, 933 valid creative models including all
five firework presets and no ominous banner, cart boarding while holding Ride,
native stick movement, blocking R3/jump dismount, fresh L2 exit, and preserving
the same music instance across world load and exit. Crouch/flight paper-doll
renders and hiding the model in menus were checked.

Final resolution checks cover 1280x720 and 3840x2160 with G5, and 1920x1080
without OptiFine. All use the 640x360 logical canvas, neutral-controller startup
focus with the cursor hidden, original source splash text, animated player,
personal crafting and normally saved world exit. The no-OptiFine client exposes
12 ordinary Graphics settings with no shader controls. All six sound buffers
report two native OpenAL channels with identical left/right PCM samples.

The source's random 0..3599 audio-frame delay is retained. PS3/Orbis invoke it
from their presentation loop; the port uses a 60 Hz clock rather than treating
the old comment as a 20 Hz world timer. A native two-second sample advanced
120 source frames; random completion
delays stayed in the source range. Minecraft's installed track assets are
referenced. The original 579-source-asset provenance set now comprises 327
unchanged copies, 248 lossless bitmap exports, three decoded XMA waves and
one extracted loading-tip file. Re-running the LCE sound importer reproduced
the six waves, event definitions and audio provenance byte-for-byte. No
Legacy4J sound recording hashes remain among active packaged resources.

The main 1.8.0 and add-on 1.2.0 production JARs start and stop normally on a
dedicated server. Packet formats and server craft validation remain unchanged;
previous mixed-client network tests below are retained evidence. The shaderpack
remains byte-identical to LCE Look 1.1.1. Existing glyph/font/UI artwork, tab
geometry and blue/yellow menu highlights remain unchanged.

These are a Java adaptation of the cited C++ behaviors. Native 1.11 cart
physics are retained, and high resolutions scale the 1080p source layout.
Playback sample/layout checks do not establish physical speaker, controller,
monitor or GPU-driver behavior. Physical hardware was not available.

## Previous 1.7.3 validation

# Legacy Console 1.7.3 validation

124 automated tests pass on Java 8 / Forge 13.20.1.2588 / Minecraft 1.11.2.
Six added regression tests cover all native mipmap levels in both directions,
the optional G5 mipmap-type domain, 5% continuous brightness changes, exact G5
AA/AF value sets, and endpoint/zero-direction behavior. The compatibility
add-on has ten passing transformer tests, including the new 1.7.3 fixture.

The original 1.7.2 production JAR reproduces the reported problem: a right
press at Mipmap Type: Linear or Mipmap Levels: 1 leaves both values unchanged.
Its normalized 5% movement snaps back to the original discrete value.

The final production 1.7.3 JAR is checked in an isolated 1440p G5 client with
a development-only raw SDL-state agent and actual keyboard/mouse events. Native
checks cover every mipmap type/level in both directions, mouse track positions,
all native AA/AF steps, reopening settings with the chosen values, shader
compatibility messages, and the shader Gamma slider's change callback. A
separate client without OptiFine checks the ordinary Graphics mipmap control
and that optional OptiFine menus remain absent. Client instances exit normally.
The production add-on and main JAR are also checked at dedicated server startup.

The shaderpack and all 579 imported source assets remain byte-identical to
1.7.2. This release changes slider input/callbacks and version metadata. The
previous 720p/1080p/1440p/4K glyph-layout checks below are retained evidence;
they were not repeated for this settings change. Controller states are simulated
and rendering uses software OpenGL, not physical controller/GPU hardware.

## Previous 1.7.2 validation

# Legacy Console 1.7.2 validation

118 tests pass on Java 8, ForgeGradle 2.2, Minecraft 1.11.2 and Forge
13.20.1.2588. Eight added tests cover the original runtime bitmap metrics,
alpha-only upload, exact cell bearings and advances, actual visible-ink
centering for capitals and descenders across all glyph families/scales,
label-to-symbol gaps, source atlas/metrics agreement, fallback glyphs, the
three-state crafting panel cycle and prompts, and original description strings.

The new Mojangles7 PNG is copied byte-for-byte from the pinned LCE source.
All 578 previously imported assets remain unchanged. LCE-PROMPT-TEXT.json
records the new atlas, generated metric/description hashes and C++ references.

Native checks use the production reobfuscated JAR with the supplied OptiFine
1.11.2 HD U G5 and the development-only SDL-state agent, excluded from the
release. Each of PS4/DualSense, PS3, Xbox 360 and Xbox One is selected through
actual automatic controller-family detection. At 1280×720, 1920×1080,
2560×1440 and 3840×2160 the recorded rendered text ink centers match the
original glyph frame centers; visible gaps include the original letter bearing
and two-source-pixel TextField inset. Both personal and table crafting render
correctly. Square cycles Inventory → Description → Ingredients without crafting
or consuming items, Triangle does not filter, and a single Create consumes an
ingredient. Both real How to Play screens render through a development-only
screen-opening fixture. Client instances exit normally after returning to title.

The 1.1.2 compatibility add-on is tested with the final main JAR at dedicated
server startup and with nine transformer tests. Network and recipe validation
handlers are unchanged. These checks use simulated pad states and software
OpenGL; physical controllers and original console hardware were unavailable.
Native screenshots and source-coordinate checks do not establish identical
full Iggy text rendering. The existing shaderpack 1.1.1 is unchanged.

## Previous 1.7.1 validation

# Legacy Console 1.7.1 validation

## Glyph layout checks

110 tests pass on Java 8, ForgeGradle 2.2, Minecraft 1.11.2 and Forge
13.20.1.2588. Eight added tests cover the actual SD/HD normal tooltip frames,
separate source layers and negative bounds; source-coordinate placement at
720p; shared baselines even when A is hidden; action order and label-dependent
widths; two trailing spaces; every family/action's real PNG and proportions;
and edge clearance at automatic factors 2/3/4/6.

143 new original bitmaps and their source movie/RGBA hashes are recorded in
LCE-GLYPHS.json. All 435 previous imported assets are unchanged. The 18 new
HD Orbis tooltip/supplemental bitmaps match independent FFDec RGBA exports.
The import tool preserves exact source transforms, including tiny authored
fixed-point scale differences; it does not resize or redraw the artwork.

Native checks use the production reobfuscated JAR with the supplied OptiFine
1.11.2 HD U G5 and a development-only SDL-state agent. The agent is excluded
from the released JAR. Tests verify both personal and table crafting, paired
bumper glyphs/Change Group, footer coordinates/dimensions from the source,
HUD, inventory, pause, world menus, Control options, and both How to Play pages.
Keyboard/mouse events perform option-list paging. At 4K the development fixture
opens the real How to Play screen directly for the visual checks; the production
screen constructor and rendering still run unchanged. Controller
state injection selects the connected family and validates glyph rendering.
Each of PS4, PS3, Xbox 360 and Xbox One is selected through actual automatic
controller-family detection. Native screenshots cover 1280×720, 1920×1080,
2560×1440 and 3840×2160, with the same 640×360 automatic canvas. The neutral
controller still starts with Play Game focused and the cursor hidden.

Java renders labels and supplies their widths; these checks do not establish
identical LCE font rasterization. Physical controllers and console hardware
were not available. Existing shaderpack 1.1.1 is unchanged.

## Previous 1.7.0 validation

# Legacy Console 1.7.0 validation

## Automated checks

102 tests pass on Java 8 / ForgeGradle 2.2 / Minecraft 1.11.2 / Forge
13.20.1.2588. Added checks cover Auto factors 2/3/4/6, HUD720/HUD1080 normal
scene geometry and safe zones, canonical controller positions and stick signs
across five families, neutral-startup suppression that preserves connection
identity, glyph-family detection, and LCE menu repeat timing (300/100 ms).
ASM verification checks the ScaledResolution constructor hook as well as the
existing loading, boat and shield hooks. Native SDL2 initialized and loaded
the bundled updated GameControllerDB without a physical controller.

## Source/artwork verification

121 added assets are original-source PNG copies or lossless LCE SWF bitmap
exports. All 314 previous imported files remain unchanged. Source checksums,
raw RGBA export checksums, dimensions and symbol IDs are recorded in
LCE-DISPLAY-CONTROLLERS.json. All 18 HD Orbis decoded bitmaps were also
compared byte-for-byte in RGBA form with independent FFDec exports, including
the indexed-colour/premultiplied-alpha images. Java resource destinations are
lowercase while upstream paths retain their original case.

## Native client checks

An isolated client instance protects the previous installation, settings,
OptiFine JAR and saves. Tests use the production reobfuscated JAR, bundled
native SDL2 and software OpenGL. Controller states are simulated at the SDL
backend boundary, so actual menu/input/render/network paths still execute.
OptiFine is the supplied 1.11.2 HD U G5 build.

- A fresh 4K startup recorded **323 native X cursor samples**, all invisible
  through loading and the first main-menu draw. Real mouse movement restores
  the pointer; reconnecting a neutral controller hides it again without a press.
- A connected neutral pad activates navigation on startup without a button
  press, with Play Game alone focused and the native X cursor fully invisible.
- Manual PS4, PS3, Xbox 360 and Xbox One choices update prompts and How to Play.
  Hot-plug tests detect DS3, DS4, DualSense, Xbox 360 and Xbox One names.
- Native survival HUD, armour, health, food, XP, item stacks/counts, hotbar
  selection, inventory, personal crafting, pause, scrolling Control settings
  and How to Play are captured for resolution checks.
- Native resolution checks: **1280×720, 1920×1080, 2560×1440 and 3840×2160**.
  Auto yields a 640×360 canvas at all four sizes.
- The one-time Auto migration is saved after Forge finishes loading; closing
  and restarting retains Auto instead of restoring the old options value.
  Button geometry is 225×20 GUI units, fixed normal tint is 67%, and removed
  size/brightness keys do not remain in the config.

At software-rendered 4K, short simulated controller pulses were sometimes missed
between slow frames; queued keyboard events finished the Control/How to Play
visual checks. This run does not measure physical controller latency.

Physical Xbox/DS3/DS4/DualSense controllers, Windows/macOS drivers, Bluetooth
and rumble were not hardware-tested. SDL2 is retained; this is not an SDL3
migration. Original art/scene coordinates do not constitute a claim that every
Java screen is pixel-identical to a running LCE console. Java-specific HUD
fallbacks are described in README.md. Shaderpack 1.1.0 is unchanged.

## Mixed-server regression

Legacy Join Compatibility 1.1.0 was tested on a dedicated Legacy Console
1.7.0 server with three concurrent clients: genuine vanilla, Forge-only and
matching Legacy Console. Native clients crafted two planks into four sticks;
the console client crafted 64 planks into 62 planks plus four sticks. Results
were verified in saved server NBT. The console client had neither OptiFine nor
the server add-on installed, also checking this build's non-OptiFine path.
All clients and the server exited normally. The original packed-client
installation and its preferences were not modified; tests used an isolated
client directory. The display was restored to 2560×1440 afterward.

## Previous 1.6.15 validation (retained)

# Validation — version 1.6.15

Minecraft Java 1.11.2, Forge 13.20.1.2588, Java 8. Linux x86-64,
Temurin 8u512 and software OpenGL at **2560×1440**.

## Automated checks

`gradle test build -x getAssets` completes, including `reobfJar`.
**94 JUnit tests pass: zero failures, errors or skipped tests.**

- 10 native crafting transactions; 5 capacity/allocation cases.
- 4 dynamic recipe cases: leather NBT, exact-NBT inputs, fireworks and banners.
- 3 catalog/order cases, including the six invalid bark-log metadata variants.
- 3 trade cases: payment/stock, rollback, and cumulative cost-warning indicators.
- 1 selected-book description case checking Protection IV and Unbreaking III.
- 3 persistent world-origin policy cases.
- 6 movement/input, 4 held-crafting, 4 focus and 2 creative pagination cases.
- 1 common/server bytecode contract protecting dedicated-server loading.
- 14 map tests: finalized IDs/scales, copies, full inventory, ownership,
  explorer/max-size rejection and repeated crafting. Grid checks cover 160
  native/legacy source-corner transactions, 140 signed/exact-boundary positions
  and 48 neighboring-tile upgrades. Repeated zoom preserves tracking across NBT
  save/reload. Fifty edge-marker positions check offhand/server-tick arrows,
  true outside dots and yaw, with disabled-tracking/dimension/other-icon guards.
- 2 LCE coordinate cases covering negative fractions and large signed values.

- 6 audio cases decode all seven original recordings, verify exact dual-mono
  samples, stereo channel averages without overflow in either byte order,
  streaming chunks, native music/world decoding and failed-resource handling.
- 2 layout cases compare Help & Options dimensions/pitch/origin at 1440p 4×
  and Auto across short/long lists, and reserve space for native confirmations.

- 4 use-buffer cases cover a held wake press, early release and deliberate reuse,
  restarting the delay at the sleep-to-awake transition, and clearing it on a
  world change.

- 3 menu-close buffer cases cover the ten-tick gameplay gate, holding confirm
  beyond its expiry without jumping, release/fresh Jump, and world-change reset.

The three obsolete free-fuel compatibility tests are removed with that handler.

- 2 texture regression cases check original arrow samples (198/139/255)
  against Java's unwanted gamma conversion, and preserve RGB/alpha overrides.

- 4 boat input cases cover held Sail/Exit, fresh-press gating, world/menu resets
  and analog native thrust coefficients.
- 2 startup timeline cases check the 30-fps stage boundaries and nine-frame fades.
- 4 ASM integration cases transform the actual pinned Forge/Minecraft classes,
  run ASM BasicVerifier over every method, and verify preserved splash locks,
  both context cleanup paths, Display.update, thread join, native F11, early
  fullscreen assignment and the native boat fallback.

- 4 hotbar repeat cases check the source's immediate press, 300/200 ms
  boundaries, both direction wraps through native InventoryPlayer, simultaneous
  left priority, release, direction changes, slow frames and menu/focus gates.
- 1 additional ASM case checks the shield tick/release/manual-use hooks on the
  actual pinned Minecraft bytecode, preserving native block interaction. All
  transformed methods still pass ASM BasicVerifier.

The development agent only supplies raw SDL states and reads observations.
It does not implement or patch crafting, rendering, menus or server behavior.
Its source is included for development; its classes are excluded from the JAR.

## Production client checks in 1.6.15

- Production reobfuscated JAR with OptiFine G5, at **2560×1440**, **4×** and
  **Auto/6×**: Control shows Crouch to Shield as a normal 225×20 entry, with
  the existing blue highlight and vertical scrolling. Off is the default;
  L2 raises shields normally until the option is enabled.
- Enabled: standing L2 does not raise a shield. R3 toggle-crouch and physical
  keyboard Sneak raise it without Use being held. Client and integrated server
  agree on active hand and actual blocking, for both mainhand and offhand.
  Equipping shields in both hands selects offhand first.
- A fresh attack releases automatic blocking and sends a native swing. Bow
  use takes the main hand, fires a real arrow and consumes one arrow, then
  automatic shielding can resume. Selecting a non-shield mainhand slot or
  standing releases it. Pause releases automatic ownership; resume buffers
  keep their priority.
- Holding each bumper cycles all nine slots, wraps in both directions, and
  stops on release. Actual native held-item-change packets record order and
  dispatch times; server selection matches. Slow software-rendered frames can
  delay dispatch. The pure timer tests enforce the exact 300/200 ms source
  boundaries and prevent catch-up bursts.
- A second launch without OptiFine verifies saved option persistence, matching
  simultaneous bumper left priority, and a held menu bumper remaining gated
  until release. Creative R3 flight descent and boat Sail/Exit work without
  triggering shields or interfering with the existing exit-use guard.
- Existing startup/fullscreen/cursor, interface artwork, map/world policy and
  other gameplay classes are unchanged. All 314 imported reference files keep
  their hashes. No new artwork is introduced. Six fixture preference files and
  the separate OptiFine JAR are restored after normal exits.
- The existing private download Worker is checked through GET/HEAD routes,
  JAR/source file bytes and production hashes. Browser QA remains unavailable
  because this managed session has no cua_repl tool.

Inputs are raw SDL fixtures plus native keyboard/mouse events; these checks do
not claim physical DualSense testing. New source references are pinned separately
in CONTROLS-REFERENCE.json, preserving the older Legacy4J asset provenance.

## Production client checks in 1.6.14

- The existing 89 tests pass, including an extended ASM check for the cursor
  begin hook in Minecraft's display creation method.
- Actual cold starts at 2560×1440 cover the threaded loading path with OptiFine
  and the disabled-thread main-thread path without OptiFine. The controller is
  disconnected for startup, so hiding does not depend on controller activity.
- Native XFixes cursor pixels are inspected while moving the real mouse during
  each intro stage and loading. The cursor has zero visible pixels throughout.
- At the main menu, the normal mouse cursor returns. Controller navigation
  hides it through the existing controller cursor owner; real mouse movement
  restores it again. Both runs exit normally.
- All 314 imported reference files retain their hashes; no artwork or boat,
  gameplay, inventory, menu or controller-cursor code changes. The test client's
  six preference files and separate OptiFine binary are restored afterward.
- Worker routes and published JAR/source hashes are checked. Managed browser QA
  remains unavailable because this session has no cua_repl tool.

## Production client checks in 1.6.13

- The released reobfuscated JAR runs in the actual Minecraft client with the
  supplied OptiFine G5. At **2560×1440**, both **4×** and **Auto/6×** show the
  original PS4 L2 **Sail** prompt when targeting a boat and **Exit** while riding,
  beside the unchanged Crafting/Inventory footer. Nothing clips at either scale.
- Holding the boarding trigger for thirty ticks stays aboard. Partial forward
  stick produces fractional movement input and less velocity than full stick;
  both steering signs update native yaw/paddles, reverse works, and right-stick
  look remains independent. R3 and Cross do not accidentally dismount.
- A fresh L2 exits through native dismount networking. Holding Exit for fifty
  more ticks sends **zero item-use/block-use packets** and leaves item stacks
  unchanged. Releasing and deliberately pressing again permits item use.
- Cold startup begins with `fullscreen:false` in options.txt and no fullscreen
  launch flag. Read-only observations and screenshots show fullscreen=true,
  2560×1440 from the first intro frame through ESRB, Mojang, 4J and progress.
  All six intro captures (normal and fallback) match the original PNG pixels
  exactly at 2× scaling. F11 switches to windowed and back after loading;
  fullscreen is not forced on
  every tick. The original nine-frame fades and stage boundaries pass tests.
- The loading canvas uses source progress images and original tips, with the
  real Forge progress stack. On a fast load, the completed bar appears briefly
  after the full intro. Forge's original thread releases its GL context and
  joins normally; the main menu and world render afterward.
- A second cold launch removes OptiFine and sets `enabled=false` in Forge's
  splash.properties. The main-thread fallback shows the complete intro and
  LCE progress, preserves GL state, and reaches the main menu, settings and
  rendered world. A boat HUD also renders; the client exits normally.
- 314 imported reference files verify: **280 verbatim files**, **33 original
  source exports**, and **one extracted-text file containing eight tips**.
  All 306 previous imported files remain byte-identical. Existing brewing
  arrow/fuel code, enchanting, creative tabs, world/map rules, menu sizing,
  sounds, cursor and old movement classes remain unchanged.
- Both checks exit normally. The test instance's six original preference files
  (including splash.properties) are restored byte-for-byte, as is its separate
  OptiFine binary. No development agent or Minecraft/OptiFine classes are bundled.
- The existing owner-private download page is checked through Worker GET/HEAD
  routes and published file hashes. Browser QA is unavailable in this managed
  session because `cua_repl` is absent; no replacement browser is installed.

The controls/presentation follow the supplied LCE reference. Native Java boat
physics and two seats remain; this does not claim a port of its older boat
physics. Enter/Space skips startup; early controller skipping is not implemented.
The disabled-thread fallback animates the intro, then updates progress between
real loading steps; a blocking loader operation cannot animate on that thread.

## Production client checks in 1.6.12

- The production JAR runs with separate OptiFine G5 at 2560×1440, 4× and
  Auto/6×. Early, middle and late arrow screenshots are compared against the
  original PNG's raw texels. Background samples remain RGB 198, matching the
  panel; shaded arrow samples remain 139 and white arrow pixels remain 255.
  The bright RGB 228 rectangle from 1.6.11 is absent.
- F3+T reloads resources between scales; the corrected arrow still renders
  from its original samples afterward. Two automated cases also verify that
  colored resource-pack replacements retain their RGB and transparency.
- Three real water bottles brew into Awkward Potions at each scale, spending
  one powder and one charge, leaving nineteen charges and one powder. The
  existing fuel requirement, slot positions, item/highlight behavior and
  inventory actions remain unchanged.
- All 306 reference asset files keep their recorded hashes. Other production
  classes are compared with 1.6.11; the change adds the arrow loader and its
  registration plus version metadata. Native checks exit at 4× and restore
  five fixture preference files. Physical DualSense hardware is untested.
  Download Worker routes and published binary hashes are checked; managed
  browser QA is unavailable because `cua_repl` is absent.

## Earlier production client checks in 1.6.11

- The production JAR runs with separate OptiFine G5 at 2560×1440 in 4× and
  Auto/6×. All five working slots, player rows and hotbar follow the pinned
  Legacy4J source. The full panel clears the existing footer at both scales.
  Seven highlight rectangles per scale fill their measured inner faces.
- Actual screenshots are compared with opaque texels from the original
  composite, coil, empty fuel icon and partial fuel bar. Progress uses the
  original Legacy4J arrow and bubble files. Native fields show multiple
  animation states while real brewing runs.
- With water bottles, a valid ingredient and zero fuel, brewing stays stopped
  and all recipe items remain unchanged. Quick-moving two blaze powder into
  the visible fuel slot consumes one powder to supply twenty charges, starts
  a brew, and leaves nineteen charges plus one powder in the slot. All three
  bottles become Awkward Potions and the ingredient is consumed.
- Powder quick-moves back out of the fuel slot. With exhausted charges and
  sugar ready for the next valid recipe, brewing remains blocked. A preloaded
  fuel value of seventeen stays seventeen while idle and fills the reference
  bar to its expected 23/27 width; no automatic refill runs.
- A clean build removes the deleted fuel handler and obsolete layout class
  from the production JAR. All 304 previous reference assets retain their
  bytes; two original Legacy4J progress images bring the total to 306 assets
  (276 verbatim files and 30 historical source exports). Existing enchanting
  glyph/book classes and unrelated interface classes remain byte-identical.
- Native checks exit normally at 4×, then restore five fixture preference files.
  Physical DualSense hardware remains untested. The private download page is
  checked through Worker routes and published binary hashes; managed browser
  QA is unavailable because `cua_repl` is absent.

## Earlier production client checks in 1.6.10

- Production JAR with separate OptiFine G5 at 2560×1440, 4× and Auto/6×.
  Brewing uses the full and distinct compact LCE scenes, with original panel
  placement and all four source working frames. Opaque runtime stand texels
  are compared with actual screenshots. Six working/player slot highlights
  at each scale fill their measured inner faces behind the artwork/items.
- Quick-moving eight blaze powder deposits all eight in ingredient slot 3;
  it does not put powder in the hidden fuel slot. Three real water bottles
  brew to Awkward Potions without supplying fuel. The ingredient is consumed,
  native progress decreases, and multiple C++ bubble states are observed.
- Real sword enchanting exercises the Standard Galactic font renderer.
  Original book-cover pixel bounds measure the larger model at both scales.
  Empty/disabled/enabled offers, six numbered reference icons, book open/close,
  one native enchant packet, two lapis/two levels spent and enchanted output
  NBT are checked. The Legacy4J panel and input/lapis positions remain.
- Player inventory's inner highlight and the protected furnace result's
  native 16×16 overlay are rechecked. Prior creative tabs, menu theme and
  unrelated production classes/assets are compared byte-for-byte.
- All 292 prior imported files retain their bytes. Ten original runtime
  brewing bitmaps and two background-symbol renders bring the verified total
  to 304: 274 verbatim files and 30 original-source exports. Source SWF,
  C++ and exported-image hashes are recorded in `BREWING-REFERENCE.json`.
- Native checks exit normally at 4× and restore five fixture preference files.
  Physical DualSense hardware remains untested; the development fixture sends
  raw SDL states and X11 input through the actual client/integrated server.
  The download Site is checked through Worker routes and published binary
  hashes; managed browser QA is unavailable because `cua_repl` is absent.

## Earlier production client checks in 1.6.9

- The production JAR runs with the supplied OptiFine G5 at 2560×1440 in 4×
  and Auto/6×. Help & Options has only Change Skin Parts, How to Play and
  Settings, retaining 225×20 controls. Both help sheets render the original
  PS4 face buttons and stick/shoulder symbols; all referenced images exist.
  Main and in-game entry paths are exercised.
- In Survival, opening Help from Pause and returning resets focus to Resume.
  Holding Cross to resume keeps both player height and Jump input unchanged
  past the ten-count buffer. Releasing and deliberately pressing Cross then
  jumps normally. Holding Circle or Options to resume does not reopen Pause.
  The pure buffer tests additionally check its world-change reset.
- Before/after creative screenshots use the 1.6.8 and 1.6.9 production JARs at
  both scales. Every sampled opaque tab-panel pixel matches, with equal
  panel/tab positions. Catalog and quick-select diamond checks compare all
  118 opaque source texels at the enlarged viewport scale and show the same
  colors while hovered, proving the highlight remains behind the item.
  Empty-cell difference bounds fill the exact original 48/54 inner-face
  ratio. Picking near the enlarged holder edge reaches the native slot and
  places the item in quick select. Category switching and page reset work.
- Brewing checks all five working slots: three bottle holders, reagent and
  Java fuel supply. Pixel differences fill their inner faces; the original
  empty bottle silhouettes are tinted within that highlight. Three actual
  water bottles brew to Awkward Potions, with ingredient consumed and fuel
  charged. Native brewing fields decrease, showing multiple states of the
  seven-step C++ bubble cycle while the arrow advances. The original composite
  and every progress image retain their recorded hashes.
- Enchanting uses the Legacy4J 215×217 layout, exact item/lapis origins and
  21-pixel inventory pitch. The empty placeholder matches its original source
  pixels at 16px centered within the inner face. Native sword quick-move opens
  the book. Without lapis all offers are disabled and clicking sends no enchant
  request. After adding lapis, enabled offers appear. Pixel samples compare
  all three enabled and all three disabled numbered sprites with upstream
  images. Selecting offer two sends one native enchant packet, consumes two
  lapis and two levels, receives enchanted item NBT, and closes the native book.
- Player-inventory inner highlights and the explicitly protected furnace
  result's small 16×16 overlay are rechecked at both scales. Existing furnace
  progress/artwork, inventory/equipment layouts, tab code/data, map/sign logic,
  death/sleep screens, mono audio and optional OptiFine adapter retain their
  production class or asset bytes outside the scoped changes.
- All 77 JUnit tests pass with no failures, errors or skipped tests. All 286
  previous imported files retain their bytes; six original Legacy4J numbered
  offer images bring the verified total to 292: 274 verbatim files and 18
  lossless PS4 bitmap exports. New LCE and Legacy4J code-source hashes are
  recorded in the existing interface/asset manifests.
- A single-method Forge access transformer exposes native drawSlot to console
  subclasses. The production run verifies that the actual native render path
  scales its items and overlays. Native click, drag and enchant implementations
  are retained; no Minecraft, OptiFine or observer classes are bundled.
- Native checks exit normally at 4×, then restore the disposable client's
  original preferences. No physical DualSense or dedicated multiplayer server
  is available; raw SDL states/X11 input exercise the actual client and its
  integrated server. The private download page's Worker routes and binary
  hashes are checked; managed browser QA is skipped because cua_repl is absent.

## Earlier production client checks in 1.6.8

- The production JAR runs at 2560×1440 with OptiFine G5, at 4× and Auto/6×.
  A real newly placed sign accepts its initial text. L2 then reopens it while
  holding blocks, the existing keyboard edits it, and native server text
  matches after Done. Cancel keeps the prior text. After saving/reloading,
  the server tile starts non-editable and the new interaction reopens it
  successfully. Adventure mode cannot open or update the sign.
- Real beds are used in Survival while holding a stack of building blocks. Both L2 and
  physical right-button wake cases at each GUI scale retain the stack and
  send no world-use packets while the wake control remains held inside the
  buffer. Exactly one wake packet is sent. Releasing and pressing Use again
  immediately dispatches a new native interaction. Raw SDL and X11 input
  exercise the actual controller and physical input paths. The local sleeping
  pose ends with the request, and the native server supplies the wake position.
- In-game hint draw observations match the same 5% horizontal safe-zone anchor
  and height-minus-14 baseline used by menu footers, at both scales. Existing
  floating HUD position and original PS4 glyph images are unchanged.
- Two moving panorama frames at each scale sample the actual first/last
  physical pixel rows. The top retains its source sky blue and the bottom its
  source grass colors; neither mixes with the opposite edge. Original image
  bytes and horizontal scroll parameters remain unchanged.
- All 74 JUnit tests pass, including the server API contract. All 286 imported
  assets retain their hashes. Production code outside version, sign opening,
  wake/use guarding, HUD hint layout and panorama edge sampling matches 1.6.7.
  Existing sign editor, inventory/container highlights, furnace progress and
  result selection, death screen, map logic, crafting/trading transactions,
  optional OptiFine adapter, mono audio and permanent Survival policy remain.
- Native checks exit at 4× and restore the test client's original preferences.
  Physical DualSense hardware and a dedicated multiplayer server are not run
  in this environment; the raw controller fixture and integrated server are.

## Earlier production client checks in 1.6.7

- Production code runs with OptiFine G5 at 2560×1440 in 4× and Auto/6×,
  using Fast graphics/two chunks on the software renderer. Main and Help &
  Options buttons match at 225×20 on a 25-pixel pitch. Native screenshots show
  the original LCE panorama; its bitmap bytes and skin-movie scroll parameters
  are verified against the pinned Git tree and scene manifest.
- Twenty-six slot cases cover player inventory, regular/large chests, furnace
  input/fuel/player slots and its large output, anvil, enchanting and brewing
  inventory, and enchanting inputs at both scales. Empty-cell pixel bounds
  match the holder's 18/20 inner-face ratio. Compact large chests use 18-pixel
  holders at Auto. The furnace's 32-pixel output holder retains its exact
  smaller 16-pixel native highlight. Its flame/arrow texture bytes remain.
- All five empty equipment sprites are checked at both scales. Every opaque
  source texel receives the expected original highlight blend, including the
  interior fill. Player/chest diamond hover comparisons retain all 118 opaque
  item texels, proving the highlight remains behind actual item rendering.
- Real beds exercise the active LCE sleep screen at both scales: no buttons,
  text field or chat strip, and only the original L2 Wake Up prompt. Holding
  Use after entering bed sends no wake packet. A fresh L2 press or right-click
  sends one STOP_SLEEPING packet; sunrise closes the unpaused screen normally
  with no extra wake packet. Typed text/Cross/Square cannot open or submit chat.
- Real deaths verify the source-positioned Respawn/Exit controls, outlined
  You Died! title and original red fade. Circle/Options/Escape cannot dismiss
  death. Canceling Exit retains zero health and sends no respawn. Respawn sends
  the native request and restores the player; confirmed Exit unloads the world
  and returns to Main. Java's hardcore action remains native and is not tested
  in a separate hardcore world in this run.
- All 70 JUnit tests pass. The 284 existing imported assets remain unchanged;
  two original panorama PNGs bring the total to 286 (268 verbatim files plus
  18 lossless PS4 exports). All scene sources match the pinned Git blob IDs.
  Production classes outside the listed UI/version changes match 1.6.6,
  protecting maps, transactions, optional OptiFine settings, mono audio,
  controller movement, floating HUD, play rows and permanent Survival policy.
- Validation exits normally at 4× and restores the test client's original
  preferences. Physical DualSense hardware and other operating systems remain
  untested here. Native observations only read state/supply raw SDL input;
  the development agent does not replace UI rendering or gameplay behavior.

## Earlier production client checks in 1.6.6

- The final packed JAR runs with OptiFine G5 at 2560×1440 in 4× and Auto/6×.
  Auto checks use Fast graphics and two chunks to reduce software-renderer
  frame cost; UI scale and display resolution retain their tested values.
  Title build/copyright draw bounds end six GUI pixels from the right edge;
  both clear the unchanged bottom-left Select prompt.
- Twenty-four menu cases compare Pause, its scrolled Exit viewport, Host Options,
  Help & Options, native OptiFine Video/Details/Quality/Animations/Performance/
  Other/Shaders and Pause after returning from a submenu. Controls remain
  225×20 on a 25-pixel pitch, above the footer. Pause wraps using actual
  controller, keyboard and wheel events; Exit is reachable at Auto, returning
  from Help resets focus to Resume, and the native Save action completes.
- All three Play tabs are checked at both scales. Adjacent rows overlap exactly
  their original one-GUI-pixel opaque black outer edge, producing four physical
  pixels at 4× and six at Auto. Pixel scans verify equal top/seam thickness.
  Mouse input on a shared edge highlights only the following row; no gap is
  introduced. The single creation row retains the same geometry and borders.
- Player inventory is checked in Survival and Creative. Each opaque texel in
  the native diamond texture is compared before/after hover: all 118 remain
  identical, confirming the highlight renders below the item. An empty cell
  isolates the highlight extent, matching the holder's 18/20 interior ratio
  while retaining the bevel. Native pickup/place transactions still succeed;
  actual SDL stick events enable the existing console pointer.
- All 70 tests pass. Every existing asset byte is unchanged. Production classes
  outside version metadata, Main/Pause/Host Options, Play rows and player
  inventory match 1.6.5. In particular, the OptiFine adapter, audio codec, map
  rendering/tracking/grid, crafting transactions, controller movement, floating
  HUD and permanent Survival policy are byte-identical. The earlier no-OptiFine
  checks below remain applicable to the unchanged optional adapter.
- The native test client exits normally with GUI scale restored to 4×; its
  original preferences are restored after validation. Physical DualSense
  hardware and other operating systems are not tested in this environment.

## Earlier production client checks in 1.6.5

- The packed JAR runs at 2560×1440 with OptiFine G5. Twenty-four menu cases
  cover Help & Options, settings root/categories, Keyboard Bindings, Language,
  Skin Parts and OptiFine submenus across 4×/Auto. Every inspected control is
  225×20 with 25-pixel pitch; lists keep complete buttons above the footer,
  wrap in both directions and scroll rather than shrinking their controls.
- Native shader compatibility and console reset confirmations retain the same
  button dimensions. The sixth root action stays reachable at Auto. Four real
  shader switches reload textures with the new sound codec and remain responsive.
- Actual native PCM buffers and uploaded OpenAL buffers report two output
  channels with identical left/right mono samples. Picking up and placing items
  dispatches two original UI press sounds at yaw 0, 90, 180 and 270. All seven
  recordings retain audible mono content; their source file bytes are unchanged.
  No physical speaker recording is claimed. Gameplay/music decoding is tested
  separately and retains native format and samples.
- Personal and table crafting render at both 4× and Auto, including navigating
  recipe variants. Native screenshots show the original row/selector cells
  without nested holders. Unavailable icons use the source fade; recipe result
  counts remain visible. Existing tab artwork and selected borders are retained.
- Trading opens a real villager offer list at both scales. An enchanted book
  shows Protection IV and Unbreaking III; the entire Inventory heading sits
  inside its pane. D-pad, L3 and Triangle keep the inventory display-only with
  no controller cursor. Menu hint draw calls confirm the 5% left safe-zone
  anchor and unchanged bottom baseline throughout these menus.
- A second launch uses the final code without OptiFine. Both 4× and Auto show
  only twelve ordinary graphics settings, with no OptiFine entries, the same
  button geometry and centered native UI audio. Both client runs exit normally;
  original test-client preferences and the optional OptiFine JAR are restored.
- All 70 tests pass. All 284 source assets remain unchanged. Production classes
  outside UI/audio/version changes match 1.6.4, including map placement/tracking,
  map border rendering, crafting/trading transactions, controller movement,
  floating HUD and its separate in-game hints, and permanent Survival policy.

## Earlier production client checks in 1.6.4

- The production JAR runs at 2560×1440 with the uploaded OptiFine 1.11.2 HD U G5.
  Native Video, Details, Quality, Animations, Performance, Other and Shaders
  controls appear through LCE panels. Controller navigation wraps and skips
  disabled rows. Original blue/yellow highlighting and all texture bytes remain.
- Native graphics toggles and normalized sliders change actual values. Animation
  All OFF/ON actions run; the native Other reset confirmation cancels correctly.
  OptiFine's descriptions open from Square, including at compact GUI scales.
- A development-only GLSL pack exercises native shader cycle controls in both
  directions, controller and mouse slider changes, a nested option screen and
  saved per-pack configuration. A second pack requiring G6 opens OptiFine's
  original compatibility confirmation; Circle cancels its native callback.
  Neither fixture is distributed with the mod or source project.
- The final JAR cycles Graphics GUI Scale through 5×, 6×, Auto, Small, Normal,
  Large and 4×. At 1440p Auto, six rows fit above the footer. Six successive
  shader pack switches reload textures with console sounds enabled and remain
  responsive after the graphics activation-sound ordering fix.
- Thirteen actual table upgrades run with OptiFine installed: levels 1–4 at
  (79.5,79.5), (-79.5,-79.5) and (-64.25,-64.25), plus the neighboring level-1
  tile at (335.5,79.5). Centers match the fixed grid; server and client show
  PLAYER arrows, including the outermost pixel. Source IDs retain their scale
  and centers. Crossing the true boundary at (-64,-64) produces the native
  outside dot; returning inside restores the arrow through normal map packets.
- The game then runs without OptiFine. Graphics falls back to the twelve
  existing vanilla controls and wraps at both ends. Reopening the saved world
  retains the level-4 center (-1088,-1088), with correct server/client edge
  arrows after native updates. The client exits normally; original test-client
  preferences and the optional OptiFine installation are restored.
- All 62 automated tests pass. Every pre-existing asset matches 1.6.3, as do
  production classes outside the version displays, optional graphics adapter,
  settings entry, graphics activation sound flag and map grid/tracking changes.
  Map border rendering, inventory/container logic, controller movement, HUD,
  crafting recipes, menu audio files and permanent Survival policy are retained.

## Earlier production client checks in 1.6.3

- The packed JAR runs at 2560×1440 in 4× and Auto/6×. Actual controller,
  keyboard and wheel events wrap forward/back through Main, Help & Options,
  settings categories and Pause. Final-JAR Main wrapping also passes at Auto.
- All five option lists are exercised at both scales: Options (7 entries),
  Audio (14), Control (8), Graphics (12) and User Interface (13). At 4× the
  lists show up to ten rows; Auto shows six. Last-to-first and first-to-last
  navigation bring the selected row into view and reset scroll position.
  Every visible button remains inside the screen above the footer.
- Root categories use the six source rows. Pause has the six source rows,
  a light world shade and logo. Square opens existing Host Options; native
  statistics and achievements open and return correctly. Save completes and
  displays Game Saved. Its final placement clears the logo and first button
  at both scales, including when returning from a settings submenu.
- Reset confirmation cancellation keeps the previous profile; confirmation
  applies the console defaults (observed pointer speed 210). Keyboard Left/Right
  adjusts and restores a control slider while retaining focus. Test-client
  preferences are backed up, and GUI scale is restored to 4× before exit.
- Native screenshots verify the floating root menus, original LCE detail panel,
  denser rows and scroll arrows outside the controls. Original button textures
  and blue/yellow highlights are retained. No sprite files are changed.
- All 58 automated tests pass. New focus regressions cover both-end wrapping,
  disabled/hidden entries, missing focus and nearest-column selection. Every
  asset and all production classes outside the menu/config/navigation changes
  match 1.6.2. Map rendering/upgrades, movement, HUD, sounds, crafting, inventory,
  trading and permanent Survival policy classes remain byte-identical.

## Earlier production client checks in 1.6.2

- The packed JAR runs at 2560×1440 in 4× and Auto/6×. A fully painted
  native map checks the smaller, centered content square in the main hand
  and offhand. Coordinates remain readable above the terrain.
- Content bounds are 14..114 in both axes; original LCE paper bounds remain
  -7..135. All four map-space margins therefore measure 21 pixels. Native
  terrain and markers share one uniform scale, preserving the full map area.
- An item frame keeps its native map layout and emits no coordinate caption.
  All 56 JUnit tests pass. Every asset and all production classes except
  the map renderer and two version displays match 1.6.1 byte for byte.
  The map-upgrade fix and existing menus, input, sounds and HUD are retained.
  GUI scale is restored to 4× after these checks.

## Earlier production client checks in 1.6.1

- The old signed rounding formula reproduces the reported edge dot in a valid
  native crafting transaction: an inside PLAYER becomes PLAYER_OFF_MAP.
  Retaining the original center fixes the regression; all 56 tests pass.
- The packaged JAR runs at 2560×1440. Real empty maps are activated at
  (79.5,79.5), (-79.5,-79.5), and (-250.5,350.5). At each position four
  successive table zooms retain the source center and keep a PLAYER arrow
  on both integrated server and client. All 32 paper are charged exactly once,
  source data stays unchanged, and level 4 rejects further zoom.
- A saved scale-1 fixture with the center shifted to (256,256) reproduces an
  edge dot at (79.5,79.5). A further native zoom produces scale 2 with a PLAYER
  arrow at the same position. Existing filled maps are not automatically moved.
- A fully painted native map fixture makes the clear coordinate margin visible
  at 1440p in 4× and Auto/6×, including the offhand. Original LCE paper is loaded
  through the native map-background resource. Terrain and markers share the
  inset transform; all 128×128 source pixels remain in the image.
- Native copying retains the selected ID. An item frame keeps its full map
  layout; frame render observations increase without coordinate-caption calls.
  These fixtures supply data/input and observe native behavior only.
- All 284 asset destinations match original bytes or exported PS4 pixels.
  Every pre-existing asset and all production classes except the map crafting,
  map renderer and two inlined version displays match 1.6.0 byte for byte.
  Blue highlights, HUD, inventory, controller processing, signs and sounds are
  retained. GUI scale is restored to 4× after these checks.

## Earlier production client checks in 1.6.0

- The packed Forge JAR runs at 2560×1440 in **4×** (640×360 logical) and
  **Auto/6×** (427×240). Four-line sign edits use the existing console keyboard,
  including real controller character selection, Space/Delete, physical typing,
  the 15-character cap, cancellation of a line, and cancellation of the sign.
- Instrumentation only observes actual `CPacketUpdateSign` dispatch. Opening or
  accepting/cancelling the keyboard sends no sign update. Confirming/cancelling
  the board sends exactly one; the integrated server's actual sign text matches
  the expected four lines. Done is exercised as both a button and Options.
- Native empty-map use creates the first map. Through the Maps editor, four
  successive zooms consume 32 paper, allocate four new IDs and produce levels
  1, 2, 3 and 4. The original MapData stays unchanged. Temporary scaling tags
  are absent from inventory outputs, and native map packets deliver each new
  scale to the client. Source-centered results stay at the expected legacy grid.
- Level 4 rejects further zoom without inventory changes. Table and personal
  copying each increase the map count by one while retaining the selected ID
  and map data. The final multi-map layout checks select different owned IDs,
  reject a maximum-sized choice and preserve a named map through a zoom.
- A deliberately recreated old pending-upgrade stack is repaired on opening
  console crafting. Its name and source-centered grid survive, its scale
  advances once, and no paper is charged again.
- Native renderer observations and screenshots cover main/offhand captions,
  negative X positions and feet-level Y. With only an item-frame map visible,
  the frame-render count increases while coordinate-caption calls remain stable.
  The caption is painted on the held map; the existing floating HUD is retained.
- Final UI checks cover multiple-map selector arrows/status spacing at both
  GUI scales, mouse-based sign editing and exactly one reference press sound
  per sign-row/Done click. The source board pixels are imported unchanged.
- All **52 automated tests pass**. All 283 imported destinations verify against
  source bytes/decoded pixels. The production JAR excludes instrumentation
  classes. Bytecode guards retain the previous HUD, input, movement, inventory,
  trading, furnace, settings, audio and permanent-world-policy implementations.
  Recommended 4× scale is restored after native checks.

## Earlier production client checks in 1.5.5

- At 2560×1440, **4×** (640×360 logical) and **Auto/6×** (427×240) exercise
  all personal/table crafting categories, creative categories, Play tabs and
  Banner/Firework/Dyeing subtabs: **62 selected tab states** in total.
- Actual selected upper/lower border pixels are compared to their original
  LCE PNGs, projected through the reference source pitch and width. The lower
  corner comparison excludes recipe selectors that legitimately paint over the
  tab. Flat panel pixels below the join verify no white/shadow tail protrudes.
  Play and extended crafting checks confirm the selected face completely covers
  the frame's white stripe through its exact 7.5-pixel join.
- **Ten side-tab layouts** probe the frame at all four crafting-type rows.
  Inactive rows retain the original white frame pixels; the selected row opens
  into the gray face. Main and extended panels use their own border thickness,
  original up/middle/down sprites and fixed icon positions.
- At both scales, trading directions, Triangle, L3, Square and the right stick
  cannot highlight or select inventory slots. Native hovered-slot state remains
  empty; all 27 empty inventory cells retain identical unhighlighted pixels.
  The player's inventory and carried stack remain unchanged during those
  navigation attempts. Four physical mouse clicks on inventory cells also do
  nothing. Left/Right still select the correct offers.
- Selected books retain **Protection IV / Unbreaking III** descriptions and
  unaffordable offers retain red indicators. Two native bread trades receive
  six bread and consume exactly two emeralds; a third attempt is blocked by
  exhausted stock. The fixture supplies raw controller input and observes
  native state/rendering. It does not implement trading or the tab renderer.
- All **44 JUnit tests pass**, with no errors, failures or skips. The production
  JAR excludes fixture classes. All 282 imported destinations retain their
  recorded hashes, including the original blue button highlight.
- Bytecode checks protect unchanged inventory spacing/snapping, controller
  processing, furnace drawing, audio, catalog, settings, movement, recipe/network
  code and permanent world policy. Original furnace draw calls are compared
  directly too. Recommended 4× scale is restored after the native checks.

## Earlier production client checks in 1.5.4

- The production JAR runs at 2560×1440 in **4×** (640×360 logical) and
  **Auto/6×** (427×240 logical). All three Play tabs, six personal crafting
  categories, seven table categories and eight creative categories were
  selected in turn. Actual opaque border runs stay at identical physical
  pixel rows. Colored icon pixels and dark label pixels also retain their
  exact positions across those 48 selected states.
- Banner, Firework and Dyeing subtabs retain their top border through another
  14 selected states at both scales: **62 tab states total**. Inactive tabs
  still sit behind the body. Original source-image transparent margins and
  highlight bands were compared before choosing the fixed registration.
- The stationary header's top edge responds to mouse clicks. Another **44
  clicks** probe the pixels immediately before and at every internal crafting
  category boundary at both scales; each selects the corresponding category.
  Crafting and Play remain pointer-disabled; the creative pointer is retained.
- All **41 player-inventory holders** use 21×21 rectangles. The 27-cell grid,
  nine-cell hotbar and armor column have touching edges and no inter-cell gaps.
  The nine-cell rows have balanced 13-pixel margins. Native screen pixels at
  holder seams contain the original bevel colors instead of a panel gutter.
- Twelve controller centering cases cover inventory, hotbar, armor and offhand,
  including pickup/placement targets at both scales. Exact half-pixel centers
  are retained for the 21-pixel holders. Native actions pick up eight logs and
  place them in another inventory cell; each action dispatches exactly one
  existing reference press sound. GUI scale is restored to 4× afterward.
- Every production class except the five changed UI classes and two inlined
  version displays matches 1.5.3 byte-for-byte. Input/cursor processing,
  furnace drawing, movement, audio, recipes/networking, trading, settings and
  world-origin policy therefore retain their previous implementation.
- All 282 imported destinations retain their recorded hashes: 264 files are
  verbatim copies, and 18 PS4 glyphs retain their original exported bitmap
  pixels. The inventory/tab changes do not alter textures or blue highlights.

## Earlier production client checks in 1.5.3

- Load/Create/Join were checked at 1440p in 4× and Auto/6× scale. Actual pixels
  on the inner top/left/right bevel match the original recess image, including
  the last pixels covered by the old rows. Drawing and click bounds agree;
  rows touch without gaps, frame clicks do nothing, each row opens its proper
  screen, and Back stays reachable.
- Raw SDL movement was applied over inventory/hotbar/equipment/offhand cells
  and furnace ingredient, fuel, result and inventory holders. The pointer stays
  off-center while moving, then reaches the exact drawn center after release
  and stays there in controller mode. Both GUI scales were exercised.
- The large furnace result is tested from its border, outside the native
  16-pixel item rectangle. Compact large-chest cells are also checked at Auto.
  Integer and half-pixel centers use the original pointer bitmap.
- Native inventory pickup/placement moves eight logs; the furnace output
  pickup/placement moves three iron ingots. Each action dispatches one existing
  reference press sound. Physical mouse positions and empty-space controller
  positions remain free. Crafting/settings retain their disabled cursor.
- Slow software-rendered frames exercise delayed native cursor events; they
  do not switch the input back to the mouse after centering. Test fixtures only
  supply raw SDL input and observe native state. They do not implement snapping,
  render the pointer or alter inventory actions. 4× scale is restored afterward.

## Earlier production client checks in 1.5.2

- The production JAR runs in the actual Forge client at 2560×1440. Native
  catalog observations confirm one End Crystal in Miscellaneous, one Hay Bale
  and one Bone Block in Decorations, and Elytra only in equipment. The final
  catalog has **929 unique entries**, **no repeated entries** and **zero missing
  item models**. The earlier 969 total included 40 fallback duplicates.
- At both 4× and Auto/6× scale, Load/Create/Join rows have zero vertical gaps,
  a shared width, and no extra side/top padding inside the existing list bevel.
  Visible row rectangles stay inside the pane. Back remains reachable by
  controller. Raw click/focus rectangles match the rendered button rectangles.
- World/creation/server icons are two GUI pixels smaller, share their x origin
  and remain vertically centered. The text column and centered two-line group
  are retained. Screenshots capture the final layouts at both GUI scales.
- The unlit flame's actual screen pixels match the upright original unlit
  source. Fully lit frames match the same vertically reversed lit source used
  in 1.5.1, proving the lit orientation is retained. Both states were checked
  at 4× and Auto/6×. A partial burn at 4× also matches the original layers and
  the native 12-stage bottom-anchored clipping exactly.
- The exact lit-layer draw call and original texture hashes match 1.5.1.
  Cooking-arrow code is unchanged. The development fixture only reads native
  furnace fields and menu/catalog observations; it does not supply rendering
  or inventory behavior. Recommended 4× GUI scale was restored afterward.

## Earlier production client checks in 1.5.1

- Rebuilt and launched the production 1.5.1 JAR in the real Forge client.
  Personal and table crafting were captured at both **4×** (640×360 logical)
  and **Auto/6×** (427×240) on the **2560×1440** display. Table geometry is
  retained; personal holders use the original personal panel's own row origin.
- A live, burning native furnace supplied the actual fuel/cook fields. Across
  24 captured frames and 18 comparisons, already-revealed arrow pixels never
  moved as the arrow advanced through multiple widths. Both original flame
  layers render upright, with bottom-anchored fuel clipping.
- Load, Create and Join rows were captured with their title/subtitle grouped
  at the vertical center. Icon positions and original convex/highlight images
  are retained.
- All five settings sections were navigated from the first option through
  Back at both GUI scales. Every visible button rectangle was checked against
  the active arrow rectangles: **1,020 comparisons with no overlap**. The same
  spacing fix was then applied to Language, Keyboard Bindings and texture-pack
  lists. Language/binding lists were scrolled beyond their initial rows at both
  scales, adding **504 rectangle comparisons with no overlap**, and the
  installed texture-pack list was opened. Their arrows retain
  their original textures and have a separate area above Back.
- Trading was opened with the physical pointer on the former two-cell seam.
  Controller offer focus produced **zero** inventory highlights. Switching to
  inventory and navigating by cell produced **exactly one** highlight, at both
  scales. Selected Protection IV book text and red availability boxes remain.
- Actual sound-handler dispatch was observed during native item actions:
  controller pickup, placement and quick move; mouse half-stack pickup,
  single-item placement and remaining-stack placement; and chest pickup,
  deposit and quick move. Each action dispatched **one** existing reference
  press sound while moving real native stacks. These are playback-dispatch
  checks, not a listening assessment: the host uses null audio output.

The development fixture only replaces raw controller input and records
observations. Its extra sound instrumentation records the original playback
argument without altering the sound, cancelling calls or supplying behavior.
It is absent from the released mod JAR. Recommended 4× scale was restored.

## Earlier production client checks in 1.5

- Controller-only entry through the actual on-screen keyboard saved the name
  PS4 and the complete address 127.0.0.1:25565. Native servers.dat retained both.
- Every audio setting was reached through a single continuous vertical list.
  Back remained reachable; page controls were absent. Language and keyboard
  bindings also scrolled beyond the initial visible rows.
- Title, settings and Play screens ignored right-stick pointer motion while
  retaining controller focus. Crafting, special editors and trading also use
  discrete focus rather than the controller cursor.
- **969 creative catalog entries** were checked against actual registered item
  models: **zero missing models**. The unsupported slab variant is absent, bark
  aliases use supported log metadata, and elytra appears only in equipment.
- Crafting/Play tabs, convex world/server rows, icon centering and centered
  footer strips were captured in the actual client. Source cell proportions
  remain square when the empty space compresses for the compact layout.
- Native special selectors produced a firework star with shape, trail and
  twinkle, then a Flight 3 rocket containing its explosion data. The dye
  selectors produced actual dyed leather armour.

- Trading displayed only two real offers from a two-offer merchant, without
  placeholder cells. The affordable offer was normal; the unaffordable book
  and its missing emerald payment were red. After stock was exhausted, that
  offer turned red too, and further requests produced no extra output.
- Selecting the book displayed **Protection IV** and **Unbreaking III** directly
  above the lower panes with the controller cursor disabled. Adding the missing
  payment cleared its red indicator. The real trade consumed payment and kept
  both stored enchantments on the resulting inventory item.
- Banner pattern creation and copying retained the native patterned NBT and
  passed through the actual integrated-server transaction.
- The final layouts were exercised at **4×** (640×360 logical pixels) and
  **Auto/6×** (427×240), including normal crafting and all special type groups.
  Recommended 4× scale was restored afterward.

## Retained behavior and provenance

The floating HUD/in-game prompts, sprint movement and world-policy bytecode
match the tested 1.4 release. Existing PNG, Ogg and metadata files match too,
including the exact blue highlight. No new artwork or replacement sounds
were drawn or generated for this update. The original confirm sound is now
also dispatched for inventory actions, following LCE container input handling.

All **282 imported destination files** are verified: 264 source-byte copies
and 18 lossless PS4 bitmap exports. Source paths/revisions and PNG/SWF/RGBA
hashes are recorded in the three provenance manifests. The references remain
LCE acff48c2c7e18406fd6000b56945746ca9a6eb69 and Legacy4J 1.20.1
80ca31049dd5ea9f7169810f3cadd0aa38114a51.

Earlier 1.4 runtime checks established native chest/furnace/brewing operation,
anvil naming, level/lapis consumption, native merchant stock limits and the
save-and-reload permanent Survival rule. Earlier 1.3 checks established R3
flight descent/release, cursor sensitivity, HUD-safe rich chat hit positions,
achievement placement and a native loopback server connection. These retained
checks are distinguished from the new 1.5 observations above.

## Limits

Input is simulated SDL input; physical DualSense USB/Bluetooth feel and
Windows/macOS startup remain unverified. The host has null audio output; the
original sound files and recording identities were checked without speaker
assessment. The source comparison documents Java adaptations and missing
platform account, network, trophy, split-screen and haptics features.

Old Java saves lack creation history; their first observed mode/cheat state
initializes the permanent world rule. The stricter permanent prohibition is
the user's requirement; actual LCE permits changes after an achievements warning.
