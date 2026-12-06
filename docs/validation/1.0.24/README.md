# 1.0.24 validation

- `unit-results.json`: final full Gradle suite, 523 tests, no failures or skips.
- `runtime-report.json`: dedicated Forge 37.1.1 server; 48 profiles, structure
  bounds/collisions, generated starts, locate agreement, four closed walls and
  creative bedrock protection.
- `reset-runtime-report.json`: offline reset of the disposable server save with
  its session lock held. Exact old Nether/player backups, preserved inventory
  and XP, and nine unrelated Overworld/End files checked. The server was then
  restarted and regenerated its Nether successfully.
- `ui-report.json` and PNGs: reset checkbox off/on and confirmation across Plastic,
  LittleBigPlanet, Halloween 2015, Candy and Festive. Both choices, Back cancellation
  and availability for locked Survival saves are checked.
- `NetherQa.java`, `NetherClientQa.java`, `ResetProof.java`: harnesses used for
  these runs. Their absolute paths refer to the disposable test workspace.

The runtime harness also asserts Classic's portal ratio, saved generator
migration, codec stability and the structures-off setting before writing its
report. Client and server stop explicitly after assertions; their Gradle run
tasks report an abnormal shutdown afterward. The independent full test suite
and reobfuscated release build complete normally.

Native kernel fixtures live in `src/test/resources/worldgen/ps4-nether*.json.gz`.
Their generators are in `docs/reference-tools/ps4/native_nether*.py` and require
the pinned mcps4 binary and math module documented in `PS4-195-NETHER.md`.
