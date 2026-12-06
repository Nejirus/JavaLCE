# Legacy Console 1.0.28 — Minecraft 1.17.1

The rightmost creative tab now uses the original PS4 Misc frame's X=839 offset,
placing its edge one source pixel left of the former equal-spacing result.
Its icon stays in its authored position. Selected tabs also use each active
pack's native bitmap dimensions, including Plastic's 126-wide right tab.

All 12 targeted creative/GUI-scale tests pass. All eight original selected-tab
frames were recovered from the pinned PS4 1.95 FUI and compared with Java.
The client passed 96 renders across six themes and two GUI scales at 1080p.
The previous full 534-test regression pass is recorded with 1.0.27; unrelated
world-generation/gameplay tests were not repeated for this UI correction.

The matching optional join add-on is 1.0.28. See PS4-CREATIVE-TABS-128.md and
RELEASE-1.0.28-RESULTS.json for evidence and reproduction instructions.
