# Private 1.12.1 regression fixture

This client-only fixture is excluded from the production mod. It was compiled
and reobfuscated with ForgeGradle 2.2, Java 8 and Forge 13.20.1.2588, then run
alongside the production mod, OptiFine G5 and the supplied LCE Look 1.1.3.

Change the `/workspace/qa1112` output/runtime paths before using another
workspace. The fixture creates disposable `qa1121-*` saves; run with a clean
QA instance or move previous QA saves aside to exercise fresh creation.
Compile this file in a separate `qa` source set whose compile classpath adds
`sourceSets.main.output` and `sourceSets.main.compileClasspath`, package a
separate `legacy-qa-private` JAR and reobfuscate that JAR through ForgeGradle.
Do not add it to the released mod's main source set.

It invokes the real Create/Load button callbacks, observes native progress
through a subclass of LoadingScreenRenderer, checks the integrated world on
its server thread, captures native screens and tests cancellation against a
loopback socket that accepts a pending login. Progress observation delegates
to the native renderer before reading its framebuffer; it does not provide
production loading behavior or substitute world generation.

The six resolution cases resize the framebuffer; the desktop window remains
constrained. These do not verify physical Retina/4K hardware, physical
controllers or remote multiplayer. Test scope and limitations are also
recorded in TESTING.md and the release's validation report.
