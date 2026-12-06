# Legacy Console 1.15.5 — Minecraft 1.11.2

The Legacy Nether generator contained the same X/Z surface swap found in the
1.17.1 build. Surface patch noise now samples the correct column, and filler
blocks are written back to that column. This prevents the transposed filler
from creating rectangular shelves in neighboring columns.

This affects newly generated Nether chunks. Use Reset Nether for explored
terrain. Reset retains the seed and makes a backup. World sizes, base density,
cave generation and fortress placement rules are retained.

All 384 mod tests and 28 compatibility tests pass. The optional add-on is now
1.3.25 and accepts 1.15.5. The 192 original PS4 chunk fixtures remain separate
checks of the unchanged literal comparison routine.
