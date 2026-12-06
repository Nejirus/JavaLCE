# 1.0.25 validation

`unit-results.json` records eight passing targeted tests from `LegacyNetherTest`
and `LegacyNetherWartTest`. The placement regressions cover low/high surfaces,
negative chunk coordinates, the exact PS4 random draw, initial age, occupied
spaces, existing mature plants, soul soil and exclusion of the other biomes.
The original 192 complete chunk hashes, 16 candidate grids and 48 fortress
assemblies still match.

`runtime-report.json` and `WartQa.java` record the Forge 37.1.1 server check.
A disposable Classic world with Small biomes and seed 12345 was generated,
saved and checked after restart. Two sampled Valley chunks contained 21 wart
plants; 11 were outside the native surface band (plant Y 61–66). Those 11 were
supported by soul sand and still at age zero after full chunk decoration and
save/reload. The harness's paths refer to the disposable workspace.

The server writes its assertions before explicitly stopping. Gradle reports
an abnormal shutdown afterward; the separate targeted test and release-build
tasks succeed normally. The previous full suite passed 523 tests in 1.0.24.
