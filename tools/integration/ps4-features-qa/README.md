# Optional 1.11.0 feature fixture

Build with Java 8 using `./gradlew -I tools/integration/ps4-features-qa/build.init.gradle qaJar`.
Install only this private QA JAR alongside the production mod and OptiFine G5
in a separate Forge 13.20.1.2588 game directory. Put the supplied LCE Look
1.1.3 ZIP in `shaderpacks`. Never install this fixture in a normal playing instance.

The fixture creates/uses its own `qa1110-features2` flat world, publishes a LAN
session, invokes the same validated host-action service as the network handler,
checks rejected guest actions, and exercises native death/immediate respawn. A
Forge FakePlayer provides the second server identity; map/color packets really
reach the client. It then checks ten menu/render contexts at six framebuffer
profiles, including an actually loaded LCE Look pack. This is not a test of two
physical multiplayer clients or hardware controllers.

`-Dlegacyqa.worldOnly=true` runs two focused 1440p cases with shaders OFF/ON.
These render the real held map and call the native world name-label renderer
for the synthetic guest, exercising the production outline hook and OptiFine's
untextured render pass. Reports/captures go to `ps4-feature-results` or
`ps4-world-results`; override either with `-Dlegacyqa.output=...`.

The desktop uses `-DLWJGL_DISABLE_XRANDR=true` for its legacy LWJGL 2 environment.
Larger profiles use Minecraft framebuffers because the host window is constrained.
The private QA JAR is excluded from every production download.
