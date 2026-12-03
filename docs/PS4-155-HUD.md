# PS4 1.55 HUD and LAN list update

The reference is [Nejirus/mcps4155 at 95264b4](https://github.com/Nejirus/mcps4155/tree/95264b474a87a9eff55b2e0674a07c307a95f4d2).
The executable SHA-256 is `4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224`.

`HUD1080.fui`, `skinHDHud.fui` and `skinHDGraphicsHud.fui` supply the three
HUD timeline placements, component offsets and native bitmap data. Their
hashes, matrices and the 38 exported PNG hashes are recorded in
[`ps4_hud155.json`](../src/main/resources/assets/legacyconsole/ps4_hud155.json).
The [exporter](reference-tools/ps4/export_hud_155.py) reads files extracted from
the reference media archive with the existing `read_fui.py` parser. FUI image
channels are stored in BGRA order; the exporter converts them to PNG RGBA.
It does not recolor or redraw the source sprites.

The normal health row is at source Y 30, absorption at Y 0, and armour at
Y -30 when absorption is visible. Armour otherwise occupies Y 0. The
absorption setter at `0x655c70` selects ten full/half slots and adjusts the
armour row. Both ordinary and enchanted golden apples use these sprites and
rows. The original Small, Normal and Large scene roots are Y 864, 788 and
711 in a 1080-high source scene. The renderer normalizes this geometry to
the GUI canvas at 720p, 1080p, 1440p and 2160p, retaining the existing safe-zone
fit for manually enlarged Java GUI scales.

Air uses the reference full/pop sprites and the game's current air value.
It is visible only while underwater, following the older console HUD rule.
Minecraft 1.11.2 restores air instantly on surfacing; this update adds no
gradual refill behavior from later versions. Air setter `0x655960` supplies
the reference bubble states.

The reference language archive contains Roman level labels I through X.
Inventory effect labels use these rather than looking up Java 1.11.2's
incomplete `potion.potency.*` translations. Custom levels above X use decimal
numbers. This avoids exposing translation keys for effects such as Absorption IV.

LAN discovery continues to use Minecraft's native multicast receiver and
`servers.dat`. The Play screen retains its discovery list across Add Server
and other child menus, restarts the receiver on return, and synchronizes its
snapshot and update flag under the receiver's list lock. Saved servers are
listed first, followed by discovered LAN worlds. It does not scan addresses
or alter server connectivity.

Java fallbacks for unsupported HUD states remain, including health or
absorption above twenty points and Hardcore. This update does not establish
complete PS4 HUD parity for those states.

## Offhand artwork in 1.14.5

`skinHDGraphicsHud.fui::hotbar_offhand_slot` is the native 22×22 bitmap.
`skinHDHud.fui::FJ_HotbarOffhandSlot` places it at 3× source scale and the
item slot at (9,9), equivalent to a three-bitmap-pixel inset. The console HUD
now draws this reloadable sprite at its existing adjacent offhand location,
with the same HUD transform as the main bar. Java’s primary-hand preference
chooses the left or right side; both use the same console bitmap. It remains
hidden for an empty offhand. Item rendering and gameplay remain Java’s.

Plastic’s `Data/media.arc:skinHDGraphicsHud.fui` supplies its named original
22×22 sprite through the existing direct-symbol pack exporter. No offhand
bitmap is repainted or synthesized. Plastic v6 introduces that resource. The
native Java fallback HUD for unsupported status states remains unchanged.
