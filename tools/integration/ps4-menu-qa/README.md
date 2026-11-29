# Optional PS4 menu render fixture

Build with Java 8 using `./gradlew -I tools/integration/ps4-menu-qa/build.init.gradle qaJar`.
Install the resulting private test JAR alongside the normal mod and OptiFine G5
in a separate 1.11.2 / Forge 13.20.1.2588 game directory, with the supplied
`LCE-Look-1.11.2-1.1.3.zip` in `shaderpacks`. The fixture creates/uses its own
flat `qa1112-menus2` save, opens synchronized-field menu fixtures, checks native
framebuffer sizes/slot bounds and shader loading, and writes captures and a
JSON report to `ps4-menu-results` (override with `-Dlegacyqa.output=...`).

The desktop run uses software OpenGL and `-DLWJGL_DISABLE_XRANDR=true` because
the host's legacy XRandR query is incompatible with LWJGL 2's parser. The GUI
is still rendered by Minecraft/OptiFine. Render fixtures and direct Java server
transaction tests cover different paths; this is not a multiplayer interaction
fixture. The test JAR is not a release download or included in the production
mod JAR. The separately recorded full resolution matrix uses the same rendering
approach with the profile set listed in its JSON report.

Use `-Dlegacyqa.only=12` to focus on trading or `-Dlegacyqa.only=18` for the
furnace. Trading checks put the pointer over an inventory item, count tooltip
events, and verify the native selector position at either end of the offer row.
