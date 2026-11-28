# Release 1.0.15

For Minecraft 1.17.1 / Forge. Update Legacy Console and Join Compatibility together.

- Fixed the carried item becoming small under the cursor in the creative
  menu. It now uses the original PS4 pointer-item viewport and scales with
  the menu at every Console UI Size setting.
- Off-map player markers keep their assigned player colors. Nearby edge
  markers use PS4's original colored circles; distant tracked markers use
  the player's colored arrow, following the original map routine.

PS4's regular inventory item area is 57 units and its carried area is about
72 units, so inventory pickup enlarges the icon. Creative's item area is
already about 73 units; its carried icon stays approximately the same size.
The [reference audit](PS4-VISUAL-FIXES-115.md) records the original FUI geometry,
executable routines, texture hash and Java adapters.

Validation: **471 automated tests passed**. Native captures execute **128**
original PS4 map decisions covering all eight player colors, map edges and
far tracking limits. The Java 17 / Forge **37.1.1** production client used
the supplied **OptiFine 1.17.1 HD U H1** and produced **50 release captures**.
Creative slot/carried pairs cover all three console UI sizes at 1280×720,
1920×1080, 2560×1440, 3840×2160, 1440×1080, 1440×900 and 3024×1964.
Pixel measurements passed for all **21 pairs**. Inventory pickup was also
captured at all three sizes. Map markers were checked with shaders off and
**LCE Look 2.0.0**, including verification that the shader pack was loaded.

These are software-rendered framebuffer and development-fixture checks.
Physical controllers and Apple Retina hardware are not tested. The private
QA driver, test worlds, PS4 executable and supplied OptiFine are excluded
from downloads. Recorded assertions and capture hashes are in
`RELEASE-1.0.15-RESULTS.json` in the source project.
