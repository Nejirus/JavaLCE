# Legacy Console 1.0.26 — Minecraft 1.17.1

Natural nether wart in Legacy Soul Sand Valleys now uses a **one-in-40** draw
instead of one in 16. Eligibility, initial age, occupied-space checks and the
coordinate seed remain the same. The original PS4 Nether Wastes
surface rule stays at one in 16. New chunks receive the lower Valley rate.

Reset Nether was checked against the PS4 1.95 executable. It clears Nether
regions and the fortress index, relocates Nether players and reopens storage
with unchanged level metadata. It does not select a new seed or shuffle
structures. The current mod's reset already matches this behavior and is
retained. Repeated resets preserve both the world and generator seed fields,
world size, biome scale and structures setting. Generator-version or settings
changes can still change regenerated terrain.

Validation: 14 targeted Nether/reset tests pass, including the original terrain
and fortress fixtures and the new seed-preservation regression. Eight isolated
original PS4 reset cases pass using synthetic storage services; no console game
startup is involved. See RELEASE-1.0.26-RESULTS.json and validation/1.0.26.

The matching optional join add-on is 1.0.26. Reset backups and player inventory/XP
handling retain their existing behavior.
