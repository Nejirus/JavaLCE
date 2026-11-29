# Legacy Console 1.11.0 for Minecraft 1.11.2

Use Forge 13.20.1.2588 and Java 8. Replace the old Legacy Console JAR. Use the
same mod version on every client and server. LCE Look 1.1.3 is unchanged;
OptiFine 1.11.2 HD U G5 remains optional and is not redistributed.

- Title-screen panorama uses mcps4155's original JPEGs and FUI timeline.
- Select/Back/Share opens the player list. Worlds without host privileges have
  a view-only list; privileged hosts and granted players get the PS4 host/player
  options from the 1.17.1 build. Square no longer opens them from pause.
- Host controls cover world rules, TNT, time, weather, difficulty, game mode,
  spawn points, teleports, permissions, flight, invisibility, exhaustion, kicking
  and immediate respawn. Requests are authorized on the server.
- Online Game publishes the world to LAN and persists separately in each save.
- Contextual gameplay prompts cover spawn eggs, flint and steel, creeper
  ignition, readable books and the existing item/block/entity contexts.
- The Maps side tab from 1.9.6 returns in the PS4 layout. Copy maps in personal
  or table crafting, add blank maps with Triangle, or zoom out with paper at
  a crafting table. Native recipes preserve map identity and pixels.
- Map arrows and off-map markers keep their assigned multiplayer colors.
  Player name-tag borders and host-list icons share those color slots.

The panorama comes directly from mcps4155; host/color code comes from the audited
1.17.1 port, with explicit Forge 1.11 adapters. The fifth Maps page is the
requested mod extension and uses the original authored PS4 tab transform/art.
`PS4-FEATURES-1110-REFERENCE.json` records the source revisions and asset hashes.

227 automated tests and 62 production-client cases pass, including OptiFine G5,
LCE Look, native LAN publication, permission checks and immediate respawn.
See TESTING.md for test coverage and hardware/multiplayer limits.
