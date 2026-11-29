# Private 1.13.1 presentation regression fixture

This optional client-only fixture is excluded from the released mod. Compile
its two Java files in a separate `qa` source set with Java 8 and ForgeGradle 2.2,
adding the main output and main compile classpath. Reobfuscate its separate JAR.
Its manifest names `dev.legacyqa.PresentationQAPlugin` as `FMLCorePlugin` and
sets `FMLCorePluginContainsFMLMod` to true. Run beside the production mod,
Forge 13.20.1.2588, OptiFine G5 and the supplied LCE Look 1.1.3.

Adjust the `/workspace/qa1112` output path for another workspace. Use a separate
test instance; the fixture creates `qa1131-presentation`, a disposable flat
world with seed 83226, and publishes that QA world to LAN for sleep checks.
Move an existing fixture save aside before testing fresh creation.

The private transformer fixes the panorama's time/day selection for reproducible
pixel comparisons and observes Minecraft's window-swap method. It does not
replace production loading, gamma, controller decisions or network handling.
Samples are taken after the final presentation correction, immediately before
the actual window swap. The same check reproduces the mismatch in 1.13.0.
Gamma 0, 50 and 100 test normal menus, native loading without a world, and
native/GUI loading before world-shader delegation. Actual entering-level frames
are compared too. The pending-delegation state is explicitly staged by the test.

Native server mount packets test all three riding types and preservation of
unrelated overlay messages. Native bed entry/wake and sleeping-flag updates
test self/named announcements, repeated updates, spectators and all-asleep
silence. There is one real client and two server-side player identities whose
native chat packets are captured; this is not a pair of remote clients.

Chat-edge checks repeat a captured server message to keep its normal opacity
throughout the matrix, and draw a flat underlay before the real production chat render
to measure its source color/alpha and both viewport edges. They exercise six
framebuffers, two chat scales and two chat widths while the sleep screen is
open. The final capture uses a fresh native bed entry and server announcement
over the actual world, with no flat underlay. These are software OpenGL tests,
not physical display/controller tests.
