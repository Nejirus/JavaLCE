# Legacy Console 1.0.22 — Minecraft 1.17.1

Restores missing PS4 mob and chest textures in Plastic, LittleBigPlanet,
Halloween 2015, Candy and Festive. Each revision 3 bundle includes 51 additional
native entity textures, including creepers, zombies, cows, pigs, sheep, spiders,
wolves and squid. Zombie/husk left limbs use Java's legacy UV expansion.
Normal, trapped and ender chests use Minecraft's original chest UV conversion;
double chests include both halves. Remaining compatible entity textures come
from the supplied modern packs. Existing native artwork takes priority.

Plastic's startup track now survives pack installation/updates and resource
reloads into the main menu. The compressed music stream remains valid when
resource reload closes the original ZIP. Normal playlist timing and dimension
changes remain in effect. UI/static sound buffers still refresh with the pack.

Official version 1/2 pack selections upgrade to version 3 while retaining pack
priority. User-edited old packs are preserved. Plastic still disables OptiFine
Alternate Blocks. Install the matching 1.0.22 join add-on if the server uses it.
The shaderpack and title panorama are unchanged.

Validation: see RELEASE-1.0.22-RESULTS.json and validation/1.0.22. The initial runtime
check renders 16 mobs per pack, checks 982 active texture hashes, and compares
all 35 chest layouts pixel for pixel with PackResourcesAdapterV4. Plastic audio
was tested before/after a forced reload: previously the channel disappeared and
the playlist delayed; now the same track stays in AL_PLAYING at nonzero gain.
The audio backend was OpenAL null output, so this verifies channel/stream
behavior rather than audible hardware output. The development client reports
an abnormal Gradle shutdown after its explicit stop; its checks complete and
write the results first. Release build status is recorded separately.

The expanded sweep renders all 73 registered mob types and 200 type/variant
cases per pack (1,000 total). It includes cat coats, horse coats/markings,
axolotls, llamas, rabbits, foxes, pandas, sheep colors, wolf states, pufferfish,
tropical-fish patterns, and villager/zombie-villager professions and biomes.
Brown mooshrooms were restored in three packs using their supplied compatible
cow atlases; unused transparent canvas is removed without moving or repainting
pixels. Jellie cats use original PS4 default art in Plastic, Halloween, Candy
and Festive: neither those native packs nor their supplied root archives
contain a replacement. LittleBigPlanet provides its own Jellie texture.
The end-crystal beam images with incompatible layouts remain excluded and
listed in the supplement manifests. This release does not claim a port of
custom entity geometry or verification of every animation/pose. Contact
sheets document the broad sweep before the brown-mooshroom correction; the
follow-up captures and binding report verify that correction separately.
