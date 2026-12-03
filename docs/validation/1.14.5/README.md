# 1.14.5 validation evidence

`startup-audio.json` records resource reloads during a native Forge startup
with Plastic v5 selected, including the v5 → v6 migration after the intro.
The same ISound, SoundSystem, streaming Source and channel remain playing;
OpenAL playback time continues advancing. `restart-audio.json` records the
separate final-JAR launch with v6 already selected. Null audio output is used;
these are stream-state observations rather than a listening test.

`native-hud.json` contains 144 cases: Default/Plastic × six display profiles ×
three HUD stops × two primary-hand preferences × empty/shield offhand states.
The native renderer draws to the real framebuffer. Pixel checks sample the
opaque upper frame against the active pack sprite; an empty offhand leaves
the test background clear. Cases also check GL errors and viewport bounds.

`source-measurements.json` traces the original Default and Plastic bitmaps and
FJ_HotbarOffhandSlot’s matrices. Java item rendering, the existing adjacent
position and Java’s primary-hand preference are explicit adaptations.

`artifact-checks.json` records tests, release hashes, and byte comparisons
against the final native-tested JARs. `fixture/Menu145QA.java` is a private
native driver and is excluded from both release artifacts. Explicit pack
switches use the real pack picker. The private fixture makes those switches
at 720p to keep loading renders affordable on Mesa software OpenGL.

OptiFine G5, a physical controller, audio hardware and dedicated-server
connections are not tested for this release. Java fallback HUD states retain
the native Java offhand widget as documented in PS4-155-HUD.md.
