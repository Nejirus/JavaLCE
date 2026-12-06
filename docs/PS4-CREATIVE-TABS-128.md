# PS4 1.95 creative selected-tab alignment

`CreativeMenu1080.fui` from `Nejirus/mcps4` revision
`37e258085773f11599cf0ffe29119926769554b7` has SHA-256
`ab9e7f72d8a7bcf70e78e48107b6bb3aaf925b83bcf201da7f05c4309c6a8234`.
Its eight selected-tab timeline frames are captured directly by
`reference-tools/ps4/capture_creative_tabs128.py`; this reads the authored
movie-clip transforms, including additions/removals, rather than extrapolating
from the first frame. It does not run game startup or native UI services.

The last Misc frame starts at X=839 relative to the group, while the preceding
frames use 0,120,...,720. Its icon inset is 26 instead of 25. At the scene's
root this gives frame X=1316 and icon X=1342. The former Java equal-spacing
calculation placed the frame at X=1317. The one-unit frame correction leaves
the icon in its original column and retains the authored Y=170/196 baseline.

Selected tabs also use the active pack's actual widget dimensions. Plastic's
right tab is 126 source units wide; the default is 125. Previously every
selected tab was rendered at 125, horizontally shrinking the Plastic bitmap.
The native pack artwork and scene transforms are otherwise retained.

All 12 targeted creative/scale tests pass. The geometry test compares both
frame and icon X/Y against every captured original frame. The Forge client
renders all eight selected tabs with Default, Plastic, LittleBigPlanet,
Halloween 2015, Candy and Festive, at global GUI scales 1 and 3: 96 captures
at 1920x1080. The final right joins were also inspected visually. See
`validation/1.0.28` and `RELEASE-1.0.28-RESULTS.json` for reports and captures.
