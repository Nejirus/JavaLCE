# Legacy Console 1.0.24 — Minecraft 1.17.1

Legacy worlds now use a finite Nether with the PS4 1.95 terrain and cave kernels,
natural nether wart on soul sand, rough bedrock boundaries and protected bedrock
in Survival and Creative. Nether widths are 288, 352, 512 and 640 blocks for
Classic, Small, Medium and Large worlds. Portal conversion follows the matching
3:1, 3:1, 6:1 and 8:1 ratios. Java's visible border is hidden in this dimension.

All five modern Nether biomes remain available. The existing biome-size setting
also applies to them: Large matches Java 1.17.1's normal Nether biome size,
Medium doubles the horizontal sampling frequency and Small quadruples it.
Nether Wastes retain the native surface; the other biomes apply their modern
surfaces and decorations to the legacy terrain.

Fortresses use the recovered PS4 candidate, finite-bound and piece-weight rules.
Bastions use the same placement constraints on an independent stream, with the
forced candidate mirrored to leave room for the console fortress in Classic
worlds. Both structure families reject overlapping horizontal bounding boxes;
fortresses take priority. Some small-world seeds therefore have no bastion.
PS4 1.95 did not have bastions or the four newer Nether biomes, so those parts
are adaptations rather than claims of original PS4 generation parity.

Existing Legacy saves acquire the new generator without replacing saved chunks.
To regenerate an explored Nether, select the save, open **More World Options**,
enable **Reset Nether**, then choose **Load Game** and confirm **Reset Nether**.
The checkbox is off by default and applies once. Back cancels launch.

Reset runs while the save is closed and locked. The old Nether, its entity/POI
storage and affected player records are retained under
`legacy-nether-backups/<timestamp>-<id>` inside the save. Players saved in the
Nether move to Overworld spawn with inventory and XP preserved; Nether respawn
anchors are cleared. Other Overworld and End files are preserved. The reset
checkbox and warning use the current pack's PS4 panels and colors.

The matching optional join add-on is 1.0.24. The network protocol, bundled packs
(revision 4), LCE Look 2.0.0 and title panorama are unchanged. This release also
fixes client-class resolution during dedicated-server startup.

Validation: 523 automated tests pass. Original PS4 kernels match 192 complete
chunk hashes, 16 candidate grids and 48 fortress assemblies comprising 6,148
pieces. A Forge server checked 48 size/biome/seed profiles, actual saved starts,
`/locate`, wall closure, creative bedrock protection and regeneration after a
real offline reset. All five packs passed the reset-menu checks. The integration
harnesses write passing assertions before stopping the game; Gradle reports an
abnormal shutdown afterward. The separate release build succeeds.

See PS4-195-NETHER.md, RELEASE-1.0.24-RESULTS.json and validation/1.0.24 for
implementation boundaries and reproducible evidence.
