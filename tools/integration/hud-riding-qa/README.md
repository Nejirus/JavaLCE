# Private 1.13.0 HUD and riding fixture

This client-only fixture is excluded from the production mod. Compile it in a
separate `qa` source set using Java 8, ForgeGradle 2.2 and Forge 13.20.1.2588.
Add `sourceSets.main.output` and `sourceSets.main.compileClasspath` to its
compile classpath. Package/reobfuscate a separate private QA JAR with
`FMLCorePlugin: dev.legacyqa.HudQAPlugin` and
`FMLCorePluginContainsFMLMod: true`. Run it alongside the production JAR,
OptiFine 1.11.2 HD U G5 and the supplied LCE Look 1.1.3.

Adjust the hard-coded `/workspace/qa1112` output path before use elsewhere.
Use a separate QA instance. The fixture creates the `qa1130-presentation`
Legacy Classic / Small Biomes save with seed 83226 (`TNT`). Move an existing
QA save aside before testing fresh creation.

The private transformer redirects only the controller's poll call to a test
provider. When inactive, that provider delegates to the original poll method.
Synthetic Triangle, Cross and R3 states then traverse production controller
decisions, native key processing and native client/server packets. The fixture
waits for the normal menu input cooldown and mount synchronization before the
mule inventory press. It does not change production cooldowns or inventories.
Equipment/cargo clicks use native window transactions and are checked on the
integrated server thread. The loading probe delegates to the actual native
renderer, observing frame times without supplying progress.

The matrix resizes framebuffers rather than the physical desktop. Popup time
is held for layout captures; separate live ticks check sixty-tick expiry and
durability changes. A fixed-time panorama comparison checks inherited world
render state, with shaders OFF and LCE Look verified as actually loaded.

This does not test physical controllers, PS4/Apple/4K hardware or independent
remote multiplayer clients. Results and production-JAR hashes are recorded in
`docs/validation/1.13.0` and `TESTING.md`.
