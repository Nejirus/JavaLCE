# Legacy Console 1.0.27 — Minecraft 1.17.1

Legacy Nether surfaces use consistent world X/Z coordinates, preventing filler
from creating rectangular shelves in neighboring columns. Native and modern
biome surface blending now follows the same block-level biome lookup. This
fix was reproduced with `foo`, Large world/Large biomes, around (53,35,-2) and
(-32,34,-30). Existing chunks are retained: regenerate terrain or use Reset
Nether to see the correction. Reset keeps the same seed and makes a backup.

Legacy Overworld passive spawning now follows PS4 1.95's finite polling set,
candidate walk, seven friendly categories, global limits and recovered biome
spawn lists. Animals replenish during play rather than relying on Java's rare
creature attempts. Later creatures, including goats and underground aquatic
mobs, retain their Java/Forge support. This applies to existing Legacy saves.

New worlds start with Legacy selected. Java's ordinary Default preset is now
labelled Infinite; its underlying generator is unchanged. Existing world
recreation preserves its saved generator choice.

Creative selected tabs and their icons use the active PS4 scene's authored
baseline and inset, including pack overrides, instead of shifting middle/right
tabs two source pixels down. The matching optional join add-on is 1.0.27.

Validation: all 534 automated tests pass, alongside the Forge server spawning
checks, native recovery fixtures and 96 creative-tab renders across six themes.

See RELEASE-1.0.27-RESULTS.json, PS4-195-PASSIVE-SPAWNING.md and
PS4-195-NETHER.md for verification scope and original-code recovery details.
