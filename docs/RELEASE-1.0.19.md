# Legacy Console 1.0.19 for Minecraft 1.17.1

Golden apples and enchanted golden apples now keep the floating console HUD active while absorption is present. Gold hearts occupy the separate row above normal health. Armour moves up one row while gold hearts are visible. Full and half gold hearts follow the player's current absorption amount.

This ports the 1.11.2 implementation in JavaLCE commit `0c5a925` to the 1.17.1 player and rendering APIs. The HUD sprites and three size placements are extracted from the newer `Nejirus/mcps4` reference at `37e258085773f11599cf0ffe29119926769554b7`. HUD size presets use authored Y coordinates 864, 788 and 711 in the 1080-high scene, normalized to the GUI canvas. All three sizes support 720p, 1080p, 1440p and 4K. Health or absorption above twenty points still uses the existing Java fallback.

The Play menu lists added servers first and discovered LAN games below them. Opening Add Server, server options or another child menu preserves the discovered LAN list. Returning restarts the native Minecraft multicast receiver against that same list and immediately rebuilds the visible rows. Copying discovered games and clearing the update flag share the receiver's list lock, so a concurrent announcement remains visible.

Replace both the main mod and the optional server join compatibility add-on with their 1.0.19 JARs. The add-on's dependency matches this release. Existing worlds can use these HUD and menu fixes immediately.

The renderer checks use a recording replacement for the final texture draw, with actual status rendering logic and controlled player state. They check full and half gold hearts, armour positions and Java fallback across all requested resolutions and HUD presets. The LAN check uses Minecraft's real multicast receiver and a local multicast announcement, then verifies visible rows and controller selection below an existing saved server and after adding another server. Physical controllers and a full game-window visual pass were outside these checks.
