# Legacy Console 1.0.25 — Minecraft 1.17.1

Soul Sand Valleys in Legacy worlds now grow natural nether wart on exposed
soul sand. Placement reuses the PS4 1.95 surface code's one-in-16 draw, coordinate
seed and column traversal. The modern biome's floors are eligible throughout
the legacy terrain's height, rather than only the original surface patch band.

Plants start at age zero. Soul soil, occupied spaces and other biomes are
excluded; existing nether wart is preserved. This is an adaptation for a biome
that did not exist on PS4 1.95. The original PS4 terrain, cave and fortress
fixtures still match.

Placement applies when generating new chunks. Existing chunks retain their
terrain; the existing Reset Nether option can regenerate them if desired.
The matching optional join add-on is 1.0.25; its network protocol is unchanged.

Validation uses the eight targeted Nether tests, including the two new placement
regressions, and full chunk generation on a dedicated Forge 37.1.1 server.
See RELEASE-1.0.25-RESULTS.json and validation/1.0.25. The previous full regression
suite passed 523 tests for 1.0.24; this patch reruns the affected Nether tests.
