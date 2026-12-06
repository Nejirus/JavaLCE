# 1.0.26 validation

- `unit-results.json`: 14 passing targeted tests: LegacyNetherTest,
  LegacyNetherWartTest and ConsoleNetherResetTest. Four seeds undergo two resets
  each with world/generator seeds and the complete WorldGenSettings tag preserved.
  Placement tests replay one-in-40 rolls on low/high surfaces while excluding
  occupied blocks, soul soil and other biomes. Original native terrain/fortress
  fixtures continue to match.
- `native-reset.json`: eight original PS4 1.95 reset-branch executions, with reset
  enabled/disabled and four synthetic metadata seeds. Region-zeroing, fortress
  index deletion, player relocation dispatch and metadata forwarding are checked.
- `reset195.asm`: disassembly of the storage entry, flag setter/getter and player
  reset wrapper. RTTI maps createChunkStorage to 0x44ffb0. The flag getter at
  0xafa490 has direct callers at 0x2054b0 and 0x450007.

Reproduce using docs/reference-tools/ps4/native_reset_nether195.py with the
pinned mcps4 executable and an output JSON path. It isolates the original control
flow with synthetic file-service callbacks; it stubs the player-NBT worker and
chunk-storage constructor. It does not run the full PS4 game or claim to simulate
all runtime decoration/entity behavior. Java reset and generator tests provide
the corresponding mod checks. This patch reruns the targeted tests and original
reset control flow; earlier 1.0.25 server generation and save/reload evidence is
retained separately.
