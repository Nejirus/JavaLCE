# PS4 1.55 join screen and texture-pack selector audio

Target: Legacy Console 1.15.1, Minecraft 1.11.2, Forge 13.20.1.2588, Java 8.
Reference: `Nejirus/mcps4155` at `95264b474a87a9eff55b2e0674a07c307a95f4d2`.

`Common/Media/MediaOrbis.arc:JoinMenu1080.fui` is exported directly by
`docs/reference-tools/ps4/export_menus155.py`. Its SHA-256 is
`ad477dbf714f328b62f5379895c07da97b0fbd0e40315fb1e0634d86edb1ab4e`.
The original root timeline supplies the pointer panel and player-list frame;
`GamePlayers`, `JoinGame` and `GameInfo` supply the control transforms. The
player-list backdrop comes from `skinHD.fui`’s `FJ_List_ListButton` child.
Shared graphics come from `skinHDGraphics.fui`; converted packs export those
same symbolic paths from their own original skins. Text uses the pack’s
label palette. Plastic v7 changes only `ps4_menus155.json` inside the pack;
all previously shipped texture and panorama bytes are retained.

The Java adapter displays real server status instead of unavailable PSN host
settings. It retains asynchronous ping, MOTD formatting, version, latency,
population, player names, scrolling and the existing connection callback.
The source normal ListButton artwork is 600×90. Five complete rows fit in
the native 630×480 player-list viewport, with the original 48×33 Down/Up
arrow pair in its bottom strip. The native button label scales with the
scene rather than using a fixed Java GUI font size. The enlarged layout is
clamped above the actual active controller footer; the footer itself is unchanged.
Circle/Escape returns to the server list, matching the source’s Back prompt.

`PS4-155-PACK-SELECTOR-AUDIO.json` records the precise bank offset, encoded
length, original event parameters, decoder and PCM hashes for
`Sound/Minecraft.msscmp` → `Minecraft/UI/scroll`. The bank event has gain
1.0 and pitch 1.0. The embedded BCF1 sample is decoded without resampling,
trimming, fades or lossy re-encoding. UiSoundCodec centers its playback as
requested for UI sounds. The cue is used for changed horizontal pack
selections; confirmation remains separate. Other menu sound mappings are unchanged.

Validation and final artifact hashes are in `docs/validation/1.15.1/`.
The live client exercises Default → Plastic v7 → Default, populated and empty
player lists, scroll limits, all UI size stops, 720p/1080p/1440p/4K, 16:10 and
4:3. It captures rendered screens and listens for actual selector sound events.
OptiFine G5 and physical controllers are not rerun; the controller callbacks
are exercised in the Forge client fixture. This is a menu/audio update;
world-generation behavior is unchanged.
