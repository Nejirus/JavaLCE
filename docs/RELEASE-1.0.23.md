# Legacy Console 1.0.23 — Minecraft 1.17.1

Creative now uses the recovered PS4 1.95 CreativeMenu1080 scene, including each
pack's panels, tabs, icons, item holders and scrollbar. The existing crafting
catalog and native creative transactions are retained. Smithing uses PS4 slot
frames and its pack's native panel; default workstation icons remain available
when a pack has no replacement.

Worn netherite armor now loads from the supplied modern packs' equipment paths,
translated to Java 1.17's layer 1/2 paths. Original PS4 armor is included too.
Festive's carrot item and crop artwork differ visibly from the default pack.
Carrots, potatoes and beetroots were verified in all growth stages, in the
stitched GPU atlas, in baked geometry and in a real world. The reported invisible
carrots have not reproduced in the Forge test client; pack/shader details are
still needed for that case. The shaderpack is unchanged.

Halloween's renamed animations now reach the correct Java textures: pink/green
wool, poppy/dandelion and other native named strips. Original frame sequences
and durations are retained. GPU sampling confirms changing frames for wool,
flowers, cactus and glowstone.

Villagers now use six native base skins with biome/profession layers. PS4's
six-way draw and saved SkinId were recovered from the 1.95 binary. Java lacks
that saved field, so a UUID-seeded six-way draw keeps each choice stable without
new entity-data packets. This restores LittleBigPlanet's character variety.
External packs that replace Java's villager base keep their priority.

The Java "Press Left Shift to dismount" action-bar tutorial is suppressed with
the console HUD enabled. Other action-bar messages and sleep notices retain
their existing handling.

Official older bundles upgrade to revision 4, preserving pack order and edited
files. The matching join add-on is version 1.0.23. This release includes the
1.0.22 mob/chest and startup-music fixes; the main panorama stays unchanged.

See RELEASE-1.0.23-RESULTS.json and validation/1.0.23. The client harness writes
its assertions before explicitly stopping; Gradle reports an abnormal client
shutdown afterward. Release builds and automated tests are checked separately.
