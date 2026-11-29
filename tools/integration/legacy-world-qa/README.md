# Private Legacy world integration fixture

This optional client-only fixture is excluded from the production JAR. It was
compiled with Java 8 and reobfuscated through ForgeGradle 2.2 against Forge
13.20.1.2588, then loaded beside the production mod and OptiFine G5. The supplied
LCE Look 1.1.3 pack is loaded for the second world-render capture.

The fixture creates disposable `qa1120-published-seed-zero` saves and writes its
captures/report under `/workspace/qa1112/world1120-published-results`. Change
these paths for a different test workspace. Its source set contains only
`WorldQA.java`, with the main mod output and Minecraft compile classpath added;
package it in a separate `legacy-qa-private` JAR and reobfuscate that JAR.

The six framebuffer profiles exercise both world-option tabs. Native server
checks cover seed zero, generator settings, finite bounds, initial spawn,
terrain/population, stronghold/village lookup, blank-map creation/history,
Classic margins, saving/reloading and dimension-specific border packets.
Dimension transitions use a fixture teleporter with a known arrival point;
this does not test portal entry, portal search or portal construction.

The framebuffer tests use software OpenGL on a desktop whose physical window
is constrained. They do not verify real 4K/Retina displays, Apple hardware,
physical controllers, or independent remote multiplayer clients. The native
oracle fixtures have separate executable provenance in the generation reference.
